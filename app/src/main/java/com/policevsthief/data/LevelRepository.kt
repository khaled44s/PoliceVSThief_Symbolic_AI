package com.policevsthief.data

import android.content.Context
import android.content.SharedPreferences

class LevelRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getLevel(): Int = prefs.getInt(KEY_LEVEL, 1)

    fun saveLevel(level: Int) {
        prefs.edit().putInt(KEY_LEVEL, level).apply()
    }

    fun getHighScore(): Int = prefs.getInt(KEY_HIGH_SCORE, 0)

    fun saveHighScore(score: Int) {
        if (score > getHighScore()) prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
    }

    fun resetLevel() {
        prefs.edit().putInt(KEY_LEVEL, 1).apply()
    }

    companion object {
        private const val PREFS_NAME = "police_vs_thief_prefs"
        private const val KEY_LEVEL = "current_level"
        private const val KEY_HIGH_SCORE = "high_score"
    }
}
