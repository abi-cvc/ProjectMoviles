package com.project.myapplication.data.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

// La extensión debe estar a nivel de fichero para garantizar una sola instancia por proceso
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "datastore_prefs")

/**
 * Almacenamiento moderno basado en Kotlin Flow.
 * No bloquea el hilo principal; las operaciones son suspending functions.
 * Reemplaza SharedPreferences en código nuevo con Android Jetpack.
 */
class DataStoreStorage(private val context: Context) {

    suspend fun save(key: String, value: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey(key)] = value
        }
    }

    // first() toma el snapshot actual del Flow sin necesidad de colectarlo indefinidamente
    suspend fun get(key: String): String? {
        return context.dataStore.data.first()[stringPreferencesKey(key)]
    }
}
