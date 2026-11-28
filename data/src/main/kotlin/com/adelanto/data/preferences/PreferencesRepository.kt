package com.adelanto.data.preferences

import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val appearance: Flow<AppearancePreferences>
    val editing: Flow<EditingPreferences>
    val profile: Flow<ProfilePreferences>

    /** Muestra [preferences] en toda la app sin escribir en disco (mientras se arrastra). */
    fun previewAppearance(preferences: AppearancePreferences)

    /** Guarda el cambio, partiendo de la vista previa si hay una. */
    suspend fun updateAppearance(change: (AppearancePreferences) -> AppearancePreferences)

    suspend fun updateEditing(change: (EditingPreferences) -> EditingPreferences)

    suspend fun updateProfile(change: (ProfilePreferences) -> ProfilePreferences)
}
