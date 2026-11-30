package com.amaranto.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amaranto.data.documents.DocumentRepository
import com.amaranto.data.documents.matching
import com.amaranto.data.model.TemplateKind
import com.amaranto.data.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val RecentCount = 5
private const val StopTimeoutMillis = 5_000L

private data class HomeInput(
    val query: String = "",
    val favoritesOnly: Boolean = false,
    val documentToOpen: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val documents: DocumentRepository,
    preferences: PreferencesRepository,
) : ViewModel() {

    private val input = MutableStateFlow(HomeInput())

    val uiState: StateFlow<HomeUiState> =
        combine(documents.documents, preferences.profile, input) { all, profile, current ->
            val filtering = current.query.isNotBlank() || current.favoritesOnly
            HomeUiState(
                loaded = true,
                name = profile.name,
                query = current.query,
                favoritesOnly = current.favoritesOnly,
                featured = all.firstOrNull(),
                recents = all.drop(1).take(RecentCount),
                results = if (filtering) {
                    all.matching(current.query).filter { !current.favoritesOnly || it.favorite }
                } else {
                    null
                },
                now = Instant.now(),
                documentToOpen = current.documentToOpen,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMillis), HomeUiState())

    fun onQueryChange(query: String) = input.update { it.copy(query = query) }

    fun onFavoritesOnlyChange(favoritesOnly: Boolean) =
        input.update { it.copy(favoritesOnly = favoritesOnly) }

    fun create(template: TemplateKind) {
        viewModelScope.launch {
            val id = documents.create(template)
            input.update { it.copy(documentToOpen = id) }
        }
    }

    fun onDocumentOpened() = input.update { it.copy(documentToOpen = null) }
}
