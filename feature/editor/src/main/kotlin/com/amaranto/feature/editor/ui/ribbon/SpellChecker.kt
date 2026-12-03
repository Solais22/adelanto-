package com.amaranto.feature.editor.ui.ribbon

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.textservice.SentenceSuggestionsInfo
import android.view.textservice.SpellCheckerSession
import android.view.textservice.SuggestionsInfo
import android.view.textservice.TextInfo
import android.view.textservice.TextServicesManager
import com.amaranto.core.model.Document
import com.amaranto.core.model.block.Paragraph
import java.util.Locale

/** Una palabra dudosa: su párrafo, su tramo (en puntos de código) y las sugerencias del corrector. */
internal data class SpellIssue(
    val block: Int,
    val start: Int,
    val end: Int,
    val word: String,
    val suggestions: List<String>,
)

/**
 * Corrector ortográfico del sistema (el que el usuario tiene activo en Ajustes de Android).
 * Revisa los párrafos del cuerpo del documento y devuelve las palabras que parecen erratas.
 * El diccionario personal se guarda en preferencias.
 */
@Suppress("DEPRECATION")
internal class SpellChecker(context: Context) {
    private val preferences = context.getSharedPreferences(Preferences, Context.MODE_PRIVATE)
    private val manager = context.getSystemService(Context.TEXT_SERVICES_MANAGER_SERVICE) as? TextServicesManager
    private val main = Handler(Looper.getMainLooper())
    private var session: SpellCheckerSession? = null

    /** Texto de cada párrafo enviado en la revisión en curso, con su índice de bloque. */
    private var pending: List<Pair<Int, String>> = emptyList()
    private var skip: Set<String> = emptySet()
    private var callback: ((List<SpellIssue>?) -> Unit)? = null

    private val listener = object : SpellCheckerSession.SpellCheckerSessionListener {
        override fun onGetSuggestions(results: Array<out SuggestionsInfo>?) = Unit

        override fun onGetSentenceSuggestions(results: Array<out SentenceSuggestionsInfo>?) {
            val issues = collect(results.orEmpty())
            main.post {
                val done = callback
                callback = null
                done?.invoke(issues)
            }
        }
    }

    fun personalWords(): Set<String> = preferences.getStringSet(Words, emptySet()).orEmpty().toSet()

    fun addWord(word: String) {
        val key = word.lowercase(Locale.ROOT)
        preferences.edit().putStringSet(Words, personalWords() + key).apply()
    }

    /**
     * Revisa [document]. Llama a [onResult] con las erratas, o con null si el teléfono no tiene
     * un corrector activo.
     */
    fun check(document: Document, ignored: Set<String>, onResult: (List<SpellIssue>?) -> Unit) {
        val open = session ?: manager?.newSpellCheckerSession(null, Locale("es"), listener, true)
        if (open == null) {
            onResult(null)
            return
        }
        session = open
        val paragraphs = ArrayList<Pair<Int, String>>()
        document.blocks.forEachIndexed { index, block ->
            if (block is Paragraph && block.text.isNotBlank() && paragraphs.size < MaxParagraphs) {
                paragraphs.add(index to block.text)
            }
        }
        if (paragraphs.isEmpty()) {
            onResult(emptyList())
            return
        }
        pending = paragraphs
        skip = ignored.map { it.lowercase(Locale.ROOT) }.toSet() + personalWords()
        callback = onResult
        val texts = paragraphs.mapIndexed { order, (_, text) -> TextInfo(text, 0, order) }
        open.getSentenceSuggestions(texts.toTypedArray(), MaxSuggestions)
    }

    private fun collect(results: Array<out SentenceSuggestionsInfo>): List<SpellIssue> {
        val issues = ArrayList<SpellIssue>()
        results.forEachIndexed { order, sentence ->
            val (block, text) = pending.getOrNull(order) ?: return@forEachIndexed
            for (i in 0 until sentence.suggestionsCount) {
                val info = sentence.getSuggestionsInfoAt(i)
                if (info.suggestionsAttributes and SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO == 0) continue
                val offset = sentence.getOffsetAt(i)
                val length = sentence.getLengthAt(i)
                if (offset < 0 || length <= 0 || offset + length > text.length) continue
                val word = text.substring(offset, offset + length)
                if (word.length < 2 || word.any { it.isDigit() } || word.lowercase(Locale.ROOT) in skip) continue
                val suggestions = (0 until info.suggestionsCount).map { info.getSuggestionAt(it) }.filter { it.isNotBlank() }
                val start = text.codePointCount(0, offset)
                issues.add(SpellIssue(block, start, start + word.codePointCount(0, word.length), word, suggestions))
            }
        }
        return issues
    }

    fun close() {
        session?.close()
        session = null
        callback = null
    }

    private companion object {
        const val Preferences = "ortografia"
        const val Words = "palabras"
        const val MaxParagraphs = 300
        const val MaxSuggestions = 3
    }
}
