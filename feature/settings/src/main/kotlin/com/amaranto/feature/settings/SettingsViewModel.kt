package com.amaranto.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amaranto.data.preferences.PreferencesRepository
import com.amaranto.data.preferences.ProfilePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: PreferencesRepository,
) : ViewModel() {

    /** Nulo hasta que se leen las preferencias: así la barra de apoyo no parpadea. */
    val profile: StateFlow<ProfilePreferences?> = preferences.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMillis), null)

    fun rename(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { preferences.updateProfile { it.copy(name = name.trim()) } }
    }

    fun dismissSupportBar() {
        viewModelScope.launch { preferences.updateProfile { it.copy(supportBarDismissed = true) } }
    }
}

internal const val StopTimeoutMillis = 5_000L
