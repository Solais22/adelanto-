package com.amaranto.feature.editor.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Hojas inferiores del editor. */
enum class EditorPanel { ACTIONS, FORMAT }

/** Resultado de una búsqueda, junto a lo que se buscó. */
data class FindResult(val query: String, val message: String)

/** Estado de lo que rodea a la hoja: búsqueda, paneles y avisos. */
@Stable
class EditorUiState {
    /** El panel abierto; null si no hay ninguno. */
    var panel by mutableStateOf<EditorPanel?>(null)

    var findVisible by mutableStateOf(false)
        private set

    /** Cambia cada vez que se pide buscar, para devolver el foco al campo. */
    var findRequest by mutableIntStateOf(0)
        private set

    val findField = TextFieldState()

    var findResult by mutableStateOf<FindResult?>(null)

    /** El documento tiene el foco: lo que se escriba va a la hoja. */
    var documentFocused by mutableStateOf(false)

    var notice by mutableStateOf<String?>(null)
        private set

    fun openFind() {
        findVisible = true
        findRequest++
    }

    fun closeFind() {
        findVisible = false
        findResult = null
    }

    fun notify(message: String) {
        notice = message
    }

    fun clearNotice() {
        notice = null
    }
}
