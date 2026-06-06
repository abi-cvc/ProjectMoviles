package com.project.myapplication.data.storage

import android.content.Context
import android.content.SharedPreferences

/**
 * Almacenamiento plano sin cifrado.
 * Persiste en XML en el directorio privado de la app.
 * Adecuado para configuraciones no sensibles (tema, idioma, etc.).
 */
class SharedPrefStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("shared_prefs_store", Context.MODE_PRIVATE)

    fun save(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun get(key: String): String? = prefs.getString(key, null)
}
