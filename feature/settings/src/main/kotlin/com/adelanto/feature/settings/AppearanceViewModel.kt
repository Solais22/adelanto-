package com.adelanto.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adelanto.data.preferences.AppearancePreferences
import com.adelanto.data.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AppearanceViewModel @Inject constructor(
    private val preferences: PreferencesRepository,
) : ViewModel() {

    /** Nulo hasta que se leen las preferencias. */
    val appearance: StateFlow<AppearancePreferences?> = preferences.appearance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMillis), null)

    /** Aplica el cambio en vivo sin escribir en disco (mientras se arrastra un deslizador). */
    fun preview(change: (AppearancePreferences) -> AppearancePreferences) {
        val current = appearance.value ?: return
        preferences.previewAppearance(change(current))
    }

    /** Guarda el cambio. Sin argumento, guarda lo que se esté previsualizando. */
    fun save(change: (AppearancePreferences) -> AppearancePreferences = { it }) {
        viewModelScope.launch { preferences.updateAppearance(change) }
    }
}
