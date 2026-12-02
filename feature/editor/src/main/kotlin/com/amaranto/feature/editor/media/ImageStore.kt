package com.amaranto.feature.editor.media

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.util.concurrent.ConcurrentHashMap

/** Tamaño de una imagen en píxeles. */
data class PixelSize(val width: Int, val height: Int)

/**
 * Las imágenes del documento abierto, ya decodificadas para dibujarlas. Se llena fuera del hilo
 * principal; el dibujo solo consulta lo que ya está listo.
 */
class ImageStore {
    private val bitmaps = ConcurrentHashMap<String, Bitmap>()

    /** La imagen lista para dibujar, o null si aún no se ha decodificado o no se pudo. */
    fun bitmap(mediaId: String): Bitmap? = bitmaps[mediaId]

    /** Decodifica [bytes] y la guarda con el nombre [mediaId]; false si no es una imagen. */
    fun put(mediaId: String, bytes: ByteArray): Boolean {
        val decoded = decode(bytes) ?: return false
        bitmaps[mediaId] = decoded
        return true
    }

    fun putAll(media: Map<String, ByteArray>) {
        for ((id, bytes) in media) put(id, bytes)
    }

    companion object {
        /** Lado mayor con el que se guarda cada imagen en memoria: de sobra para una hoja. */
        const val MaxSide = 2048

        /** Lo que mide la imagen en píxeles, sin decodificarla; null si no es una imagen. */
        fun measure(bytes: ByteArray): PixelSize? {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            if (options.outWidth <= 0 || options.outHeight <= 0) return null
            return PixelSize(options.outWidth, options.outHeight)
        }

        fun decode(bytes: ByteArray): Bitmap? {
            val size = measure(bytes) ?: return null
            var sample = 1
            while (maxOf(size.width, size.height) / (sample * 2) >= MaxSide) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            return try {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            } catch (_: OutOfMemoryError) {
                null
            }
        }
    }
}
