package com.amaranto.feature.editor.media

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.amaranto.core.model.block.ShapeSpec
import java.io.ByteArrayOutputStream

/** Las formas que se pueden insertar. */
enum class ShapeKind(val label: String, val isLine: Boolean) {
    RECTANGLE("Rectángulo", false),
    ROUNDED("Rectángulo redondeado", false),
    OVAL("Óvalo", false),
    TRIANGLE("Triángulo", false),
    LINE("Línea", true),
    ARROW("Flecha", true),
}

/**
 * Dibuja una forma sencilla en una imagen PNG. Así se guarda con el documento como cualquier
 * otra imagen, se mueve y se cambia de tamaño con las mismas asas, y viaja en Word y en PDF.
 */
object ShapePicture {
    private const val Width = 960
    private const val BoxHeight = 640
    private const val LineHeight = 160

    /** Medidas de la imagen en píxeles. */
    fun sizeOf(kind: ShapeKind): PixelSize = PixelSize(Width, if (kind.isLine) LineHeight else BoxHeight)

    /** Los bytes PNG de la forma descrita por [spec]: contorno, relleno (o transparente) y grosor. */
    fun render(spec: ShapeSpec): ByteArray {
        val kind = ShapeKind.valueOf(spec.kind)
        val size = sizeOf(kind)
        val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val width = spec.strokeWidth.toFloat()
        val inset = maxOf(width / 2f, 2f) + 2f
        val area = RectF(inset, inset, size.width - inset, size.height - inset)
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.stroke
            style = Paint.Style.STROKE
            strokeWidth = width
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.fill ?: 0
            style = Paint.Style.FILL
        }
        val hasFill = spec.fill != null && !kind.isLine
        val hasStroke = spec.strokeWidth > 0
        fun shape(drawFill: (Paint) -> Unit, drawLine: (Paint) -> Unit) {
            if (hasFill) drawFill(fill)
            if (hasStroke) drawLine(line)
        }
        when (kind) {
            ShapeKind.RECTANGLE -> shape({ canvas.drawRect(area, it) }, { canvas.drawRect(area, it) })
            ShapeKind.ROUNDED -> shape({ canvas.drawRoundRect(area, 90f, 90f, it) }, { canvas.drawRoundRect(area, 90f, 90f, it) })
            ShapeKind.OVAL -> shape({ canvas.drawOval(area, it) }, { canvas.drawOval(area, it) })
            ShapeKind.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(area.centerX(), area.top)
                    lineTo(area.right, area.bottom)
                    lineTo(area.left, area.bottom)
                    close()
                }
                shape({ canvas.drawPath(path, it) }, { canvas.drawPath(path, it) })
            }
            ShapeKind.LINE -> if (hasStroke) canvas.drawLine(area.left, area.centerY(), area.right, area.centerY(), line)
            ShapeKind.ARROW -> {
                val y = area.centerY()
                val head = 70f
                if (hasStroke) {
                    canvas.drawLine(area.left, y, area.right, y, line)
                    canvas.drawLine(area.right - head, y - head, area.right, y, line)
                    canvas.drawLine(area.right - head, y + head, area.right, y, line)
                }
            }
        }
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        bitmap.recycle()
        return out.toByteArray()
    }
}
