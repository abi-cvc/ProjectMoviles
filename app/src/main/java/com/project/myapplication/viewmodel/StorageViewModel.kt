package com.project.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.project.myapplication.data.storage.DataStoreStorage
import com.project.myapplication.data.storage.EncryptedStorage
import com.project.myapplication.data.storage.SharedPrefStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class Compartment(val label: String, val description: String) {
    SHARED_PREF("SharedPref", "Texto plano · XML"),
    DATASTORE("DataStore", "Flow reactivo · Proto"),
    ENCRYPTED("Cifrado", "AES-256 · KeyStore")
}

sealed class StorageResult {
    object Idle : StorageResult()
    object Loading : StorageResult()
    data class SaveOk(val compartment: Compartment) : StorageResult()
    data class Found(val value: String, val compartment: Compartment) : StorageResult()
    data class NotFound(val key: String) : StorageResult()
    data class Error(val message: String) : StorageResult()
}

class StorageViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPref = SharedPrefStorage(application)
    private val dataStore = DataStoreStorage(application)
    private val encrypted = EncryptedStorage(application)

    private val _saveResult = MutableStateFlow<StorageResult>(StorageResult.Idle)
    val saveResult: StateFlow<StorageResult> = _saveResult.asStateFlow()

    private val _retrieveResult = MutableStateFlow<StorageResult>(StorageResult.Idle)
    val retrieveResult: StateFlow<StorageResult> = _retrieveResult.asStateFlow()

    fun save(key: String, value: String, compartment: Compartment) {
        viewModelScope.launch {
            _saveResult.value = StorageResult.Loading
            try {
                when (compartment) {
                    Compartment.SHARED_PREF -> sharedPref.save(key, value)
                    Compartment.DATASTORE -> dataStore.save(key, value)
                    Compartment.ENCRYPTED -> encrypted.save(key, value)
                }
                _saveResult.value = StorageResult.SaveOk(compartment)
            } catch (e: Exception) {
                _saveResult.value = StorageResult.Error(e.message ?: "Error al guardar")
            }
        }
    }

    fun retrieve(key: String, compartment: Compartment) {
        viewModelScope.launch {
            _retrieveResult.value = StorageResult.Loading
            try {
                val value = when (compartment) {
                    Compartment.SHARED_PREF -> sharedPref.get(key)
                    Compartment.DATASTORE -> dataStore.get(key)
                    Compartment.ENCRYPTED -> encrypted.get(key)
                }
                _retrieveResult.value = if (value != null) {
                    StorageResult.Found(value, compartment)
                } else {
                    StorageResult.NotFound(key)
                }
            } catch (e: Exception) {
                _retrieveResult.value = StorageResult.Error(e.message ?: "Error al recuperar")
            }
        }
    }
}
