package com.amaranto.feature.editor.input

import android.os.Build
import android.text.TextUtils
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.CompletionInfo
import android.view.inputmethod.CorrectionInfo
import android.view.inputmethod.ExtractedText
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.view.inputmethod.SurroundingText
import android.view.inputmethod.TextAttribute
import android.view.inputmethod.TextSnapshot
import androidx.annotation.RequiresApi
import com.amaranto.core.engine.input.EditorSession

/** Caracteres alrededor de la selección que se entregan al teclado cuando pide el texto. */
private const val ExtractedWindow = 2_000

/** Lo que basta mirar hacia atrás para decidir si toca mayúscula. */
private const val CapsLookBack = 500

/** Lo que la conexión necesita de quien la crea. */
interface InputConnectionHost {
    val session: EditorSession

    /** El teclado ha empezado un grupo de cambios: los avisos esperan a que termine. */
    fun onBatchBegin()

    fun onBatchEnd()

    /** El teclado quiere (o ya no quiere) recibir el texto cada vez que cambie. */
    fun onExtractedTextMonitor(token: Int?)

    fun onKey(event: KeyEvent)

    /** Cortar, copiar o pegar pedidos desde el teclado. */
    fun onContextAction(id: Int): Boolean
}

/** Texto alrededor de la selección, en el formato del modo extraído. */
fun EditorSession.extractedText(): ExtractedText {
    val start = selectionStart
    val end = selectionEnd
    val from = maxOf(0, start - ExtractedWindow)
    val to = minOf(index.length, end + ExtractedWindow)
    return ExtractedText().also {
        it.text = index.text(from, to)
        it.startOffset = from
        it.selectionStart = start - from
        it.selectionEnd = end - from
        it.partialStartOffset = -1
        it.partialEndOffset = -1
    }
}

/**
 * Conexión entre el teclado en pantalla y el documento. Todo se lee y se escribe en la
 * [EditorSession]; el texto interno de [BaseInputConnection] no se usa, por eso se anulan
 * todos los métodos que lo consultan.
 *
 * Android llama a estos métodos en el hilo principal porque no se indica otro manejador.
 */
class EditorInputConnection(
    view: View,
    private val host: InputConnectionHost,
) : BaseInputConnection(view, false) {

    private var batchDepth = 0
    private var closed = false

    private val session: EditorSession get() = host.session

    /** Ejecuta un cambio si la conexión sigue abierta. */
    private inline fun edit(action: () -> Unit): Boolean {
        if (closed) return false
        action()
        return true
    }

    // --- Lectura ---

    override fun getTextBeforeCursor(length: Int, flags: Int): CharSequence = session.textBefore(length)

    override fun getTextAfterCursor(length: Int, flags: Int): CharSequence = session.textAfter(length)

    override fun getSelectedText(flags: Int): CharSequence? = session.selectedText()

    override fun getCursorCapsMode(reqModes: Int): Int {
        val before = session.textBefore(CapsLookBack)
        return TextUtils.getCapsMode(before, before.length, reqModes)
    }

    override fun getExtractedText(request: ExtractedTextRequest?, flags: Int): ExtractedText {
        if (flags and InputConnection.GET_EXTRACTED_TEXT_MONITOR != 0) {
            host.onExtractedTextMonitor(request?.token)
        }
        return session.extractedText()
    }

    @RequiresApi(Build.VERSION_CODES.S)
    override fun getSurroundingText(beforeLength: Int, afterLength: Int, flags: Int): SurroundingText {
        val before = session.textBefore(beforeLength)
        val selected = session.selectedText().orEmpty()
        val after = session.textAfter(afterLength)
        return SurroundingText(
            before + selected + after,
            before.length,
            before.length + selected.length,
            session.selectionStart - before.length,
        )
    }

    /** Sin foto del texto: el teclado usa los demás métodos. */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun takeSnapshot(): TextSnapshot? = null

    // --- Escritura ---

    override fun commitText(text: CharSequence, newCursorPosition: Int): Boolean =
        edit { session.commitText(text.toString(), newCursorPosition) }

    override fun setComposingText(text: CharSequence, newCursorPosition: Int): Boolean =
        edit { session.setComposingText(text.toString(), newCursorPosition) }

    override fun setComposingRegion(start: Int, end: Int): Boolean =
        edit { session.setComposingRegion(start, end) }

    override fun finishComposingText(): Boolean = edit { session.finishComposing() }

    override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean =
        edit { session.deleteSurrounding(beforeLength, afterLength) }

    override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean =
        edit { session.deleteSurroundingCodePoints(beforeLength, afterLength) }

    override fun setSelection(start: Int, end: Int): Boolean = edit { session.setSelection(start, end) }

    override fun commitCompletion(text: CompletionInfo?): Boolean {
        val value = text?.text ?: return false
        return commitText(value, 1)
    }

    /** La corrección ya llega como texto; esto solo avisa para resaltarla. */
    override fun commitCorrection(correctionInfo: CorrectionInfo?): Boolean = !closed

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    override fun replaceText(
        start: Int,
        end: Int,
        text: CharSequence,
        newCursorPosition: Int,
        textAttribute: TextAttribute?,
    ): Boolean = edit {
        session.finishComposing()
        session.setSelection(start, end)
        session.commitText(text.toString(), newCursorPosition)
    }

    override fun performEditorAction(actionCode: Int): Boolean = edit { session.performNewLine() }

    override fun performContextMenuAction(id: Int): Boolean = !closed && host.onContextAction(id)

    override fun sendKeyEvent(event: KeyEvent): Boolean = edit { host.onKey(event) }

    // --- Grupos y cierre ---

    override fun beginBatchEdit(): Boolean {
        if (closed) return false
        batchDepth++
        host.onBatchBegin()
        return true
    }

    override fun endBatchEdit(): Boolean {
        if (batchDepth == 0) return false
        batchDepth--
        host.onBatchEnd()
        return batchDepth > 0
    }

    override fun requestCursorUpdates(cursorUpdateMode: Int): Boolean = false

    override fun closeConnection() {
        if (closed) return
        session.finishComposing()
        while (batchDepth > 0) endBatchEdit()
        closed = true
        host.onExtractedTextMonitor(null)
    }
}
