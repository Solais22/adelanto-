package com.adelanto.feature.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adelanto.data.documents.DocumentRepository
import com.adelanto.data.model.TemplateCategory
import com.adelanto.data.model.TemplateKind
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TemplatesViewModel @Inject constructor(
    private val documents: DocumentRepository,
) : ViewModel() {

    private val state = MutableStateFlow(TemplatesUiState())
    val uiState: StateFlow<TemplatesUiState> = state.asStateFlow()

    fun onCategoryChange(category: TemplateCategory?) = state.update {
        it.copy(category = category, templates = templatesFor(category, it.query))
    }

    fun onQueryChange(query: String) = state.update {
        it.copy(query = query, templates = templatesFor(it.category, query))
    }

    fun onToggleSearch() = state.update {
        it.copy(searching = !it.searching, query = "", templates = templatesFor(it.category, ""))
    }

    fun create(template: TemplateKind) {
        viewModelScope.launch {
            val id = documents.create(template)
            state.update { it.copy(documentToOpen = id) }
        }
    }

    fun onDocumentOpened() = state.update { it.copy(documentToOpen = null) }
}
