package com.teribono.ahsantcr.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.teribono.ahsantcr.github.GitHubEngine
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.GitHubCredentials
import org.json.JSONObject

class SecurePrefsRepository(context: Context) {

    private val prefs: SharedPreferences = createEncryptedPrefs(context.applicationContext)

    private fun createEncryptedPrefs(appContext: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(appContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                appContext,
                PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            appContext.getSharedPreferences(FALLBACK_PREFS_FILE, Context.MODE_PRIVATE)
        }
    }

    fun loadCredentials(): GitHubCredentials {
        return GitHubCredentials(
            token = prefs.getString(KEY_TOKEN, "") ?: "",
            username = prefs.getString(KEY_USERNAME, GitHubCredentials.DEFAULT_GITHUB_OWNER)
                ?.ifBlank { GitHubCredentials.DEFAULT_GITHUB_OWNER }
                ?: GitHubCredentials.DEFAULT_GITHUB_OWNER,
            templateRepo = prefs.getString(KEY_TEMPLATE_REPO, GitHubCredentials.DEFAULT_TEMPLATE_REPO)
                ?.ifBlank { GitHubCredentials.DEFAULT_TEMPLATE_REPO }
                ?: GitHubCredentials.DEFAULT_TEMPLATE_REPO,
            keystoreBase64 = prefs.getString(KEY_KEYSTORE_BASE64, "") ?: "",
            storePassword = prefs.getString(KEY_STORE_PASSWORD, GitHubCredentials.DEFAULT_STORE_PASSWORD)
                ?.ifBlank { GitHubCredentials.DEFAULT_STORE_PASSWORD }
                ?: GitHubCredentials.DEFAULT_STORE_PASSWORD,
            keyPassword = prefs.getString(KEY_KEY_PASSWORD, GitHubCredentials.DEFAULT_STORE_PASSWORD)
                ?.ifBlank { GitHubCredentials.DEFAULT_STORE_PASSWORD }
                ?: GitHubCredentials.DEFAULT_STORE_PASSWORD,
            keyAlias = prefs.getString(KEY_KEY_ALIAS, GitHubCredentials.DEFAULT_KEY_ALIAS)
                ?.ifBlank { GitHubCredentials.DEFAULT_KEY_ALIAS }
                ?: GitHubCredentials.DEFAULT_KEY_ALIAS
        )
    }

    fun saveCredentials(credentials: GitHubCredentials) {
        prefs.edit()
            .putString(KEY_TOKEN, GitHubEngine.sanitizeToken(credentials.token))
            .putString(
                KEY_USERNAME,
                credentials.username.trim().ifBlank { GitHubCredentials.DEFAULT_GITHUB_OWNER }
            )
            .putString(
                KEY_TEMPLATE_REPO,
                credentials.templateRepo.trim().ifBlank { GitHubCredentials.DEFAULT_TEMPLATE_REPO }
            )
            .putString(KEY_KEYSTORE_BASE64, credentials.keystoreBase64.trim())
            .putString(KEY_STORE_PASSWORD, credentials.storePassword)
            .putString(KEY_KEY_PASSWORD, credentials.keyPassword)
            .putString(KEY_KEY_ALIAS, credentials.keyAlias.trim())
            .apply()
    }

    fun loadDraftConfig(): AppProjectConfig {
        val raw = prefs.getString(KEY_DRAFT_CONFIG_JSON, null) ?: return AppProjectConfig()
        return runCatching { AppProjectConfigJson.fromJson(JSONObject(raw)) }
            .getOrDefault(AppProjectConfig())
    }

    fun saveDraftConfig(config: AppProjectConfig) {
        prefs.edit()
            .putString(KEY_DRAFT_CONFIG_JSON, AppProjectConfigJson.toJson(config).toString())
            .apply()
    }

    companion object {
        private const val PREFS_FILE = "teribono_secure_prefs"
        private const val FALLBACK_PREFS_FILE = "teribono_prefs_fallback"

        private const val KEY_TOKEN = "github_token"
        private const val KEY_USERNAME = "github_username"
        private const val KEY_TEMPLATE_REPO = "template_repo"
        private const val KEY_KEYSTORE_BASE64 = "keystore_base64"
        private const val KEY_STORE_PASSWORD = "store_password"
        private const val KEY_KEY_PASSWORD = "key_password"
        private const val KEY_KEY_ALIAS = "key_alias"
        private const val KEY_DRAFT_CONFIG_JSON = "active_draft_config_json"
    }
}
