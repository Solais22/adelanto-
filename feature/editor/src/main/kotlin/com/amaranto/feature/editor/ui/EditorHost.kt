package com.amaranto.feature.editor.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.command.CommandState
import com.amaranto.core.engine.input.EditorSession
import com.amaranto.core.engine.input.PlainClipboard
import com.amaranto.feature.editor.canvas.CanvasContext

/**
 * Lo que los controles del editor necesitan: ejecutar comandos y observar el estado.
 * [revision] cambia con cada edición o movimiento del cursor.
 */
@Stable
class EditorHost(
    val context: CanvasContext,
    val ui: EditorUiState,
    val revision: () -> Int,
    val clipboard: PlainClipboard,
) {
    val session: EditorSession get() = context.session

    fun run(command: String, args: CommandArgs = CommandArgs.None): Boolean = session.execute(command, args)

    /**
     * Lee algo del documento y vuelve a componer solo cuando ese algo cambia. Si [read]
     * depende de un parámetro, hay que pasarlo como [key].
     */
    @Composable
    fun <T> observe(key: Any? = null, read: EditorSession.() -> T): T {
        val value by remember(this, key) {
            derivedStateOf {
                revision()
                session.read()
            }
        }
        return value
    }

    /** El estado de un comando: si se puede usar, si está puesto y qué valor tiene. */
    @Composable
    fun state(command: String): CommandState = observe(command) { editor.commandState(command) }
}
