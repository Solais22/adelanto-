package com.amaranto.feature.editor.media

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import com.amaranto.core.layout.ImageFragment

/** Un solo [Paint] para imágenes: suavizado al escalar. */
private val ImagePaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)

/**
 * Dibuja [fragment] con su recorte y su giro dentro del hueco que le dio la maquetación. Un
 * cuarto de vuelta cambia el ancho por el alto, igual que al maquetar.
 */
fun Canvas.drawImageFragment(fragment: ImageFragment, bitmap: Bitmap) {
    val bounds = fragment.bounds
    val image = fragment.image
    val crop = image.crop
    val source = Rect(
        (bitmap.width * crop.left).toInt(),
        (bitmap.height * crop.top).toInt(),
        (bitmap.width * (1f - crop.right)).toInt().coerceAtLeast(1),
        (bitmap.height * (1f - crop.bottom)).toInt().coerceAtLeast(1),
    )
    val turned = image.rotationDegrees == 90 || image.rotationDegrees == 270
    val width = if (turned) bounds.bottom - bounds.top else bounds.right - bounds.left
    val height = if (turned) bounds.right - bounds.left else bounds.bottom - bounds.top
    val centerX = (bounds.left + bounds.right) / 2
    val centerY = (bounds.top + bounds.bottom) / 2
    save()
    translate(centerX, centerY)
    rotate(image.rotationDegrees.toFloat())
    drawBitmap(bitmap, source, RectF(-width / 2, -height / 2, width / 2, height / 2), ImagePaint)
    restore()
}
