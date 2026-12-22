package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AppLanguage

class OfflinePrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getLanguage(): AppLanguage {
        val saved = prefs.getString(KEY_LANGUAGE, null)
        return AppLanguage.fromCode(saved)
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun getFavoriteIds(): Set<String> =
        prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    fun setFavoriteIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids.toSet()).apply()
    }

    fun getDiscoveredIds(): Set<String> =
        prefs.getStringSet(KEY_DISCOVERED, emptySet())?.toSet() ?: emptySet()

    fun setDiscoveredIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_DISCOVERED, ids.toSet()).apply()
    }

    fun getStars(): Int = prefs.getInt(KEY_STARS, 0)

    fun setStars(stars: Int) {
        prefs.edit().putInt(KEY_STARS, stars).apply()
    }

    fun getBestStreak(): Int = prefs.getInt(KEY_BEST_STREAK, 0)

    fun setBestStreak(streak: Int) {
        prefs.edit().putInt(KEY_BEST_STREAK, streak).apply()
    }

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "wordpop_offline_prefs"
        private const val KEY_LANGUAGE = "language_code"
        private const val KEY_FAVORITES = "favorite_word_ids"
        private const val KEY_DISCOVERED = "discovered_word_ids"
        private const val KEY_STARS = "total_stars"
        private const val KEY_BEST_STREAK = "best_streak"
        private const val KEY_DARK_MODE = "dark_mode"
    }
}
