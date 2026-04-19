package com.kumarnishith.aistudyassistantapp

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class StudyStreakState(
    val streak: Int,
    val todayStudied: Boolean
)

class UserPreferencesManager(context: Context) {

    private val sharedPreferences =
        context.getSharedPreferences("user_profile_prefs", Context.MODE_PRIVATE)

    fun getStudentName(): String {
        return sharedPreferences.getString("student_name", "") ?: ""
    }

    fun getDailyGoal(): String {
        return sharedPreferences.getString("daily_goal", "") ?: ""
    }

    fun saveProfile(studentName: String, dailyGoal: String) {
        sharedPreferences.edit()
            .putString("student_name", studentName)
            .putString("daily_goal", dailyGoal)
            .apply()
    }

    fun isDarkMode(): Boolean {
        // Default to false for the bright UI by default
        return sharedPreferences.getBoolean("is_dark_mode", false)
    }

    fun setDarkMode(isDark: Boolean) {
        sharedPreferences.edit()
            .putBoolean("is_dark_mode", isDark)
            .apply()
    }

    fun getStudyStreakState(): StudyStreakState {
        val currentDate = getCurrentDateString()
        val lastStudyDate = sharedPreferences.getString("last_study_date", "") ?: ""
        val streak = sharedPreferences.getInt("study_streak_count", 0)

        return StudyStreakState(
            streak = streak,
            todayStudied = lastStudyDate == currentDate
        )
    }

    fun markTodayStudied(): StudyStreakState {
        val currentDate = getCurrentDateString()
        val lastStudyDate = sharedPreferences.getString("last_study_date", "") ?: ""
        val currentStreak = sharedPreferences.getInt("study_streak_count", 0)

        if (lastStudyDate == currentDate) {
            return StudyStreakState(
                streak = currentStreak,
                todayStudied = true
            )
        }

        val yesterdayDate = getDateStringForOffset(-1)
        val newStreak = if (lastStudyDate == yesterdayDate) {
            currentStreak + 1
        } else {
            1
        }

        sharedPreferences.edit()
            .putInt("study_streak_count", newStreak)
            .putString("last_study_date", currentDate)
            .apply()

        return StudyStreakState(
            streak = newStreak,
            todayStudied = true
        )
    }

    private fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun getDateStringForOffset(daysOffset: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, daysOffset)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
    }
}
