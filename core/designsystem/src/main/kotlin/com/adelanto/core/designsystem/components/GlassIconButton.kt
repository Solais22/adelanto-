package com.adelanto.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.adelanto.core.designsystem.glass.GlassElevation
import com.adelanto.core.designsystem.glass.glass
import com.adelanto.core.designsystem.icons.AdelantoIcons
import com.adelanto.core.designsystem.motion.pressClickable
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Botón circular de vidrio. Con [accented] se rellena con el color de acento. */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accented: Boolean = false,
    size: Dp = GlassTokens.Size.RoundButton,
    elevation: GlassElevation = GlassElevation.Card,
) {
    val palette = LocalGlassPalette.current
    Box(
        modifier = modifier
            .pressClickable(onClick = onClick)
            .semantics { contentDescription = description }
            .size(maxOf(size, GlassTokens.Size.Touch)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .glass(CircleShape, elevation, tint = if (accented) palette.accent else null),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(GlassTokens.Size.Icon),
                tint = if (accented) palette.onAccent else palette.content,
            )
        }
    }
}

@LightDarkPreviews
@Composable
private fun GlassIconButtonPreview() = GlassPreview {
    GlassIconButton(icon = AdelantoIcons.Edit, description = "Editar", onClick = {}, accented = true)
}
