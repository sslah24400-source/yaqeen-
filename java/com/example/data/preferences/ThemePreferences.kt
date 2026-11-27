package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class AppThemeMode(val id: String, val labelAr: String) {
    SYSTEM("system", "تلقائي"),
    LIGHT("light", "نهاري"),
    DARK("dark", "ليلي");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

private val Context.voltBikeDataStore by preferencesDataStore(name = "voltbike_preferences")

object ThemePreferences {
    private val KEY_THEME_MODE = stringPreferencesKey("app_theme_mode")
    private val KEY_LAST_NOTIFIED_ANNOUNCEMENT = stringPreferencesKey("last_notified_announcement_id")
    private val KEY_LAST_VIEWED_ANNOUNCEMENT = stringPreferencesKey("last_viewed_announcement_id")
    private val KEY_CATEGORIES_SEEDED = booleanPreferencesKey("categories_seeded_once")

    fun observeThemeMode(context: Context): Flow<AppThemeMode> =
        context.applicationContext.voltBikeDataStore.data.map { prefs ->
            AppThemeMode.fromId(prefs[KEY_THEME_MODE])
        }

    suspend fun setThemeMode(context: Context, mode: AppThemeMode) {
        context.applicationContext.voltBikeDataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.id
        }
    }

    fun observeLastNotifiedAnnouncementId(context: Context): Flow<String> =
        context.applicationContext.voltBikeDataStore.data.map { prefs ->
            prefs[KEY_LAST_NOTIFIED_ANNOUNCEMENT] ?: ""
        }

    suspend fun setLastNotifiedAnnouncementId(context: Context, id: String) {
        context.applicationContext.voltBikeDataStore.edit { prefs ->
            prefs[KEY_LAST_NOTIFIED_ANNOUNCEMENT] = id
        }
    }

    fun observeLastViewedAnnouncementId(context: Context): Flow<String> =
        context.applicationContext.voltBikeDataStore.data.map { prefs ->
            prefs[KEY_LAST_VIEWED_ANNOUNCEMENT] ?: ""
        }

    suspend fun setLastViewedAnnouncementId(context: Context, id: String) {
        context.applicationContext.voltBikeDataStore.edit { prefs ->
            prefs[KEY_LAST_VIEWED_ANNOUNCEMENT] = id
        }
    }

    suspend fun isCategoriesSeeded(context: Context): Boolean =
        context.applicationContext.voltBikeDataStore.data.map { prefs ->
            prefs[KEY_CATEGORIES_SEEDED] == true
        }.first()

    suspend fun setCategoriesSeeded(context: Context, seeded: Boolean) {
        context.applicationContext.voltBikeDataStore.edit { prefs ->
            prefs[KEY_CATEGORIES_SEEDED] = seeded
        }
    }
}
