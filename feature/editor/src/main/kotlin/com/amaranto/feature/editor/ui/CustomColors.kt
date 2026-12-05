package com.amaranto.feature.editor.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Una petición de color propio: qué título lleva la ventana y qué hacer con el color elegido. */
class ColorRequest(
    val title: String,
    val initial: Int,
    val allowAlpha: Boolean,
    val onPick: (Int) -> Unit,
)

/**
 * "Mis colores": los colores propios que se han usado, el más reciente primero, y la petición
 * de editor abierta. [onChange] avisa para guardarlos en el teléfono.
 */
@Stable
class CustomColors {
    val saved = mutableStateListOf<Int>()

    var request by mutableStateOf<ColorRequest?>(null)

    var onChange: (List<Int>) -> Unit = {}

    /** Carga los guardados sin avisar de cambios. */
    fun load(values: List<Int>) {
        saved.clear()
        saved.addAll(values.distinct().take(Limit))
    }

    /** Pone [argb] el primero; si ya estaba, solo lo sube. */
    fun remember(argb: Int) {
        saved.remove(argb)
        saved.add(0, argb)
        while (saved.size > Limit) saved.removeAt(saved.lastIndex)
        onChange(saved.toList())
    }

    /** Quita [argb] de «Mis colores». */
    fun forget(argb: Int) {
        if (saved.remove(argb)) onChange(saved.toList())
    }

    fun clear() {
        saved.clear()
        onChange(emptyList())
    }

    /** Abre el editor; al aceptar se guarda el color y se llama a [onPick]. */
    fun edit(title: String, initial: Int, allowAlpha: Boolean = false, onPick: (Int) -> Unit) {
        request = ColorRequest(title, initial, allowAlpha) { argb ->
            remember(argb)
            onPick(argb)
        }
    }

    companion object {
        const val Limit = 16
    }
}
