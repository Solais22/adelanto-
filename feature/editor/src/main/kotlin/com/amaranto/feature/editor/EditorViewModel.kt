package com.amaranto.feature.editor

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.engine.Editor
import com.amaranto.core.engine.input.EditorSession
import com.amaranto.core.engine.input.LineMove
import com.amaranto.core.engine.input.LineNavigator
import com.amaranto.core.layout.DocumentLayout
import com.amaranto.core.layout.LayoutEngine
import com.amaranto.core.layout.ParagraphMeasurer
import com.amaranto.core.model.Document
import com.amaranto.core.model.position.DocPosition
import com.amaranto.data.documents.AutoSaver
import com.amaranto.data.documents.DocumentRepository
import com.amaranto.data.documents.SaveStatus
import com.amaranto.data.preferences.PreferencesRepository
import com.amaranto.data.word.WordTransfer
import com.amaranto.feature.editor.text.AndroidParagraphMeasurer
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Nombre del argumento de navegación con el identificador del documento. */
const val DocumentIdArgument = "documentId"

private const val StopTimeoutMillis = 5_000L

/** Cada cuánto se guarda como mucho mientras se escribe. */
private const val SaveDelayMillis = 1_500L

/** Estado de la carga del documento. [UNREADABLE]: existe, pero su archivo no se puede leer. */
enum class LoadState { LOADING, READY, MISSING, UNREADABLE }

@HiltViewModel
class EditorViewModel @Inject constructor(
    savedState: SavedStateHandle,
    @ApplicationContext context: Context,
    private val documents: DocumentRepository,
    private val preferences: PreferencesRepository,
    private val word: WordTransfer,
) : ViewModel() {

    val documentId: String = checkNotNull(savedState[DocumentIdArgument]) {
        "El editor necesita el identificador del documento"
    }

    /** El documento abierto. Solo se usa desde el hilo principal. */
    val session = EditorSession(Editor())

    /**
     * Cambia con cada edición o movimiento del cursor. Quien dibuja o muestra el estado de
     * [session] debe leerlo para volver a hacerlo.
     */
    var revision by mutableIntStateOf(0)
        private set

    var loadState by mutableStateOf(LoadState.LOADING)
        private set

    private val pending = MutableStateFlow<Document?>(null)
    private val mutableLayout = MutableStateFlow<DocumentLayout?>(null)

    /** Última paginación terminada; puede ir un paso por detrás de lo escrito. */
    val layout: StateFlow<DocumentLayout?> = mutableLayout.asStateFlow()

    // Un solo hilo a la vez: ni el motor ni la caché de medidas admiten concurrencia.
    private val layoutDispatcher = Dispatchers.Default.limitedParallelism(1)
    private val engine = LayoutEngine(
        AndroidParagraphMeasurer(GlassTokens.Colors.PaperInk.toArgb(), context.resources),
    )

    /** Para medir desde la pantalla: el de la paginación trabaja en su propio hilo. */
    val screenMeasurer: ParagraphMeasurer =
        AndroidParagraphMeasurer(GlassTokens.Colors.PaperInk.toArgb(), context.resources)

    /** Título del documento; vacío mientras se lee. */
    val title: StateFlow<String> = documents.documents
        .map { all -> all.firstOrNull { it.id == documentId }?.title.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMillis), "")

    val autocorrect: StateFlow<Boolean> = preferences.editing
        .map { it.autocorrect }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    // No es viewModelScope: el último guardado tiene que terminar aunque se salga del editor.
    private val saveScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** Páginas que se han guardado en la ficha del documento. */
    private var savedPages = 0

    private val saver = AutoSaver<Document>(saveScope, SaveDelayMillis) { document ->
        val pages = pageCount()
        documents.saveContent(documentId, document, pages)
        savedPages = pages
    }

    /** Si lo que se ve ya está escrito en el teléfono. */
    val saveStatus: StateFlow<SaveStatus> = saver.status

    /** Guarda sin esperar: al salir del documento o de la app. */
    fun saveNow() {
        saver.flush()
    }

    fun rename(title: String) {
        saveScope.launch { documents.rename(documentId, title) }
    }

    /** Resultado del último "Guardar como Word", hasta que la pantalla lo muestra. */
    var exportNotice by mutableStateOf<String?>(null)
        private set

    fun onExportNoticeShown() {
        exportNotice = null
    }

    /** Escribe el documento, tal como se ve ahora, en el archivo [uri]. */
    fun exportWord(uri: Uri) {
        saveScope.launch {
            exportNotice = try {
                // Tras volver del selector el documento puede estar aún cargando.
                val content = if (loadState == LoadState.READY) {
                    session.state.document
                } else {
                    documents.content(documentId)
                }
                val name = documents.documents.first().firstOrNull { it.id == documentId }?.title
                if (content == null || name == null) {
                    "No se pudo guardar: el documento ya no existe"
                } else {
                    word.save(uri, documentId, content, name)
                    "Guardado como Word"
                }
            } catch (error: IOException) {
                error.message ?: "No se pudo guardar el archivo"
            }
        }
    }

    /** Si se enseña el porcentaje al cambiar el zoom. */
    val zoomIndicator: StateFlow<Boolean> = preferences.editing
        .map { it.zoomIndicator }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    fun setZoomIndicator(shown: Boolean) {
        viewModelScope.launch { preferences.updateEditing { it.copy(zoomIndicator = shown) } }
    }

    /** Subir y bajar de línea necesita saber dónde se cortaron las líneas. */
    val lineNavigator: LineNavigator = object : LineNavigator {
        override fun lineStart(position: DocPosition): DocPosition =
            mutableLayout.value?.lineStart(position) ?: position.copy(offset = 0)

        override fun lineEnd(position: DocPosition): DocPosition =
            mutableLayout.value?.lineEnd(position) ?: position

        override fun vertical(position: DocPosition, direction: Int, goalX: Float?): LineMove? =
            mutableLayout.value?.moveVertically(position, direction, goalX)
                ?.let { LineMove(it.position, it.goalX) }
    }

    init {
        session.addListener { change ->
            revision++
            if (change.textChanged && loadState == LoadState.READY) {
                val document = session.state.document
                pending.value = document
                saver.changed(document)
            }
        }
        viewModelScope.launch {
            // StateFlow descarta los pasos intermedios si se escribe más rápido de lo que se pagina.
            pending.filterNotNull().collect { document ->
                val result = withContext(layoutDispatcher) { engine.layout(document) }
                mutableLayout.value = result
                // La paginación llega después: si cambió el número de páginas, se anota.
                if (result.pages.size != savedPages && document === session.state.document) {
                    saver.changed(document)
                }
            }
        }
        viewModelScope.launch {
            try {
                val content = documents.content(documentId)
                if (content == null) {
                    loadState = LoadState.MISSING
                } else {
                    savedPages = documents.documents.first()
                        .firstOrNull { it.id == documentId }?.pageCount ?: 0
                    session.open(content)
                    pending.value = session.state.document
                    loadState = LoadState.READY
                }
            } catch (_: IOException) {
                // No se abre ni se guarda nada: el archivo se queda como está.
                loadState = LoadState.UNREADABLE
            }
        }
    }

    private fun pageCount(): Int = mutableLayout.value?.pages?.size ?: savedPages.coerceAtLeast(1)

    override fun onCleared() {
        saver.flush()
    }
}
