package com.ys.calculator.data

import android.content.Context
import androidx.core.content.edit
import com.ys.calculator.ui.theme.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val timestamp: Long,
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val accentId: String = "wallpaper",
)

/** Small SharedPreferences-backed store; avoids pulling in Room for two tiny lists. */
class CalculatorStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ---------------------------------------------------------------------------------------
    // Settings
    // ---------------------------------------------------------------------------------------

    fun loadSettings(): AppSettings = AppSettings(
        themeMode = ThemeMode.fromId(prefs.getString(KEY_THEME_MODE, null)),
        accentId = prefs.getString(KEY_ACCENT, "wallpaper") ?: "wallpaper",
    )

    fun saveThemeMode(mode: ThemeMode) = prefs.edit { putString(KEY_THEME_MODE, mode.id) }

    fun saveAccent(id: String) = prefs.edit { putString(KEY_ACCENT, id) }

    // ---------------------------------------------------------------------------------------
    // History
    // ---------------------------------------------------------------------------------------

    fun loadHistory(): List<HistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        HistoryEntry(
                            id = item.optLong("id", i.toLong()),
                            expression = item.optString("expression"),
                            result = item.optString("result"),
                            timestamp = item.optLong("timestamp"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(entries: List<HistoryEntry>) {
        val array = JSONArray()
        entries.take(MAX_HISTORY).forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("expression", entry.expression)
                    put("result", entry.result)
                    put("timestamp", entry.timestamp)
                }
            )
        }
        prefs.edit { putString(KEY_HISTORY, array.toString()) }
    }

    fun clearHistory() = prefs.edit { remove(KEY_HISTORY) }

    private companion object {
        const val PREFS = "calculator_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_ACCENT = "accent_id"
        const val KEY_HISTORY = "history"
        const val MAX_HISTORY = 100
    }
}
