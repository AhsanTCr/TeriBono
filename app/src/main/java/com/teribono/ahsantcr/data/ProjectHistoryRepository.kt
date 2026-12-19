package com.teribono.ahsantcr.data

import android.content.Context
import com.teribono.ahsantcr.model.CustomScreenConfig
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.SavedProjectRecord
import com.teribono.ahsantcr.model.ScreenIcon
import com.teribono.ahsantcr.model.ScreenType
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class ProjectHistoryRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProjects(): List<SavedProjectRecord> {
        val raw = prefs.getString(KEY_PROJECTS, "[]") ?: "[]"
        return runCatching { parseRecords(raw) }.getOrDefault(emptyList())
    }

    fun saveProject(record: SavedProjectRecord): List<SavedProjectRecord> {
        val current = loadProjects()
            .filterNot { it.packageName == record.packageName && it.newRepoName == record.newRepoName }
        val updated = (listOf(record) + current).take(50)
        persistList(updated)
        return updated
    }

    fun deleteProject(id: String): List<SavedProjectRecord> {
        val updated = loadProjects().filterNot { it.id == id }
        persistList(updated)
        return updated
    }

    fun exportAllJson(): String = toJsonArray(loadProjects()).toString(2)

    fun importJson(raw: String): Result<Int> = runCatching {
        val trimmed = raw.trim()
        require(trimmed.isNotEmpty()) { "Paste config JSON first." }
        val normalized = if (trimmed.startsWith("{")) "[$trimmed]" else trimmed
        val incoming = parseRecords(normalized)
        require(incoming.isNotEmpty()) { "No valid project configs found." }

        val existing = loadProjects().toMutableList()
        var importedCount = 0
        for (item in incoming) {
            if (item.appName.isBlank() || item.packageName.isBlank()) continue
            val record = item.copy(id = item.id.ifBlank { UUID.randomUUID().toString() })
            existing.removeAll { it.packageName == record.packageName && it.newRepoName == record.newRepoName }
            existing.add(0, record)
            importedCount++
        }
        require(importedCount > 0) { "No valid project configs found." }
        persistList(existing.sortedByDescending { it.timestamp }.take(50))
        importedCount
    }

    private fun parseRecords(raw: String): List<SavedProjectRecord> {
        val array = JSONArray(raw)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val navStyle = runCatching {
                    NavigationStyle.valueOf(obj.optString("navStyle", NavigationStyle.BOTTOM_BAR.name))
                }.getOrDefault(NavigationStyle.BOTTOM_BAR)
                val iconType = runCatching {
                    IconType.valueOf(obj.optString("iconType", IconType.MONOGRAM.name))
                }.getOrDefault(IconType.MONOGRAM)
                val iconSymbol = runCatching {
                    IconSymbol.valueOf(obj.optString("iconSymbol", IconSymbol.BOLT.name))
                }.getOrDefault(IconSymbol.BOLT)
                val screens = parseScreensArray(obj.optJSONArray("screens"))

                add(
                    SavedProjectRecord(
                        id = obj.optString("id"),
                        appName = obj.optString("appName"),
                        packageName = obj.optString("packageName"),
                        newRepoName = obj.optString("newRepoName"),
                        primaryColorHex = obj.optString("primaryColorHex", "#4F46E5"),
                        accentColorHex = obj.optString("accentColorHex", "#0EA5E9"),
                        iconBgColorHex = obj.optString("iconBgColorHex", "#EEF2FF"),
                        iconType = iconType,
                        iconMonogram = obj.optString("iconMonogram", "PN").ifBlank { "PN" },
                        iconSymbol = iconSymbol,
                        iconForegroundHex = obj.optString("iconForegroundHex", "#4F46E5"),
                        navStyle = navStyle,
                        versionName = obj.optString("versionName", "1.0.0").ifBlank { "1.0.0" },
                        updateDialogTitle = obj.optString("updateDialogTitle", "Update Available")
                            .ifBlank { "Update Available" },
                        enableWebView = obj.optBoolean("enableWebView", false),
                        appUrl = obj.optString("appUrl"),
                        enableUpdater = obj.optBoolean("enableUpdater", true),
                        enableForceUpdate = obj.optBoolean("enableForceUpdate", false),
                        enableOfflineBanner = obj.optBoolean("enableOfflineBanner", true),
                        isPrivateRepo = obj.optBoolean("isPrivateRepo", false),
                        apkDownloadUrl = obj.optString("apkDownloadUrl"),
                        repoUrl = obj.optString("repoUrl"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        screens = screens
                    )
                )
            }
        }.sortedByDescending { it.timestamp }
    }

    private fun parseScreensArray(arr: JSONArray?): List<CustomScreenConfig> {
        if (arr == null || arr.length() == 0) return CustomScreenConfig.defaultScreens()
        val parsed = buildList {
            for (i in 0 until arr.length().coerceAtMost(CustomScreenConfig.MAX_SCREENS)) {
                val obj = arr.optJSONObject(i) ?: continue
                val icon = runCatching {
                    ScreenIcon.valueOf(obj.optString("icon", ScreenIcon.HOME.name))
                }.getOrDefault(ScreenIcon.HOME)
                val type = runCatching {
                    ScreenType.valueOf(obj.optString("type", ScreenType.DASHBOARD.name))
                }.getOrDefault(ScreenType.DASHBOARD)
                add(
                    CustomScreenConfig(
                        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        name = obj.optString("name", "Screen ${i + 1}").ifBlank { "Screen ${i + 1}" },
                        icon = icon,
                        type = type,
                        webUrl = obj.optString("webUrl")
                    )
                )
            }
        }
        return parsed.ifEmpty { CustomScreenConfig.defaultScreens() }
    }

    private fun persistList(records: List<SavedProjectRecord>) {
        prefs.edit().putString(KEY_PROJECTS, toJsonArray(records).toString()).apply()
    }

    private fun toJsonArray(records: List<SavedProjectRecord>): JSONArray {
        val array = JSONArray()
        records.forEach { rec ->
            array.put(JSONObject().apply {
                put("id", rec.id)
                put("appName", rec.appName)
                put("packageName", rec.packageName)
                put("newRepoName", rec.newRepoName)
                put("primaryColorHex", rec.primaryColorHex)
                put("accentColorHex", rec.accentColorHex)
                put("iconBgColorHex", rec.iconBgColorHex)
                put("iconType", rec.iconType.name)
                put("iconMonogram", rec.iconMonogram)
                put("iconSymbol", rec.iconSymbol.name)
                put("iconForegroundHex", rec.iconForegroundHex)
                put("navStyle", rec.navStyle.name)
                put("versionName", rec.versionName)
                put("updateDialogTitle", rec.updateDialogTitle)
                put("enableWebView", rec.enableWebView)
                put("appUrl", rec.appUrl)
                put("enableUpdater", rec.enableUpdater)
                put("enableForceUpdate", rec.enableForceUpdate)
                put("enableOfflineBanner", rec.enableOfflineBanner)
                put("isPrivateRepo", rec.isPrivateRepo)
                put("apkDownloadUrl", rec.apkDownloadUrl)
                put("repoUrl", rec.repoUrl)
                put("timestamp", rec.timestamp)
                put("screens", JSONArray().apply {
                    rec.screens.forEach { screen ->
                        put(JSONObject().apply {
                            put("id", screen.id)
                            put("name", screen.name)
                            put("icon", screen.icon.name)
                            put("type", screen.type.name)
                            put("webUrl", screen.webUrl)
                        })
                    }
                })
            })
        }
        return array
    }

    companion object {
        private const val PREFS_NAME = "teribono_project_history"
        private const val KEY_PROJECTS = "saved_projects_json"
    }
}
