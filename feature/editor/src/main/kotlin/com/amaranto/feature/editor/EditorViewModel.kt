package com.amaranto.feature.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amaranto.data.documents.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Nombre del argumento de navegación con el identificador del documento. */
const val DocumentIdArgument = "documentId"

private const val StopTimeoutMillis = 5_000L

@HiltViewModel
class EditorViewModel @Inject constructor(
    savedState: SavedStateHandle,
    documents: DocumentRepository,
) : ViewModel() {

    val documentId: String = checkNotNull(savedState[DocumentIdArgument]) {
        "El editor necesita el identificador del documento"
    }

    /** Título del documento; vacío mientras se lee. */
    val title: StateFlow<String> = documents.documents
        .map { all -> all.firstOrNull { it.id == documentId }?.title.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMillis), "")
}
