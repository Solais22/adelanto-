package com.amaranto.feature.editor.input

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.amaranto.core.engine.input.PlainClipboard

/** Portapapeles de Android para texto plano. */
class SystemClipboard(private val context: Context) : PlainClipboard {

    private val manager = context.getSystemService(ClipboardManager::class.java)

    /** Android solo deja leerlo mientras la app tiene el foco. */
    override fun read(): String? =
        manager.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()

    override fun write(text: String) {
        manager.setPrimaryClip(ClipData.newPlainText("Amaranto", text))
    }
}
