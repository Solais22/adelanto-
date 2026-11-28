package com.adelanto.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.adelanto.core.designsystem.glass.GlassElevation
import com.adelanto.core.designsystem.glass.glass
import com.adelanto.core.designsystem.icons.AdelantoIcons
import com.adelanto.core.designsystem.motion.pressClickable
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Opción de una hoja. Si está [selected] se rellena con el acento y muestra una marca. */
@Composable
fun SheetAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    val palette = LocalGlassPalette.current
    val color = if (selected) palette.onAccent else palette.content
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressClickable(onClick = onClick)
            .semantics { this.selected = selected }
            .glass(
                shape = CircleShape,
                elevation = GlassElevation.Flat,
                tint = if (selected) palette.accent else null,
            )
            .heightIn(min = GlassTokens.Size.SearchHeight)
            .padding(horizontal = GlassTokens.Space.L),
        horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.M),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(GlassTokens.Size.Icon), tint = color)
        Text(label, style = MaterialTheme.typography.titleMedium, color = color, modifier = Modifier.weight(1f))
        if (selected) {
            Icon(
                imageVector = AdelantoIcons.Check,
                contentDescription = null,
                modifier = Modifier.size(GlassTokens.Size.IconSmall),
                tint = color,
            )
        }
    }
}

@LightDarkPreviews
@Composable
private fun SheetActionPreview() = GlassPreview {
    SheetAction(icon = AdelantoIcons.Edit, label = "Cambiar nombre", onClick = {})
}
