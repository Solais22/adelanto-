package com.adelanto.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.adelanto.core.designsystem.glass.GlassElevation
import com.adelanto.core.designsystem.glass.glass
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Campo de una línea en forma de píldora, con espacio para iconos a los lados. */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {},
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalGlassPalette.current
    val style = MaterialTheme.typography.bodyLarge.copy(color = palette.content)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = placeholder },
        textStyle = style,
        singleLine = true,
        cursorBrush = SolidColor(palette.content),
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onImeAction() }, onSearch = { onImeAction() }),
        decorationBox = { field ->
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
                    if (value.isEmpty()) {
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
    GlassTextField(value = "", onValueChange = {}, placeholder = "Nombre del documento")
}
