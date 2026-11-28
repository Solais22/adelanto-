package com.adelanto.core.designsystem.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import com.adelanto.core.designsystem.glass.GlassElevation
import com.adelanto.core.designsystem.icons.AdelantoIcons
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Buscador en píldora con botón opcional de filtros. */
@Composable
fun GlassSearchField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeholder: String = "Buscar documentos…",
    onFilterClick: (() -> Unit)? = null,
) {
    val palette = LocalGlassPalette.current
    val focus = LocalFocusManager.current

    GlassTextField(
        state = state,
        placeholder = placeholder,
        modifier = modifier,
        imeAction = ImeAction.Search,
        onImeAction = { focus.clearFocus() },
        leading = {
            Icon(
                imageVector = AdelantoIcons.Search,
                contentDescription = null,
                modifier = Modifier.size(GlassTokens.Size.Icon),
                tint = palette.contentSecondary,
            )
        },
        trailing = when {
            state.text.isNotEmpty() -> {
                {
                    GlassIconButton(
                        icon = AdelantoIcons.Close,
                        description = "Borrar búsqueda",
                        onClick = { state.clearText() },
                        size = GlassTokens.Size.RoundButtonSmall,
                        elevation = GlassElevation.Flat,
                    )
                }
            }
            onFilterClick != null -> {
                {
                    GlassIconButton(
                        icon = AdelantoIcons.Filter,
                        description = "Filtros",
                        onClick = onFilterClick,
                        size = GlassTokens.Size.RoundButtonSmall,
                        elevation = GlassElevation.Flat,
                    )
                }
            }
            else -> null
        },
    )
}

@LightDarkPreviews
@Composable
private fun GlassSearchFieldPreview() = GlassPreview {
    GlassSearchField(state = rememberTextFieldState(), onFilterClick = {})
}
