package com.amaranto.feature.editor.input

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.platform.PlatformTextInputModifierNode
import androidx.compose.ui.platform.establishTextInputSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Convierte el elemento enfocable que viene detrás en un editor de texto para Android:
 * mientras tenga el foco, el teclado escribe a través de [controller].
 */
fun Modifier.documentInput(controller: InputController, onFocus: (Boolean) -> Unit): Modifier =
    this then DocumentInputElement(controller, onFocus)

private data class DocumentInputElement(
    val controller: InputController,
    val onFocus: (Boolean) -> Unit,
) : ModifierNodeElement<DocumentInputNode>() {
    override fun create() = DocumentInputNode(controller, onFocus)

    override fun update(node: DocumentInputNode) = node.update(controller, onFocus)

    override fun InspectorInfo.inspectableProperties() {
        name = "documentInput"
    }
}

private class DocumentInputNode(
    private var controller: InputController,
    private var onFocus: (Boolean) -> Unit,
) : Modifier.Node(), FocusEventModifierNode, PlatformTextInputModifierNode {

    private var focused = false
    private var session: Job? = null

    override fun onFocusEvent(focusState: FocusState) {
        if (focused == focusState.isFocused) return
        focused = focusState.isFocused
        onFocus(focused)
        if (focused) start() else stop()
    }

    fun update(newController: InputController, newOnFocus: (Boolean) -> Unit) {
        onFocus = newOnFocus
        if (newController === controller) return
        stop()
        controller = newController
        if (focused) start()
    }

    private fun start() {
        stop()
        val target = controller
        session = coroutineScope.launch {
            // Dura hasta que se cancela: al perder el foco o al salir de la pantalla.
            establishTextInputSession {
                target.attach(view)
                try {
                    startInputMethod(
                        PlatformTextInputMethodRequest { info -> target.createConnection(view, info) },
                    )
                } finally {
                    target.detach()
                }
            }
        }
    }

    private fun stop() {
        session?.cancel()
        session = null
    }

    override fun onDetach() {
        focused = false
        session = null
    }
}
