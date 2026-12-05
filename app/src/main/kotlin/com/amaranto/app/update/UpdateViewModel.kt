package com.amaranto.app.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amaranto.app.BuildConfig
import com.amaranto.core.model.log.AppLog
import com.amaranto.data.update.ReleaseNote
import com.amaranto.data.update.ReleaseParser
import com.amaranto.data.update.UpdateChecker
import com.amaranto.data.update.UpdateOffer
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class UpdateUiState(
    /** La versión nueva que se ofrece; null si no hay nada que mostrar. */
    val offer: UpdateOffer? = null,
    val currentVersion: String = "",
    /** Avance de la descarga (0 a 1); null si no se está descargando. */
    val progress: Float? = null,
    /** Aviso para la persona: un permiso que falta o una descarga que falló. */
    val message: String? = null,
    /** Si se está buscando una actualización a mano. */
    val checking: Boolean = false,
    /** Resultado de la última búsqueda a mano («Ya tienes la última versión»…). */
    val checkMessage: String? = null,
    /** Las versiones publicadas y lo que trajo cada una. */
    val notes: List<ReleaseNote> = emptyList(),
    val notesLoading: Boolean = false,
    val notesFailed: Boolean = false,
    /** La app acaba de actualizarse: hay que mostrar las novedades una vez. */
    val openWhatsNew: Boolean = false,
)

/**
 * Al abrir la app consulta GitHub Releases una vez; si hay una versión más nueva ofrece
 * descargarla e instalarla encima (la firma es la misma, así que los documentos se conservan).
 */
@HiltViewModel
class UpdateViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val checker: UpdateChecker,
) : ViewModel() {

    private val state = MutableStateFlow(UpdateUiState())
    val uiState: StateFlow<UpdateUiState> = state.asStateFlow()

    private val prefs = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)

    init {
        val current = BuildConfig.VERSION_NAME
        val seen = prefs.getString(SeenKey, null)
        // Primera instalación: no hay nada «nuevo» que contar. Tras actualizar, sí.
        if (seen == null) prefs.edit().putString(SeenKey, current).apply()
        state.update {
            it.copy(
                currentVersion = current,
                notes = readCache(),
                openWhatsNew = seen != null && seen != current,
            )
        }
        viewModelScope.launch {
            val offer = checker.latest() ?: return@launch
            if (!ReleaseParser.isNewer(offer.version, current)) return@launch
            if (prefs.getString(SkippedKey, null) == offer.version) return@launch
            state.update { it.copy(offer = offer) }
        }
    }

    /** «Instalar más tarde»: se cierra y se vuelve a ofrecer la próxima vez que se abra la app. */
    fun later() {
        if (state.value.progress == null) state.update { it.copy(offer = null, message = null) }
    }

    /** Las novedades ya se abrieron tras actualizar: no se vuelven a abrir solas. */
    fun whatsNewOpened() {
        prefs.edit().putString(SeenKey, BuildConfig.VERSION_NAME).apply()
        state.update { it.copy(openWhatsNew = false) }
    }

    /** Trae de GitHub las versiones publicadas; sin internet se queda con las últimas guardadas. */
    fun loadNotes() {
        if (state.value.notesLoading) return
        state.update { it.copy(notesLoading = true, notesFailed = false) }
        viewModelScope.launch {
            val notes = checker.history()
            if (notes != null) writeCache(notes)
            state.update {
                it.copy(notesLoading = false, notes = notes ?: it.notes, notesFailed = notes == null && it.notes.isEmpty())
            }
        }
    }

    /** «Buscar actualizaciones» a mano: ofrece la versión nueva (aunque se hubiera omitido). */
    fun checkNow() {
        if (state.value.checking) return
        state.update { it.copy(checking = true, checkMessage = null) }
        viewModelScope.launch {
            val offer = checker.latest()
            val current = BuildConfig.VERSION_NAME
            state.update {
                when {
                    offer == null -> it.copy(checking = false, checkMessage = "No se pudo consultar GitHub. Revisa tu conexión")
                    ReleaseParser.isNewer(offer.version, current) -> it.copy(checking = false, offer = offer, checkMessage = null)
                    else -> it.copy(checking = false, checkMessage = "Ya tienes la última versión ($current)")
                }
            }
        }
    }

    private fun writeCache(notes: List<ReleaseNote>) {
        val array = JSONArray()
        notes.forEach { note ->
            array.put(
                JSONObject()
                    .put("v", note.version).put("t", note.title).put("d", note.date)
                    .put("c", JSONArray(note.changes)),
            )
        }
        prefs.edit().putString(CacheKey, array.toString()).apply()
    }

    private fun readCache(): List<ReleaseNote> = try {
        val array = JSONArray(prefs.getString(CacheKey, null) ?: "[]")
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val changes = item.getJSONArray("c")
            ReleaseNote(
                version = item.getString("v"),
                title = item.getString("t"),
                date = item.getString("d"),
                changes = (0 until changes.length()).map { changes.getString(it) },
            )
        }
    } catch (_: JSONException) {
        emptyList()
    }

    /** «No instalar»: no se vuelve a ofrecer esta versión (una posterior sí). */
    fun skip() {
        val offer = state.value.offer ?: return
        if (state.value.progress != null) return
        prefs.edit().putString(SkippedKey, offer.version).apply()
        state.update { it.copy(offer = null, message = null) }
    }

    fun install() {
        val current = state.value
        val offer = current.offer ?: return
        if (current.progress != null) return
        if (!context.packageManager.canRequestPackageInstalls()) {
            // Android pide permitir una vez que Amaranto instale apps; luego se toca Instalar otra vez.
            state.update { it.copy(message = "Permite a Amaranto instalar apps y vuelve a tocar Instalar") }
            launch(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")),
            )
            return
        }
        state.update { it.copy(progress = 0f, message = null) }
        viewModelScope.launch {
            try {
                val apk = File(context.cacheDir, "updates/Amaranto-${offer.version}.apk")
                checker.download(offer.apkUrl, apk) { value -> state.update { it.copy(progress = value) } }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.archivos", apk)
                val opened = launch(
                    Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, ApkMimeType)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
                )
                state.update {
                    if (opened) {
                        it.copy(offer = null, progress = null, message = null)
                    } else {
                        it.copy(progress = null, message = "Este teléfono no pudo abrir el instalador")
                    }
                }
            } catch (error: IOException) {
                AppLog.e("Actualización", "Fallo de archivo", error)
                state.update { it.copy(progress = null, message = error.message ?: "No se pudo descargar") }
            }
        }
    }

    private fun launch(intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }

    private companion object {
        const val PrefsName = "actualizaciones"
        const val SkippedKey = "omitida"
        const val SeenKey = "version_vista"
        const val CacheKey = "novedades"
        const val ApkMimeType = "application/vnd.android.package-archive"
    }
}
