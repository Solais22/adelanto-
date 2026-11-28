package com.amaranto.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amaranto.data.documents.DocumentRepository
import com.amaranto.data.model.DocumentSummary
import com.amaranto.data.preferences.AppearancePreferences
import com.amaranto.data.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AppUiState(
    val appearance: AppearancePreferences,
    /** Documento de la mini barra "Continuar editando". */
    val lastDocument: DocumentSummary?,
)

@HiltViewModel
class AppViewModel @Inject constructor(
    preferences: PreferencesRepository,
    documents: DocumentRepository,
) : ViewModel() {

    private val lastOpenedId = MutableStateFlow<String?>(null)

    /** Nulo hasta que se leen las preferencias: así no parpadea el tema por omisión. */
    val uiState: StateFlow<AppUiState?> =
        combine(preferences.appearance, documents.documents, lastOpenedId) { appearance, all, id ->
            AppUiState(
                appearance = appearance,
                // El último abierto; si aún no se abrió ninguno, el modificado más reciente.
                lastDocument = all.firstOrNull { it.id == id } ?: all.firstOrNull(),
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun onDocumentOpened(id: String) {
        lastOpenedId.value = id
    }
}
