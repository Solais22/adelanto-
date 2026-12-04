package com.amaranto.feature.editor.media

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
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
    private const val Stroke = 14f

    /** Medidas de la imagen en píxeles. */
    fun sizeOf(kind: ShapeKind): PixelSize = PixelSize(Width, if (kind.isLine) LineHeight else BoxHeight)

    /** Los bytes PNG de la forma [kind] con el color [argb] (relleno suave y contorno firme). */
    fun render(kind: ShapeKind, argb: Int): ByteArray {
        val size = sizeOf(kind)
        val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val inset = Stroke
        val area = RectF(inset, inset, size.width - inset, size.height - inset)
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = argb
            style = Paint.Style.STROKE
            strokeWidth = Stroke
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (argb and 0x00FFFFFF) or 0x38000000
            style = Paint.Style.FILL
        }
        when (kind) {
            ShapeKind.RECTANGLE -> {
                canvas.drawRect(area, fill)
                canvas.drawRect(area, line)
            }
            ShapeKind.ROUNDED -> {
                canvas.drawRoundRect(area, 90f, 90f, fill)
                canvas.drawRoundRect(area, 90f, 90f, line)
            }
            ShapeKind.OVAL -> {
                canvas.drawOval(area, fill)
                canvas.drawOval(area, line)
            }
            ShapeKind.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(area.centerX(), area.top)
                    lineTo(area.right, area.bottom)
                    lineTo(area.left, area.bottom)
                    close()
                }
                canvas.drawPath(path, fill)
                canvas.drawPath(path, line)
            }
            ShapeKind.LINE -> canvas.drawLine(area.left, area.centerY(), area.right, area.centerY(), line)
            ShapeKind.ARROW -> {
                val y = area.centerY()
                val head = 70f
                canvas.drawLine(area.left, y, area.right, y, line)
                canvas.drawLine(area.right - head, y - head, area.right, y, line)
                canvas.drawLine(area.right - head, y + head, area.right, y, line)
            }
        }
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        bitmap.recycle()
        return out.toByteArray()
    }
}
