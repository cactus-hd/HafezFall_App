package com.amir.fallapp.storage

import android.content.Context
import com.amir.fallapp.model.Data
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class StoredFall(
    val data: Data,
    val savedAt: Long = System.currentTimeMillis()
) {
    val key: String
        get() = "${data.number}_${data.title.hashCode()}"
}

class FallStorage(context: Context) {
    private val preferences = context.getSharedPreferences("fall_hafez_storage", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val listType = object : TypeToken<List<StoredFall>>() {}.type

    fun history(): List<StoredFall> = readList(KEY_HISTORY)

    fun favorites(): List<StoredFall> = readList(KEY_FAVORITES)

    fun saveHistory(items: List<StoredFall>) {
        preferences.edit().putString(KEY_HISTORY, gson.toJson(items.take(MAX_HISTORY), listType)).apply()
    }

    fun saveFavorites(items: List<StoredFall>) {
        preferences.edit().putString(KEY_FAVORITES, gson.toJson(items, listType)).apply()
    }

    fun isDarkTheme(): Boolean = preferences.getBoolean(KEY_DARK_THEME, false)

    fun setDarkTheme(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }

    fun clearHistory() {
        preferences.edit().remove(KEY_HISTORY).apply()
    }

    private fun readList(key: String): List<StoredFall> {
        val json = preferences.getString(key, null) ?: return emptyList()
        return runCatching {
            gson.fromJson<List<StoredFall>>(json, listType).orEmpty()
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val KEY_HISTORY = "history"
        const val KEY_FAVORITES = "favorites"
        const val KEY_DARK_THEME = "dark_theme"
        const val MAX_HISTORY = 60
    }
}
