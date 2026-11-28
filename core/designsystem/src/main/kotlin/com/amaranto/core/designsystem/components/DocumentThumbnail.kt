package com.amaranto.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.DpSize
import com.amaranto.core.designsystem.tokens.GlassTokens

/** Color de etiqueta de un documento. */
enum class DocumentTint { Blue, Orange, Green, Violet, Pink }

val DocumentTint.color
    get() = when (this) {
        DocumentTint.Blue -> GlassTokens.Colors.DocBlue
        DocumentTint.Orange -> GlassTokens.Colors.DocOrange
        DocumentTint.Green -> GlassTokens.Colors.DocGreen
        DocumentTint.Violet -> GlassTokens.Colors.DocViolet
        DocumentTint.Pink -> GlassTokens.Colors.DocPink
    }

/** Disposición de la miniatura, para distinguir las plantillas. */
enum class ThumbnailLayout { Text, Blank, SideBar, Letter, Report }

/** Anchos relativos de las líneas de texto simuladas. */
private val LineWidths = listOf(0.80f, 0.64f, 0.76f, 0.52f, 0.72f)

/** Miniatura de una hoja de papel. Es decorativa: el nombre se lee en el texto de al lado. */
@Composable
fun DocumentThumbnail(
    tint: DocumentTint,
    modifier: Modifier = Modifier,
    layout: ThumbnailLayout = ThumbnailLayout.Text,
    size: DpSize = DpSize(GlassTokens.Size.ThumbnailWidth, GlassTokens.Size.ThumbnailHeight),
) {
    val accent = tint.color
    Canvas(
        modifier
            .size(size)
            .clip(RoundedCornerShape(GlassTokens.Radius.Thumbnail)),
    ) {
        val width = this.size.width
        val height = this.size.height
        val lineHeight = height * 0.045f
        val corner = CornerRadius(lineHeight / 2f)
        drawRect(GlassTokens.Colors.Paper)

        fun line(x: Float, y: Float, w: Float, color: androidx.compose.ui.graphics.Color) =
            drawRoundRect(color, Offset(x, y), Size(w, lineHeight), corner)

        fun body(x: Float, top: Float, available: Float, count: Int) {
            repeat(count) { index ->
                line(
                    x = x,
                    y = top + index * height * 0.12f,
                    w = available * LineWidths[index % LineWidths.size],
                    color = GlassTokens.Colors.PaperLine,
                )
            }
        }

        when (layout) {
            ThumbnailLayout.Blank -> Unit
            ThumbnailLayout.Text -> {
                drawRect(accent, size = Size(width, height * 0.14f))
                body(x = width * 0.14f, top = height * 0.30f, available = width * 0.86f, count = 5)
            }
            ThumbnailLayout.SideBar -> {
                drawRect(accent, size = Size(width * 0.32f, height))
                drawCircle(GlassTokens.Colors.Paper, width * 0.09f, Offset(width * 0.16f, height * 0.16f))
                body(x = width * 0.40f, top = height * 0.14f, available = width * 0.65f, count = 6)
            }
            ThumbnailLayout.Letter -> {
                line(width * 0.54f, height * 0.12f, width * 0.32f, accent)
                body(x = width * 0.14f, top = height * 0.34f, available = width * 0.90f, count = 5)
            }
            ThumbnailLayout.Report -> {
                line(width * 0.14f, height * 0.12f, width * 0.55f, accent)
                body(x = width * 0.14f, top = height * 0.26f, available = width * 0.86f, count = 3)
                repeat(3) { index ->
                    val bar = height * (0.10f + index * 0.06f)
                    drawRect(
                        color = accent,
                        topLeft = Offset(width * (0.18f + index * 0.24f), height * 0.90f - bar),
                        size = Size(width * 0.14f, bar),
                    )
                }
            }
        }
    }
}

@LightDarkPreviews
@Composable
private fun DocumentThumbnailPreview() = GlassPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S)) {
        ThumbnailLayout.entries.forEach { DocumentThumbnail(DocumentTint.Violet, layout = it) }
    }
}
