package com.teribono.ahsantcr.github

import android.util.Base64
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.BuildPhase
import com.teribono.ahsantcr.model.GitHubCredentials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class BuildOutcome(
    val repoHtmlUrl: String,
    val actionsUrl: String,
    val apkDownloadUrl: String
)

class GitHubEngine(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun runBuildPipeline(
        credentials: GitHubCredentials,
        config: AppProjectConfig,
        onPhaseUpdate: (BuildPhase, String) -> Unit
    ): BuildOutcome = withContext(Dispatchers.IO) {
        val githubToken = credentials.token.trim()
        val githubOwner = credentials.username.trim()
        val newRepoName = config.repoName.trim()
        val templateRepoInput = credentials.templateRepo.trim()

        require(githubToken.isNotBlank()) { "GitHub token is required." }
        require(githubOwner.isNotBlank()) { "GitHub username is required." }
        require(newRepoName.isNotBlank()) { "Repository name is required." }
        require(templateRepoInput.isNotBlank()) { "Template repo is required." }

        // Stage 1: Generate Repository from Master Template
        onPhaseUpdate(BuildPhase.CREATING_REPO, "Generating $githubOwner/$newRepoName")
        val repoHtmlUrl = generateRepositoryFromTemplate(
            githubToken = githubToken,
            githubOwner = githubOwner,
            templateRepo = templateRepoInput,
            newRepoName = newRepoName,
            isPrivateRepo = config.isPrivateRepo
        )
        // Wait ~3 seconds so GitHub finishes initializing template files
        delay(3000)

        // Stage 2: Inject Release Signing Secrets (If Keystore Provided)
        if (credentials.keystoreBase64.isNotBlank()) {
            onPhaseUpdate(BuildPhase.SETTING_SECRETS, "Encrypting signing secrets")
            injectReleaseSigningSecrets(
                githubToken = githubToken,
                githubOwner = githubOwner,
                newRepoName = newRepoName,
                credentials = credentials
            )
        } else {
            onPhaseUpdate(BuildPhase.SETTING_SECRETS, "Skipped (debug signing)")
        }

        // Stage 3: Replace Placeholders & Push Updated Files + Relocate Package Folder
        onPhaseUpdate(BuildPhase.PUSHING_CODE, "Updating template placeholders")
        replacePlaceholdersAndRelocate(
            githubToken = githubToken,
            githubOwner = githubOwner,
            newRepoName = newRepoName,
            config = config,
            onProgress = { detail -> onPhaseUpdate(BuildPhase.PUSHING_CODE, detail) }
        )

        // Stage 4: Track Live Build & Download APK
        onPhaseUpdate(BuildPhase.COMPILING_APK, "Queued")
        val actionsUrl = "$repoHtmlUrl/actions"
        val apkDownloadUrl = pollActionsAndResolveApk(
            githubToken = githubToken,
            githubOwner = githubOwner,
            newRepoName = newRepoName,
            actionsUrl = actionsUrl,
            onStatus = { status -> onPhaseUpdate(BuildPhase.COMPILING_APK, status) }
        )

        BuildOutcome(
            repoHtmlUrl = repoHtmlUrl,
            actionsUrl = actionsUrl,
            apkDownloadUrl = apkDownloadUrl
        )
    }

    private fun generateRepositoryFromTemplate(
        githubToken: String,
        githubOwner: String,
        templateRepo: String,
        newRepoName: String,
        isPrivateRepo: Boolean
    ): String {
        val templatePath = if (templateRepo.contains("/")) {
            templateRepo
        } else {
            "$githubOwner/$templateRepo"
        }
        val payload = JSONObject().apply {
            put("owner", githubOwner)
            put("name", newRepoName)
            put("private", isPrivateRepo)
            put("include_all_branches", false)
        }
        val request = authorizedRequest(githubToken, "$API_BASE/repos/$templatePath/generate")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (response.isSuccessful) {
                val json = JSONObject(body)
                return json.optString("html_url").ifBlank { "https://github.com/$githubOwner/$newRepoName" }
            }
            throw IllegalStateException(
                friendlyHttpError(
                    code = response.code,
                    context = "Create repo from template '$templatePath'",
                    body = body
                )
            )
        }
    }

    private fun injectReleaseSigningSecrets(
        githubToken: String,
        githubOwner: String,
        newRepoName: String,
        credentials: GitHubCredentials
    ) {
        val pkReq = authorizedRequest(
            githubToken,
            "$API_BASE/repos/$githubOwner/$newRepoName/actions/secrets/public-key"
        ).get().build()

        val (keyId, publicKey) = client.newCall(pkReq).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException(
                    friendlyHttpError(response.code, "Fetch Actions public key", body)
                )
            }
            val json = JSONObject(body)
            json.getString("key_id") to json.getString("key")
        }

        val secrets = linkedMapOf(
            "KEYSTORE_BASE64" to credentials.keystoreBase64.trim(),
            "RELEASE_STORE_PASSWORD" to credentials.storePassword,
            "RELEASE_KEY_PASSWORD" to credentials.keyPassword,
            "KEY_ALIAS" to credentials.keyAlias.trim()
        ).filterValues { it.isNotEmpty() }

        for ((secretName, secretValue) in secrets) {
            val encryptedValue = SealedBoxCrypto.sealToBase64(secretValue, publicKey)
            val payload = JSONObject().apply {
                put("encrypted_value", encryptedValue)
                put("key_id", keyId)
            }
            val putReq = authorizedRequest(
                githubToken,
                "$API_BASE/repos/$githubOwner/$newRepoName/actions/secrets/$secretName"
            ).put(payload.toString().toRequestBody(jsonMediaType)).build()

            client.newCall(putReq).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException(
                        friendlyHttpError(response.code, "Upload secret $secretName", body)
                    )
                }
            }
        }
    }

    private suspend fun replacePlaceholdersAndRelocate(
        githubToken: String,
        githubOwner: String,
        newRepoName: String,
        config: AppProjectConfig,
        onProgress: (String) -> Unit
    ) {
        val defaultBranch = fetchDefaultBranch(githubToken, githubOwner, newRepoName)
        val blobPaths = fetchRepoBlobPaths(githubToken, githubOwner, newRepoName, defaultBranch)

        val candidatePaths = blobPaths.filter { path -> isEditableTemplateFile(path) }
        val newPkgPath = config.packageName.trim().replace('.', '/')

        for ((index, path) in candidatePaths.withIndex()) {
            val (sha, originalContent) = fetchFileContentAndSha(githubToken, githubOwner, newRepoName, path)
                ?: continue

            val updatedContent = applyPlaceholders(originalContent, config, githubOwner)
            val isTemplateKotlinRelocation =
                path.startsWith(TEMPLATE_PACKAGE_DIR) && path.endsWith(".kt")

            if (isTemplateKotlinRelocation) {
                val relativeTail = path.removePrefix(TEMPLATE_PACKAGE_DIR)
                val targetPath = "app/src/main/java/$newPkgPath/$relativeTail"
                onProgress("Relocating ${relativeTail.substringAfterLast('/')} (${index + 1}/${candidatePaths.size})")

                if (targetPath != path) {
                    putFileContent(
                        githubToken = githubToken,
                        owner = githubOwner,
                        repo = newRepoName,
                        path = targetPath,
                        content = updatedContent,
                        existingSha = fetchFileShaIfExists(githubToken, githubOwner, newRepoName, targetPath),
                        commitMessage = "Relocate $relativeTail to ${config.packageName}"
                    )
                    deleteFile(
                        githubToken = githubToken,
                        owner = githubOwner,
                        repo = newRepoName,
                        path = path,
                        sha = sha,
                        commitMessage = "Remove old template file $path"
                    )
                } else if (updatedContent != originalContent) {
                    putFileContent(
                        githubToken = githubToken,
                        owner = githubOwner,
                        repo = newRepoName,
                        path = path,
                        content = updatedContent,
                        existingSha = sha,
                        commitMessage = "Configure $path"
                    )
                }
            } else if (updatedContent != originalContent) {
                onProgress("Updating ${path.substringAfterLast('/')} (${index + 1}/${candidatePaths.size})")
                putFileContent(
                    githubToken = githubToken,
                    owner = githubOwner,
                    repo = newRepoName,
                    path = path,
                    content = updatedContent,
                    existingSha = sha,
                    commitMessage = "Configure $path"
                )
            }
        }
    }

    private fun fetchDefaultBranch(
        githubToken: String,
        owner: String,
        repo: String
    ): String {
        val req = authorizedRequest(githubToken, "$API_BASE/repos/$owner/$repo").get().build()
        client.newCall(req).execute().use { response ->
            if (response.isSuccessful) {
                val json = JSONObject(response.body?.string().orEmpty())
                return json.optString("default_branch", "main").ifBlank { "main" }
            }
        }
        return "main"
    }

    private suspend fun fetchRepoBlobPaths(
        githubToken: String,
        owner: String,
        repo: String,
        branch: String
    ): List<String> {
        repeat(4) { attempt ->
            val req = authorizedRequest(
                githubToken,
                "$API_BASE/repos/$owner/$repo/git/trees/${encodePathSegment(branch)}?recursive=1"
            ).get().build()

            client.newCall(req).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val tree = JSONObject(body).optJSONArray("tree") ?: JSONArray()
                    val paths = mutableListOf<String>()
                    for (i in 0 until tree.length()) {
                        val entry = tree.getJSONObject(i)
                        if (entry.optString("type") == "blob") {
                            paths.add(entry.getString("path"))
                        }
                    }
                    return paths
                }
                if (attempt == 3) {
                    throw IllegalStateException(
                        friendlyHttpError(response.code, "Read template repository files", body)
                    )
                }
            }
            delay(1500)
        }
        return emptyList()
    }

    private fun fetchFileContentAndSha(
        githubToken: String,
        owner: String,
        repo: String,
        path: String
    ): Pair<String, String>? {
        val url = "$API_BASE/repos/$owner/$repo/contents/${encodeRepoPath(path)}"
        val req = authorizedRequest(githubToken, url).get().build()
        client.newCall(req).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                if (response.code == 404) return null
                throw IllegalStateException(friendlyHttpError(response.code, "Fetch $path", body))
            }
            val json = JSONObject(body)
            val sha = json.getString("sha")
            val encoded = json.optString("content").replace("\n", "").replace("\r", "")
            val decoded = String(Base64.decode(encoded, Base64.DEFAULT), Charsets.UTF_8)
            return sha to decoded
        }
    }

    private fun fetchFileShaIfExists(
        githubToken: String,
        owner: String,
        repo: String,
        path: String
    ): String? {
        val url = "$API_BASE/repos/$owner/$repo/contents/${encodeRepoPath(path)}"
        val req = authorizedRequest(githubToken, url).get().build()
        return client.newCall(req).execute().use { response ->
            if (!response.isSuccessful) return@use null
            JSONObject(response.body?.string().orEmpty()).optString("sha").ifBlank { null }
        }
    }

    private fun putFileContent(
        githubToken: String,
        owner: String,
        repo: String,
        path: String,
        content: String,
        existingSha: String?,
        commitMessage: String
    ) {
        val encodedContent = Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val payload = JSONObject().apply {
            put("message", commitMessage)
            put("content", encodedContent)
            if (!existingSha.isNullOrBlank()) {
                put("sha", existingSha)
            }
        }
        val url = "$API_BASE/repos/$owner/$repo/contents/${encodeRepoPath(path)}"
        val req = authorizedRequest(githubToken, url)
            .put(payload.toString().toRequestBody(jsonMediaType))
            .build()

        client.newCall(req).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException(friendlyHttpError(response.code, "Update $path", body))
            }
        }
    }

    private fun deleteFile(
        githubToken: String,
        owner: String,
        repo: String,
        path: String,
        sha: String,
        commitMessage: String
    ) {
        val payload = JSONObject().apply {
            put("message", commitMessage)
            put("sha", sha)
        }
        val url = "$API_BASE/repos/$owner/$repo/contents/${encodeRepoPath(path)}"
        val req = authorizedRequest(githubToken, url)
            .delete(payload.toString().toRequestBody(jsonMediaType))
            .build()

        client.newCall(req).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException(friendlyHttpError(response.code, "Delete $path", body))
            }
        }
    }

    private suspend fun pollActionsAndResolveApk(
        githubToken: String,
        githubOwner: String,
        newRepoName: String,
        actionsUrl: String,
        onStatus: (String) -> Unit
    ): String {
        var latestRunUrl = actionsUrl
        // Poll every 8 seconds up to ~8 minutes (60 attempts)
        for (attempt in 0 until 60) {
            delay(8000)
            val req = authorizedRequest(
                githubToken,
                "$API_BASE/repos/$githubOwner/$newRepoName/actions/runs?per_page=5"
            ).get().build()

            client.newCall(req).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException(
                        friendlyHttpError(response.code, "Check build status", body)
                    )
                }
                val runs = JSONObject(body).optJSONArray("workflow_runs")
                if (runs != null && runs.length() > 0) {
                    val run = runs.getJSONObject(0)
                    val status = run.optString("status")
                    val conclusion = run.optString("conclusion")
                    latestRunUrl = run.optString("html_url", actionsUrl).ifBlank { actionsUrl }

                    when (status) {
                        "queued", "waiting", "pending" -> onStatus("Queued")
                        "in_progress" -> onStatus("In Progress")
                        "completed" -> {
                            if (conclusion == "success") {
                                onStatus("Completed")
                                return resolveLatestReleaseApkUrl(
                                    githubToken = githubToken,
                                    owner = githubOwner,
                                    repo = newRepoName
                                ) ?: latestRunUrl
                            } else {
                                throw IllegalStateException(
                                    "Build failed ($conclusion). Check Actions logs."
                                )
                            }
                        }
                        else -> onStatus(status.replace('_', ' ').replaceFirstChar { it.uppercase() })
                    }
                } else {
                    onStatus("Queued")
                }
            }
        }
        return latestRunUrl
    }

    private fun resolveLatestReleaseApkUrl(
        githubToken: String,
        owner: String,
        repo: String
    ): String? {
        val req = authorizedRequest(githubToken, "$API_BASE/repos/$owner/$repo/releases/latest")
            .get()
            .build()
        return client.newCall(req).execute().use { response ->
            if (!response.isSuccessful) return@use null
            val json = JSONObject(response.body?.string().orEmpty())
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                        return@use asset.optString("browser_download_url").ifBlank { null }
                    }
                }
            }
            json.optString("html_url").ifBlank { null }
        }
    }

    internal fun applyPlaceholders(
        source: String,
        config: AppProjectConfig,
        githubOwner: String
    ): String {
        val pkg = config.packageName.trim()
        val appName = config.appName.trim()
        val primaryHex = cleanHex6(config.primaryColorHex, "4F46E5")
        val accentHex = cleanHex6(config.accentColorHex, "0EA5E9")
        val iconBgHex = cleanHex6(config.iconBgColorHex, "EEF2FF")
        val navName = config.navigationStyle.name

        return source
            .replace("{{APP_NAME}}", appName)
            .replace("{{PACKAGE_NAME}}", pkg)
            .replace("{{PRIMARY_COLOR_HEX}}", "0xFF$primaryHex")
            .replace("{{ACCENT_COLOR_HEX}}", "0xFF$accentHex")
            .replace("{{ICON_BG_HEX}}", "#$iconBgHex")
            .replace("{{ENABLE_UPDATER}}", config.enableAutoUpdater.toString())
            .replace("{{FORCE_UPDATE}}", config.enableForceUpdate.toString())
            .replace("{{ENABLE_OFFLINE_BANNER}}", config.enableOfflineBanner.toString())
            .replace("{{NAV_STYLE}}", navName)
            .replace("{{REPO_NAME}}", config.repoName.trim())
            .replace("{{GITHUB_REPO}}", "$githubOwner/${config.repoName.trim()}")
            .replace("com.template.app", pkg)
    }

    private fun isEditableTemplateFile(path: String): Boolean {
        val lower = path.lowercase()
        return lower.endsWith(".kt") ||
            lower.endsWith(".kts") ||
            lower.endsWith(".xml") ||
            lower.endsWith(".properties") ||
            lower.endsWith(".yml") ||
            lower.endsWith(".yaml") ||
            lower.endsWith(".pro") ||
            lower.endsWith(".json") ||
            lower.endsWith(".md") ||
            lower.endsWith(".txt") ||
            lower.endsWith(".gitignore")
    }

    private fun cleanHex6(input: String, fallback: String): String {
        val cleaned = input.trim().uppercase()
            .removePrefix("#")
            .removePrefix("0XFF")
            .removePrefix("0X")
        return if (cleaned.matches(Regex("^[0-9A-F]{6}$"))) cleaned else fallback
    }

    private fun encodeRepoPath(path: String): String =
        path.split("/").joinToString("/") { encodePathSegment(it) }

    private fun encodePathSegment(segment: String): String =
        URLEncoder.encode(segment, "UTF-8").replace("+", "%20")

    private fun authorizedRequest(token: String, url: String): Request.Builder {
        return Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
    }

    private fun friendlyHttpError(code: Int, context: String, body: String): String {
        val apiMessage = runCatching { JSONObject(body).optString("message") }.getOrNull().orEmpty()
        return when (code) {
            401 -> "Invalid GitHub token. Please check your credentials."
            403 -> "Permission denied ($context). Ensure token has repo & workflow scopes."
            404 -> "Not found ($context). Verify owner and template repository."
            422 -> if (apiMessage.isNotBlank()) apiMessage else "Repository already exists or template not enabled."
            else -> if (apiMessage.isNotBlank()) "$context failed: $apiMessage" else "$context failed (HTTP $code)."
        }
    }

    companion object {
        private const val API_BASE = "https://api.github.com"
        private const val TEMPLATE_PACKAGE_DIR = "app/src/main/java/com/template/app/"
    }
}
