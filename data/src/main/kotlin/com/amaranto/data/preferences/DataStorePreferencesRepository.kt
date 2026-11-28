package com.amaranto.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DataStorePreferencesRepository(
    private val store: DataStore<Preferences>,
) : PreferencesRepository {

    /** Si el archivo no se puede leer, la app sigue con los valores por omisión. */
    private val stored: Flow<Preferences> = store.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    private val storedAppearance = stored.map(PreferencesCodec::readAppearance)
    private val preview = MutableStateFlow<AppearancePreferences?>(null)
    private val appearanceWrites = Mutex()

    override val appearance: Flow<AppearancePreferences> =
        combine(storedAppearance, preview) { saved, pending -> pending ?: saved }
            .distinctUntilChanged()

    override val editing: Flow<EditingPreferences> =
        stored.map(PreferencesCodec::readEditing).distinctUntilChanged()

    override val profile: Flow<ProfilePreferences> =
        stored.map(PreferencesCodec::readProfile).distinctUntilChanged()

    override fun previewAppearance(preferences: AppearancePreferences) {
        preview.value = preferences
    }

    override suspend fun updateAppearance(change: (AppearancePreferences) -> AppearancePreferences) {
        // Los guardados van de uno en uno para que cada uno parta del anterior.
        appearanceWrites.withLock {
            val base = preview.value ?: storedAppearance.first()
            val result = change(base)
            // La vista previa se mantiene hasta que el disco refleja el valor: evita parpadeos.
            preview.value = result
            try {
                val written = store.edit { PreferencesCodec.writeAppearance(it, result) }
                // Se espera el valor tal como se lee (ya acotado a sus rangos válidos).
                val expected = PreferencesCodec.readAppearance(written)
                storedAppearance.first { it == expected }
            } finally {
                preview.compareAndSet(result, null)
            }
        }
    }

    override suspend fun updateEditing(change: (EditingPreferences) -> EditingPreferences) {
        store.edit { PreferencesCodec.writeEditing(it, change(PreferencesCodec.readEditing(it))) }
    }

    override suspend fun updateProfile(change: (ProfilePreferences) -> ProfilePreferences) {
        store.edit { PreferencesCodec.writeProfile(it, change(PreferencesCodec.readProfile(it))) }
    }
}
