package com.amaranto.feature.editor.canvas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.layout.BreakFragment
import com.amaranto.core.layout.CellFragment
import com.amaranto.core.layout.DocumentLayout
import com.amaranto.core.layout.ImageFragment
import com.amaranto.core.layout.LayoutRect
import com.amaranto.core.layout.LayoutUnits
import com.amaranto.core.layout.PageLayout
import com.amaranto.core.layout.TextFragment
import com.amaranto.core.model.block.Border
import com.amaranto.core.model.block.BorderStyle
import com.amaranto.core.model.position.DocRange
import com.amaranto.feature.editor.text.AndroidMeasuredParagraph

/** Los grosores de borde de Word van en octavos de punto. */
private const val EighthsPerPoint = 8f

private val LayoutRect.topLeft: Offset get() = Offset(left, top)
private val LayoutRect.size: Size get() = Size(width, height)

/** Dibuja las hojas visibles (y una más a cada lado), la selección, el cursor y las asas. */
fun DrawScope.drawDocument(context: CanvasContext, layout: DocumentLayout, accent: Color, caretOn: Boolean) {
    val viewport = context.viewport
    if (!viewport.ready) return
    val scale = viewport.scale
    val session = context.session
    val selection = session.state.selection
    val composing = session.composingRange
    val last = minOf(viewport.stack.count, layout.pages.size) - 1

    for (index in viewport.visiblePages()) {
        if (index > last) break
        val origin = viewport.toScreen(index, 0f, 0f)
        val selected = if (selection.isCollapsed) {
            emptyList()
        } else {
            layout.selectionRects(index, selection.start, selection.end)
        }
        val underlined = composing?.let { range: DocRange -> layout.selectionRects(index, range.start, range.end) }
            .orEmpty()
        withTransform({
            translate(origin.x, origin.y)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawPage(layout.pages[index], scale, accent)
            // Encima del texto y translúcida: así se ve también sobre un texto resaltado.
            for (rect in selected) {
                drawRect(accent.copy(alpha = GlassTokens.Editor.SelectionAlpha), rect.topLeft, rect.size)
            }
            val stroke = GlassTokens.Editor.ComposingStroke.toPx() / scale
            for (rect in underlined) {
                drawLine(
                    GlassTokens.Colors.PaperInk,
                    Offset(rect.left, rect.bottom - stroke),
                    Offset(rect.right, rect.bottom - stroke),
                    strokeWidth = stroke,
                )
            }
        }
    }

    if (selection.isCollapsed && caretOn) {
        context.caretOnScreen(selection.focus)?.let { (top, bottom) ->
            drawLine(accent, top, bottom, strokeWidth = GlassTokens.Editor.CaretWidth.toPx())
        }
    }
    val radius = GlassTokens.Editor.HandleRadius.toPx()
    for (place in context.handles(radius)) {
        // El trazo une cada asa con su extremo de la selección.
        if (place.handle != Handle.CARET) {
            drawLine(accent, place.caretTop, place.caretBottom, strokeWidth = GlassTokens.Editor.CaretWidth.toPx())
        }
        drawCircle(accent, radius, place.center)
        drawCircle(
            GlassTokens.Colors.Paper,
            radius,
            place.center,
            style = Stroke(GlassTokens.Editor.CaretWidth.toPx()),
        )
    }
}

/** Una hoja en sus propias unidades; [scale] convierte medidas de pantalla a esas unidades. */
private fun DrawScope.drawPage(page: PageLayout, scale: Float, accent: Color) {
    val corner = GlassTokens.Editor.PageCorner.toPx() / scale
    // La hoja siempre es opaca para que el texto se lea bien.
    drawRoundRect(
        page.setup.color?.let { Color(it) } ?: GlassTokens.Colors.Paper,
        size = Size(page.width, page.height),
        cornerRadius = CornerRadius(corner, corner),
    )
    for (fragment in page.fragments) {
        when (fragment) {
            is CellFragment -> drawCell(fragment)
            is TextFragment -> drawText(fragment)
            is ImageFragment -> {
                // Los archivos con imágenes llegan en la etapa 2.4; mientras, un hueco.
                val bounds = fragment.bounds
                drawRect(
                    accent.copy(alpha = GlassTokens.Editor.PlaceholderAlpha),
                    bounds.topLeft,
                    bounds.size,
                )
                drawRect(accent, bounds.topLeft, bounds.size, style = Stroke(LayoutUnits.PerPoint.toFloat()))
            }
            is BreakFragment -> {
                val bounds = fragment.bounds
                val middle = (bounds.top + bounds.bottom) / 2
                val dash = LayoutUnits.PerPoint * 3f
                drawLine(
                    accent,
                    Offset(bounds.left, middle),
                    Offset(bounds.right, middle),
                    strokeWidth = LayoutUnits.PerPoint / 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
                )
            }
        }
    }
}

private fun DrawScope.drawText(fragment: TextFragment) {
    val measured = fragment.measured as? AndroidMeasuredParagraph ?: return
    drawIntoCanvas { canvas ->
        val native = canvas.nativeCanvas
        native.save()
        native.translate(fragment.x, fragment.paragraphTop)
        measured.draw(native, fragment.firstLine, fragment.lastLine)
        native.restore()
    }
}

private fun DrawScope.drawCell(cell: CellFragment) {
    val bounds = cell.bounds
    cell.shading?.let { drawRect(Color(it), bounds.topLeft, bounds.size) }
    val topRight = Offset(bounds.right, bounds.top)
    val bottomLeft = Offset(bounds.left, bounds.bottom)
    val bottomRight = Offset(bounds.right, bounds.bottom)
    cell.top?.let { drawBorder(it, bounds.topLeft, topRight) }
    cell.bottom?.let { drawBorder(it, bottomLeft, bottomRight) }
    drawBorder(cell.start, bounds.topLeft, bottomLeft)
    drawBorder(cell.end, topRight, bottomRight)
}

private fun DrawScope.drawBorder(border: Border, from: Offset, to: Offset) {
    if (border.style == BorderStyle.NONE) return
    val width = border.widthEighthPoints * LayoutUnits.PerPoint / EighthsPerPoint
    val dash = LayoutUnits.PerPoint * 3f
    drawLine(
        color = border.color?.let { Color(it) } ?: GlassTokens.Colors.PaperInk,
        start = from,
        end = to,
        strokeWidth = width,
        pathEffect = if (border.style == BorderStyle.DASHED) {
            PathEffect.dashPathEffect(floatArrayOf(dash, dash))
        } else {
            null
        },
    )
}
