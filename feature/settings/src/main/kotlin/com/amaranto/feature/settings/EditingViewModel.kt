package com.amaranto.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amaranto.data.preferences.EditingPreferences
import com.amaranto.data.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class EditingViewModel @Inject constructor(
    private val preferences: PreferencesRepository,
) : ViewModel() {

    val editing: StateFlow<EditingPreferences?> = preferences.editing
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopTimeoutMillis), null)

    fun update(change: (EditingPreferences) -> EditingPreferences) {
        viewModelScope.launch { preferences.updateEditing(change) }
    }
}
