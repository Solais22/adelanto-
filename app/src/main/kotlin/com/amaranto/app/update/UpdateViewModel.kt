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

data class UpdateUiState(
    /** La versión nueva que se ofrece; null si no hay nada que mostrar. */
    val offer: UpdateOffer? = null,
    val currentVersion: String = "",
    /** Avance de la descarga (0 a 1); null si no se está descargando. */
    val progress: Float? = null,
    /** Aviso para la persona: un permiso que falta o una descarga que falló. */
    val message: String? = null,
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
        viewModelScope.launch {
            val offer = checker.latest() ?: return@launch
            val current = BuildConfig.VERSION_NAME
            if (!ReleaseParser.isNewer(offer.version, current)) return@launch
            if (prefs.getString(SkippedKey, null) == offer.version) return@launch
            state.value = UpdateUiState(offer = offer, currentVersion = current)
        }
    }

    /** «Instalar más tarde»: se cierra y se vuelve a ofrecer la próxima vez que se abra la app. */
    fun later() {
        if (state.value.progress == null) state.value = UpdateUiState()
    }

    /** «No instalar»: no se vuelve a ofrecer esta versión (una posterior sí). */
    fun skip() {
        val offer = state.value.offer ?: return
        if (state.value.progress != null) return
        prefs.edit().putString(SkippedKey, offer.version).apply()
        state.value = UpdateUiState()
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
                state.value = if (opened) {
                    UpdateUiState()
                } else {
                    current.copy(progress = null, message = "Este teléfono no pudo abrir el instalador")
                }
            } catch (error: IOException) {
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
        const val ApkMimeType = "application/vnd.android.package-archive"
    }
}
