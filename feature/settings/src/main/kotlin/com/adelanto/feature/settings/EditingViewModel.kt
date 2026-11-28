package com.adelanto.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adelanto.data.preferences.EditingPreferences
import com.adelanto.data.preferences.PreferencesRepository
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
