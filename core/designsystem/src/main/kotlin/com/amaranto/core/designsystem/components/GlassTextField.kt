package com.amaranto.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.amaranto.core.designsystem.glass.GlassElevation
import com.amaranto.core.designsystem.glass.glass
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens

/**
 * Campo de una línea en forma de píldora, con espacio para iconos a los lados.
 * El texto vive en [state]: quien lo usa lo crea y lo lee o lo cambia desde ahí.
 */
@Composable
fun GlassTextField(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Done,
    /** Qué hace la tecla de acción; sin esto hace lo suyo (pasar de campo, cerrar). */
    onImeAction: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val palette = LocalGlassPalette.current
    val style = MaterialTheme.typography.bodyLarge.copy(color = palette.content)

    BasicTextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = placeholder },
        textStyle = style,
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(palette.content),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        onKeyboardAction = { performDefault ->
            if (onImeAction != null) onImeAction() else performDefault()
        },
        decorator = { field ->
            Row(
                modifier = Modifier
                    .glass(CircleShape, GlassElevation.Card)
                    .heightIn(min = GlassTokens.Size.SearchHeight)
                    .padding(start = GlassTokens.Space.M, end = GlassTokens.Space.S),
                horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leading?.invoke()
                Box(Modifier.weight(1f)) {
                    if (state.text.isEmpty()) {
                        Text(placeholder, style = style, color = palette.contentTertiary, maxLines = 1)
                    }
                    field()
                }
                trailing?.invoke()
            }
        },
    )
}

@LightDarkPreviews
@Composable
private fun GlassTextFieldPreview() = GlassPreview {
    GlassTextField(state = rememberTextFieldState(), placeholder = "Nombre del documento")
}
