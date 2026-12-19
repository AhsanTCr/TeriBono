package com.teribono.ahsantcr.data

import android.content.Context
import com.teribono.ahsantcr.model.SavedProjectRecord
import org.json.JSONArray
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
                add(
                    SavedProjectRecord(
                        id = obj.optString("id"),
                        config = AppProjectConfigJson.fromJson(obj),
                        apkDownloadUrl = obj.optString("apkDownloadUrl"),
                        repoUrl = obj.optString("repoUrl"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }.sortedByDescending { it.timestamp }
    }

    private fun persistList(records: List<SavedProjectRecord>) {
        prefs.edit().putString(KEY_PROJECTS, toJsonArray(records).toString()).apply()
    }

    private fun toJsonArray(records: List<SavedProjectRecord>): JSONArray {
        val array = JSONArray()
        records.forEach { rec ->
            val obj = AppProjectConfigJson.toJson(rec.config)
            obj.put("id", rec.id)
            obj.put("apkDownloadUrl", rec.apkDownloadUrl)
            obj.put("repoUrl", rec.repoUrl)
            obj.put("timestamp", rec.timestamp)
            array.put(obj)
        }
        return array
    }

    companion object {
        private const val PREFS_NAME = "teribono_project_history"
        private const val KEY_PROJECTS = "saved_projects_json"
    }
}
