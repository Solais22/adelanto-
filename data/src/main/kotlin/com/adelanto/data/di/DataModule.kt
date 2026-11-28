package com.adelanto.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.adelanto.data.documents.DocumentRepository
import com.adelanto.data.documents.InMemoryDocumentRepository
import com.adelanto.data.preferences.DataStorePreferencesRepository
import com.adelanto.data.preferences.PreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { context.preferencesDataStoreFile("ajustes") },
        )

    @Provides
    @Singleton
    fun providePreferencesRepository(store: DataStore<Preferences>): PreferencesRepository =
        DataStorePreferencesRepository(store)

    @Provides
    @Singleton
    fun provideDocumentRepository(): DocumentRepository = InMemoryDocumentRepository()
}
