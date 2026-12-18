package com.teribono.ahsantcr.data

import android.content.Context
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.SavedProjectRecord
import org.json.JSONArray
import org.json.JSONObject

class ProjectHistoryRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProjects(): List<SavedProjectRecord> {
        val raw = prefs.getString(KEY_PROJECTS, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val navName = obj.optString("navStyle", NavigationStyle.BOTTOM_BAR.name)
                    val navStyle = runCatching { NavigationStyle.valueOf(navName) }
                        .getOrDefault(NavigationStyle.BOTTOM_BAR)
                    add(
                        SavedProjectRecord(
                            id = obj.optString("id"),
                            appName = obj.optString("appName"),
                            packageName = obj.optString("packageName"),
                            newRepoName = obj.optString("newRepoName"),
                            primaryColorHex = obj.optString("primaryColorHex", "#4F46E5"),
                            accentColorHex = obj.optString("accentColorHex", "#0EA5E9"),
                            iconBgColorHex = obj.optString("iconBgColorHex", "#EEF2FF"),
                            navStyle = navStyle,
                            enableUpdater = obj.optBoolean("enableUpdater", true),
                            enableForceUpdate = obj.optBoolean("enableForceUpdate", false),
                            enableOfflineBanner = obj.optBoolean("enableOfflineBanner", true),
                            isPrivateRepo = obj.optBoolean("isPrivateRepo", false),
                            apkDownloadUrl = obj.optString("apkDownloadUrl"),
                            repoUrl = obj.optString("repoUrl"),
                            timestamp = obj.optLong("timestamp", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.timestamp }
        }.getOrDefault(emptyList())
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

    private fun persistList(records: List<SavedProjectRecord>) {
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
                put("navStyle", rec.navStyle.name)
                put("enableUpdater", rec.enableUpdater)
                put("enableForceUpdate", rec.enableForceUpdate)
                put("enableOfflineBanner", rec.enableOfflineBanner)
                put("isPrivateRepo", rec.isPrivateRepo)
                put("apkDownloadUrl", rec.apkDownloadUrl)
                put("repoUrl", rec.repoUrl)
                put("timestamp", rec.timestamp)
            })
        }
        prefs.edit().putString(KEY_PROJECTS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "teribono_project_history"
        private const val KEY_PROJECTS = "saved_projects_json"
    }
}
