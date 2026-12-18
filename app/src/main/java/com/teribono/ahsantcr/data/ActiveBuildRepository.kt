package com.teribono.ahsantcr.data

import android.content.Context
import com.teribono.ahsantcr.model.ActiveBuildSnapshot

/**
 * Persists an in-flight GitHub Actions build so polling can resume after an app restart.
 */
class ActiveBuildRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): ActiveBuildSnapshot? {
        val owner = prefs.getString(KEY_OWNER, null)?.takeIf { it.isNotBlank() } ?: return null
        val repoName = prefs.getString(KEY_REPO_NAME, null)?.takeIf { it.isNotBlank() } ?: return null
        val repoHtmlUrl = prefs.getString(KEY_REPO_URL, null)?.takeIf { it.isNotBlank() } ?: return null
        val actionsUrl = prefs.getString(KEY_ACTIONS_URL, null)?.takeIf { it.isNotBlank() } ?: return null
        val commitSha = prefs.getString(KEY_COMMIT_SHA, "").orEmpty()
        val runId = prefs.getLong(KEY_RUN_ID, -1L).takeIf { it > 0L }
        val startedAt = prefs.getLong(KEY_STARTED_AT, 0L)
        return ActiveBuildSnapshot(
            owner = owner,
            repoName = repoName,
            repoHtmlUrl = repoHtmlUrl,
            actionsUrl = actionsUrl,
            targetCommitSha = commitSha,
            runId = runId,
            startedAt = startedAt
        )
    }

    fun save(snapshot: ActiveBuildSnapshot) {
        prefs.edit()
            .putString(KEY_OWNER, snapshot.owner)
            .putString(KEY_REPO_NAME, snapshot.repoName)
            .putString(KEY_REPO_URL, snapshot.repoHtmlUrl)
            .putString(KEY_ACTIONS_URL, snapshot.actionsUrl)
            .putString(KEY_COMMIT_SHA, snapshot.targetCommitSha)
            .putLong(KEY_RUN_ID, snapshot.runId ?: -1L)
            .putLong(KEY_STARTED_AT, snapshot.startedAt)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "teribono_active_build"
        private const val KEY_OWNER = "owner"
        private const val KEY_REPO_NAME = "repo_name"
        private const val KEY_REPO_URL = "repo_url"
        private const val KEY_ACTIONS_URL = "actions_url"
        private const val KEY_COMMIT_SHA = "commit_sha"
        private const val KEY_RUN_ID = "run_id"
        private const val KEY_STARTED_AT = "started_at"
    }
}
