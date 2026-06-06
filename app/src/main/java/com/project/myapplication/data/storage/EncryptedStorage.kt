package com.project.myapplication.data.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

/**
 * Almacenamiento cifrado respaldado por Android Keystore.
 *
 * Esquema de claves : AES-256 SIV  (determinístico, permite búsqueda por clave)
 * Esquema de valores: AES-256 GCM  (autenticado, con nonce aleatorio)
 *
 * La clave maestra vive en el Keystore del hardware (TEE/StrongBox en API 28+).
 * Ideal para tokens JWT, contraseñas y cualquier dato sensible.
 */
class EncryptedStorage(context: Context) {

    private val masterKeyAlias: String = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        "encrypted_shared_prefs",
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun save(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun get(key: String): String? = prefs.getString(key, null)
}
