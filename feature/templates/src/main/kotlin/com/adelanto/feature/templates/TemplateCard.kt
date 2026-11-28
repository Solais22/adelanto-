package com.adelanto.feature.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import com.adelanto.core.designsystem.components.DocumentThumbnail
import com.adelanto.core.designsystem.components.GlassCard
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.tokens.GlassTokens
import com.adelanto.core.ui.layout
import com.adelanto.core.ui.tint
import com.adelanto.data.format.DateLabels
import com.adelanto.data.model.TemplateKind

/** Tarjeta de la galería: miniatura grande, nombre y número de páginas. */
@Composable
internal fun TemplateCard(
    template: TemplateKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs),
        ) {
            DocumentThumbnail(
                tint = template.color.tint,
                layout = template.layout,
                size = DpSize(GlassTokens.Size.GridPaperWidth, GlassTokens.Size.GridPaperHeight),
                modifier = Modifier.padding(bottom = GlassTokens.Space.S),
            )
            Text(
                text = template.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = DateLabels.pages(template.pageCount),
                style = MaterialTheme.typography.bodySmall,
                color = LocalGlassPalette.current.contentSecondary,
            )
        }
    }
}
