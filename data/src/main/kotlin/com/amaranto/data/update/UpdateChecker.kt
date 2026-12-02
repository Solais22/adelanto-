package com.amaranto.data.update

import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Consulta GitHub Releases y descarga el APK de la versión nueva. Solo usa HTTPS a GitHub. */
class UpdateChecker(private val repository: String = Repository) {

    /**
     * La última versión publicada, o null si no se pudo consultar (sin internet, límite de GitHub…).
     * Nunca lanza: una consulta que falla no debe estorbar al abrir la app.
     */
    suspend fun latest(): UpdateOffer? = withContext(Dispatchers.IO) {
        try {
            val connection = open("https://api.github.com/repos/$repository/releases/latest")
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
                val json = connection.inputStream.use { stream ->
                    val bytes = stream.readNBytes(MaxResponse + 1)
                    if (bytes.size > MaxResponse) return@withContext null
                    String(bytes, Charsets.UTF_8)
                }
                ReleaseParser.parse(json)
            } finally {
                connection.disconnect()
            }
        } catch (_: IOException) {
            null
        } catch (_: RuntimeException) {
            null
        }
    }

    /**
     * Las últimas versiones publicadas con sus novedades, o null si no se pudo consultar.
     * Nunca lanza.
     */
    suspend fun history(): List<ReleaseNote>? = withContext(Dispatchers.IO) {
        try {
            val connection = open("https://api.github.com/repos/$repository/releases?per_page=$HistorySize")
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
                val json = connection.inputStream.use { stream ->
                    val bytes = stream.readNBytes(MaxResponse + 1)
                    if (bytes.size > MaxResponse) return@withContext null
                    String(bytes, Charsets.UTF_8)
                }
                ReleaseParser.parseList(json)
            } finally {
                connection.disconnect()
            }
        } catch (_: IOException) {
            null
        } catch (_: RuntimeException) {
            null
        }
    }

    /**
     * Baja el APK de [url] a [target], avisando del avance (0 a 1) en [onProgress].
     *
     * @throws IOException si la descarga falla o llega incompleta.
     */
    suspend fun download(url: String, target: File, onProgress: (Float) -> Unit) = withContext(Dispatchers.IO) {
        if (!isGitHub(url)) throw IOException("La descarga no viene de GitHub")
        target.parentFile?.let { folder ->
            folder.mkdirs()
            // Solo se conserva la descarga en curso.
            folder.listFiles()?.forEach { it.delete() }
        }
        val partial = File(target.path + ".parte")
        val connection = open(url)
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("GitHub respondió ${connection.responseCode}")
            }
            // Tras las redirecciones el archivo sigue debiendo venir de GitHub.
            if (!isGitHub(connection.url.toString())) throw IOException("La descarga no viene de GitHub")
            val total = connection.contentLengthLong
            var received = 0L
            var lastReported = -1
            connection.inputStream.use { input ->
                partial.outputStream().use { output ->
                    val buffer = ByteArray(BufferSize)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        received += read
                        if (total > 0) {
                            val percent = (received * 100 / total).toInt()
                            if (percent != lastReported) {
                                lastReported = percent
                                onProgress(percent / 100f)
                            }
                        }
                    }
                }
            }
            if (received == 0L || (total > 0 && received != total)) throw IOException("La descarga quedó incompleta")
            if (!partial.renameTo(target)) throw IOException("No se pudo guardar la descarga")
        } catch (error: IOException) {
            partial.delete()
            throw error
        } finally {
            connection.disconnect()
        }
    }

    private fun open(url: String): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = TimeoutMillis
        connection.readTimeout = TimeoutMillis
        connection.setRequestProperty("User-Agent", "Amaranto")
        return connection
    }

    private fun isGitHub(url: String): Boolean {
        val parsed = try {
            URL(url)
        } catch (_: java.net.MalformedURLException) {
            return false
        }
        val host = parsed.host.lowercase()
        return parsed.protocol == "https" &&
            (host == "github.com" || host.endsWith(".github.com") || host.endsWith(".githubusercontent.com"))
    }

    companion object {
        const val Repository = "Solais22/amaranto"
        private const val TimeoutMillis = 10_000
        private const val BufferSize = 16 * 1024
        private const val MaxResponse = 512 * 1024
        private const val HistorySize = 15
    }
}
