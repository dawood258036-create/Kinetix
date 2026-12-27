package com.example.ui.state

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    WORKOUTS("Workouts", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_workouts"),
    EXERCISES("Exercises", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_exercises"),
    NUTRITION("Nutrition", Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "nav_nutrition"),
    PROGRESS("Progress", Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_progress"),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

object DateUtils {
    private val keyFormatter get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayFormatter get() = SimpleDateFormat("EEE, MMM d", Locale.US)
    private val monthFormatter get() = SimpleDateFormat("MMMM yyyy", Locale.US)

    fun todayKey(): String = keyFormatter.format(Date())

    fun formatDisplayDate(dateKey: String): String {
        return try {
            val date = keyFormatter.parse(dateKey) ?: return dateKey
            displayFormatter.format(date)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun currentMonthTitle(): String = monthFormatter.format(Date())

    fun daysInCurrentMonth(): List<Pair<Int, String>> {
        val cal = Calendar.getInstance()
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val result = mutableListOf<Pair<Int, String>>()
        for (day in 1..maxDay) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            result.add(day to keyFormatter.format(cal.time))
        }
        return result
    }

    fun firstDayOfMonthOffset(): Int {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sunday
    }
}
