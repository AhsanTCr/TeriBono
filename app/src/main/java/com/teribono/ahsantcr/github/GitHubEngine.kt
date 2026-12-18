package com.teribono.ahsantcr.github

import android.util.Base64
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.BuildErrorInfo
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

class GitHubApiException(
    val stage: BuildPhase,
    val shortMessage: String,
    val httpStatusCode: Int? = null,
    val rawResponse: String = ""
) : IllegalStateException(shortMessage) {
    fun toBuildErrorInfo(): BuildErrorInfo = BuildErrorInfo(
        stageTitle = stage.title,
        shortMessage = shortMessage,
        httpStatusCode = httpStatusCode,
        rawResponse = rawResponse
    )
}

class GitHubEngine(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun verifyConnection(
        token: String,
        githubOwner: String,
        templateRepo: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanToken = sanitizeToken(token)
        val cleanOwner = githubOwner.trim()
        val cleanTemplate = templateRepo.trim()

        if (cleanToken.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter GitHub token first."))
        }
        if (cleanTemplate.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter template repo first."))
        }
        val slug = resolveTemplateSlug(cleanOwner, cleanTemplate)
        if (!slug.contains("/") || slug.startsWith("/")) {
            return@withContext Result.failure(IllegalArgumentException("Enter GitHub username or owner/repo."))
        }

        runCatching {
            val req = authorizedRequest(cleanToken, "$API_BASE/repos/$slug").get().build()
            client.newCall(req).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val json = JSONObject(body)
                    val fullName = json.optString("full_name", slug)
                    val isTemplate = json.optBoolean("is_template", false)
                    if (isTemplate) {
                        "Connected • $fullName"
                    } else {
                        "Connected • $fullName (not marked as template)"
                    }
                } else {
                    val apiMsg = extractGitHubMessage(body)
                    val msg = when (response.code) {
                        401 -> "HTTP 401: Bad credentials. Paste a valid ghp_ or github_pat_ token."
                        else -> if (apiMsg.isNotBlank()) "HTTP ${response.code}: $apiMsg" else "HTTP ${response.code}"
                    }
                    throw IllegalStateException(msg)
                }
            }
        }
    }

    suspend fun deleteRepository(
        token: String,
        owner: String,
        repoName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanToken = sanitizeToken(token)
        val cleanOwner = owner.trim()
        val cleanRepo = repoName.trim()

        if (cleanToken.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter GitHub token first."))
        }
        if (cleanOwner.isBlank() || cleanRepo.isBlank() ||
            !REPO_SEGMENT_REGEX.matches(cleanOwner) || !REPO_SEGMENT_REGEX.matches(cleanRepo)
        ) {
            return@withContext Result.failure(IllegalArgumentException("Invalid owner or repository name."))
        }

        runCatching {
            val url = "$API_BASE/repos/${encodePathSegment(cleanOwner)}/${encodePathSegment(cleanRepo)}"
            val req = authorizedRequest(cleanToken, url).delete().build()
            client.newCall(req).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    "Deleted $cleanOwner/$cleanRepo"
                } else {
                    val apiMsg = extractGitHubMessage(body)
                    val msg = when (response.code) {
                        401 -> "Invalid GitHub token (HTTP 401)."
                        403 -> "Missing 'delete_repo' token scope (HTTP 403)."
                        404 -> "Repo $cleanOwner/$cleanRepo not found (HTTP 404)."
                        else -> if (apiMsg.isNotBlank()) "HTTP ${response.code}: $apiMsg" else "Delete failed (HTTP ${response.code})."
                    }
                    throw IllegalStateException(msg)
                }
            }
        }
    }

    suspend fun runBuildPipeline(
        credentials: GitHubCredentials,
        config: AppProjectConfig,
        onPhaseUpdate: (BuildPhase, String) -> Unit
    ): BuildOutcome = withContext(Dispatchers.IO) {
        val githubToken = sanitizeToken(credentials.token)
        val githubOwner = credentials.username.trim()
        val newRepoName = config.repoName.trim()
        val templateRepoInput = credentials.templateRepo.trim()

        if (githubToken.isBlank()) {
            throw GitHubApiException(BuildPhase.CREATING_REPO, "GitHub token is required.")
        }
        if (githubOwner.isBlank()) {
            throw GitHubApiException(BuildPhase.CREATING_REPO, "GitHub username is required.")
        }
        if (newRepoName.isBlank()) {
            throw GitHubApiException(BuildPhase.CREATING_REPO, "Repository name is required.")
        }
        if (templateRepoInput.isBlank()) {
            throw GitHubApiException(BuildPhase.CREATING_REPO, "Template repo is required.")
        }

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

        // Stage 2: Inject Release Signing Secrets (If Keystore + Password Provided)
        if (credentials.keystoreBase64.isNotBlank() && credentials.storePassword.isNotBlank()) {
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

        // Stage 3: Replace Placeholders & Relocate Package Folder in Single Git Tree Commit
        onPhaseUpdate(BuildPhase.PUSHING_CODE, "Scanning template files")
        val commitSha = pushSingleTreeCommit(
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
            targetCommitSha = commitSha,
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
        val templatePath = resolveTemplateSlug(githubOwner, templateRepo)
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
                val htmlUrl = if (body.isNotBlank()) {
                    runCatching { JSONObject(body).optString("html_url") }.getOrNull().orEmpty()
                } else {
                    ""
                }
                return htmlUrl.ifBlank { "https://github.com/$githubOwner/$newRepoName" }
            }
            throw GitHubApiException(
                stage = BuildPhase.CREATING_REPO,
                shortMessage = friendlyHttpMessage(response.code, "Template generation failed", body),
                httpStatusCode = response.code,
                rawResponse = body.ifBlank { response.message }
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
                throw GitHubApiException(
                    stage = BuildPhase.SETTING_SECRETS,
                    shortMessage = friendlyHttpMessage(response.code, "Failed to fetch Actions key", body),
                    httpStatusCode = response.code,
                    rawResponse = body.ifBlank { response.message }
                )
            }
            val json = JSONObject(body)
            json.getString("key_id") to json.getString("key")
        }

        val alias = credentials.keyAlias.trim().ifBlank { "releasekey" }
        val signingPassword = credentials.storePassword
        val secrets = linkedMapOf(
            "KEYSTORE_BASE64" to credentials.keystoreBase64.trim(),
            "RELEASE_STORE_PASSWORD" to signingPassword,
            "RELEASE_KEY_PASSWORD" to signingPassword,
            "KEY_ALIAS" to alias
        )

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
                // GitHub returns 201 Created or 204 No Content (empty body) on secret upsert
                if (!response.isSuccessful) {
                    throw GitHubApiException(
                        stage = BuildPhase.SETTING_SECRETS,
                        shortMessage = friendlyHttpMessage(response.code, "Failed secret $secretName", body),
                        httpStatusCode = response.code,
                        rawResponse = body.ifBlank { response.message }
                    )
                }
            }
        }
    }

    private suspend fun pushSingleTreeCommit(
        githubToken: String,
        githubOwner: String,
        newRepoName: String,
        config: AppProjectConfig,
        onProgress: (String) -> Unit
    ): String {
        val defaultBranch = fetchDefaultBranch(githubToken, githubOwner, newRepoName)
        val parentCommitSha = fetchBranchHeadSha(githubToken, githubOwner, newRepoName, defaultBranch)
        val baseTreeSha = fetchCommitTreeSha(githubToken, githubOwner, newRepoName, parentCommitSha)
        val blobs = fetchTreeBlobs(githubToken, githubOwner, newRepoName, baseTreeSha)

        val editableBlobs = blobs.filter { (path, _) -> isEditableTemplateFile(path) }
        val newPkgPath = config.packageName.trim().replace('.', '/')
        val treeEntries = JSONArray()

        for ((index, blob) in editableBlobs.withIndex()) {
            val (path, blobSha) = blob
            onProgress("Processing ${index + 1}/${editableBlobs.size}")

            val originalContent = fetchBlobUtf8(githubToken, githubOwner, newRepoName, blobSha)
                ?: continue
            val updatedContent = applyPlaceholders(originalContent, config, githubOwner)

            val matchedPrefix = SOURCE_PREFIXES.firstOrNull { path.startsWith(it) }
            if (matchedPrefix != null) {
                val relativeTail = path.removePrefix(matchedPrefix)
                val targetPath = "app/src/main/java/$newPkgPath/$relativeTail"

                treeEntries.put(JSONObject().apply {
                    put("path", targetPath)
                    put("mode", "100644")
                    put("type", "blob")
                    put("content", updatedContent)
                })

                if (targetPath != path) {
                    // Delete old literal template path inside the exact same Git Tree commit
                    treeEntries.put(JSONObject().apply {
                        put("path", path)
                        put("mode", "100644")
                        put("type", "blob")
                        put("sha", JSONObject.NULL)
                    })
                }
            } else if (updatedContent != originalContent) {
                treeEntries.put(JSONObject().apply {
                    put("path", path)
                    put("mode", "100644")
                    put("type", "blob")
                    put("content", updatedContent)
                })
            }
        }

        if (treeEntries.length() == 0) {
            return parentCommitSha
        }

        onProgress("Creating single commit")
        val treePayload = JSONObject().apply {
            put("base_tree", baseTreeSha)
            put("tree", treeEntries)
        }
        val treeReq = authorizedRequest(githubToken, "$API_BASE/repos/$githubOwner/$newRepoName/git/trees")
            .post(treePayload.toString().toRequestBody(jsonMediaType))
            .build()
        val newTreeSha = client.newCall(treeReq).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw GitHubApiException(
                    stage = BuildPhase.PUSHING_CODE,
                    shortMessage = friendlyHttpMessage(response.code, "Git tree creation failed", body),
                    httpStatusCode = response.code,
                    rawResponse = body.ifBlank { response.message }
                )
            }
            JSONObject(body).getString("sha")
        }

        val commitPayload = JSONObject().apply {
            put("message", "Configure ${config.appName.trim()} via TeriBono")
            put("tree", newTreeSha)
            put("parents", JSONArray().put(parentCommitSha))
        }
        val commitReq = authorizedRequest(githubToken, "$API_BASE/repos/$githubOwner/$newRepoName/git/commits")
            .post(commitPayload.toString().toRequestBody(jsonMediaType))
            .build()
        val newCommitSha = client.newCall(commitReq).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw GitHubApiException(
                    stage = BuildPhase.PUSHING_CODE,
                    shortMessage = friendlyHttpMessage(response.code, "Git commit failed", body),
                    httpStatusCode = response.code,
                    rawResponse = body.ifBlank { response.message }
                )
            }
            JSONObject(body).getString("sha")
        }

        val patchRefPayload = JSONObject().apply {
            put("sha", newCommitSha)
            put("force", false)
        }
        val patchReq = authorizedRequest(
            githubToken,
            "$API_BASE/repos/$githubOwner/$newRepoName/git/refs/heads/${encodePathSegment(defaultBranch)}"
        ).patch(patchRefPayload.toString().toRequestBody(jsonMediaType)).build()

        client.newCall(patchReq).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw GitHubApiException(
                    stage = BuildPhase.PUSHING_CODE,
                    shortMessage = friendlyHttpMessage(response.code, "Branch update failed", body),
                    httpStatusCode = response.code,
                    rawResponse = body.ifBlank { response.message }
                )
            }
        }

        return newCommitSha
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

    private suspend fun fetchBranchHeadSha(
        githubToken: String,
        owner: String,
        repo: String,
        branch: String
    ): String {
        repeat(6) { attempt ->
            val req = authorizedRequest(
                githubToken,
                "$API_BASE/repos/$owner/$repo/git/ref/heads/${encodePathSegment(branch)}"
            ).get().build()
            client.newCall(req).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    return JSONObject(body).getJSONObject("object").getString("sha")
                }
                if (attempt == 5) {
                    throw GitHubApiException(
                        stage = BuildPhase.PUSHING_CODE,
                        shortMessage = friendlyHttpMessage(response.code, "Branch '$branch' not ready", body),
                        httpStatusCode = response.code,
                        rawResponse = body.ifBlank { response.message }
                    )
                }
            }
            delay(1200)
        }
        throw GitHubApiException(BuildPhase.PUSHING_CODE, "Branch '$branch' unavailable.")
    }

    private fun fetchCommitTreeSha(
        githubToken: String,
        owner: String,
        repo: String,
        commitSha: String
    ): String {
        val req = authorizedRequest(
            githubToken,
            "$API_BASE/repos/$owner/$repo/git/commits/$commitSha"
        ).get().build()
        client.newCall(req).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw GitHubApiException(
                    stage = BuildPhase.PUSHING_CODE,
                    shortMessage = friendlyHttpMessage(response.code, "Failed reading base commit", body),
                    httpStatusCode = response.code,
                    rawResponse = body.ifBlank { response.message }
                )
            }
            return JSONObject(body).getJSONObject("tree").getString("sha")
        }
    }

    private fun fetchTreeBlobs(
        githubToken: String,
        owner: String,
        repo: String,
        treeSha: String
    ): List<Pair<String, String>> {
        val req = authorizedRequest(
            githubToken,
            "$API_BASE/repos/$owner/$repo/git/trees/$treeSha?recursive=1"
        ).get().build()
        client.newCall(req).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw GitHubApiException(
                    stage = BuildPhase.PUSHING_CODE,
                    shortMessage = friendlyHttpMessage(response.code, "Failed reading repository tree", body),
                    httpStatusCode = response.code,
                    rawResponse = body.ifBlank { response.message }
                )
            }
            val tree = JSONObject(body).optJSONArray("tree") ?: JSONArray()
            return buildList {
                for (i in 0 until tree.length()) {
                    val entry = tree.getJSONObject(i)
                    if (entry.optString("type") == "blob") {
                        add(entry.getString("path") to entry.getString("sha"))
                    }
                }
            }
        }
    }

    private fun fetchBlobUtf8(
        githubToken: String,
        owner: String,
        repo: String,
        blobSha: String
    ): String? {
        val req = authorizedRequest(
            githubToken,
            "$API_BASE/repos/$owner/$repo/git/blobs/$blobSha"
        ).get().build()
        client.newCall(req).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw GitHubApiException(
                    stage = BuildPhase.PUSHING_CODE,
                    shortMessage = friendlyHttpMessage(response.code, "Failed fetching blob", body),
                    httpStatusCode = response.code,
                    rawResponse = body.ifBlank { response.message }
                )
            }
            val json = JSONObject(body)
            if (json.optString("encoding") != "base64") return null
            val encoded = json.optString("content").replace("\n", "").replace("\r", "")
            val bytes = Base64.decode(encoded, Base64.DEFAULT)
            // Skip binary files containing null bytes
            if (bytes.any { it == 0.toByte() }) return null
            return String(bytes, Charsets.UTF_8)
        }
    }

    private suspend fun pollActionsAndResolveApk(
        githubToken: String,
        githubOwner: String,
        newRepoName: String,
        targetCommitSha: String,
        actionsUrl: String,
        onStatus: (String) -> Unit
    ): String {
        var latestRunUrl = actionsUrl
        // Poll every 8 seconds up to ~8 minutes (60 attempts)
        for (attempt in 0 until 60) {
            delay(8000)
            val req = authorizedRequest(
                githubToken,
                "$API_BASE/repos/$githubOwner/$newRepoName/actions/runs?per_page=10"
            ).get().build()

            client.newCall(req).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw GitHubApiException(
                        stage = BuildPhase.COMPILING_APK,
                        shortMessage = friendlyHttpMessage(response.code, "Actions polling failed", body),
                        httpStatusCode = response.code,
                        rawResponse = body.ifBlank { response.message }
                    )
                }
                val runs = JSONObject(body).optJSONArray("workflow_runs")
                if (runs != null && runs.length() > 0) {
                    val matchedRun = findTargetRun(runs, targetCommitSha, allowFallback = attempt >= 2)
                    if (matchedRun != null) {
                        val status = matchedRun.optString("status")
                        val conclusion = matchedRun.optString("conclusion")
                        latestRunUrl = matchedRun.optString("html_url", actionsUrl).ifBlank { actionsUrl }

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
                                    throw GitHubApiException(
                                        stage = BuildPhase.COMPILING_APK,
                                        shortMessage = "Workflow failed ($conclusion).",
                                        httpStatusCode = 200,
                                        rawResponse = matchedRun.toString(2)
                                    )
                                }
                            }
                            else -> onStatus(status.replace('_', ' ').replaceFirstChar { it.uppercase() })
                        }
                    } else {
                        onStatus("Queued")
                    }
                } else {
                    onStatus("Queued")
                }
            }
        }
        return latestRunUrl
    }

    private fun findTargetRun(
        runs: JSONArray,
        targetCommitSha: String,
        allowFallback: Boolean
    ): JSONObject? {
        for (i in 0 until runs.length()) {
            val run = runs.getJSONObject(i)
            if (run.optString("head_sha") == targetCommitSha) {
                return run
            }
        }
        return if (allowFallback && runs.length() > 0) runs.getJSONObject(0) else null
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
        val pkgPath = pkg.replace('.', '/')
        val appName = config.appName.trim()
        val primaryHex = cleanHex6(config.primaryColorHex, "4F46E5")
        val accentHex = cleanHex6(config.accentColorHex, "0EA5E9")
        val iconBgHex = cleanHex6(config.iconBgColorHex, "EEF2FF")
        val navName = config.navigationStyle.name
        val updateDialogTitle = "Update $appName"

        return source
            .replace("{{APP_NAME}}", appName)
            .replace("{{PACKAGE_NAME}}", pkg)
            .replace("{{PACKAGE_PATH}}", pkgPath)
            .replace("{{PRIMARY_COLOR_HEX}}", "0xFF$primaryHex")
            .replace("{{ACCENT_COLOR_HEX}}", "0xFF$accentHex")
            .replace("{{ICON_BG_HEX}}", "#$iconBgHex")
            .replace("{{ENABLE_UPDATER}}", config.enableAutoUpdater.toString())
            .replace("{{FORCE_UPDATE}}", config.enableForceUpdate.toString())
            .replace("{{ENABLE_OFFLINE_BANNER}}", config.enableOfflineBanner.toString())
            .replace("{{NAV_STYLE}}", navName)
            .replace("{{UPDATE_DIALOG_TITLE}}", updateDialogTitle)
            .replace("{{REPO_NAME}}", config.repoName.trim())
            .replace("{{GITHUB_REPO}}", "$githubOwner/${config.repoName.trim()}")
            .replace("com.template.app", pkg)
    }

    private fun resolveTemplateSlug(githubOwner: String, templateRepo: String): String {
        val cleanTemplate = templateRepo.trim()
        return if (cleanTemplate.contains("/")) cleanTemplate else "$githubOwner/$cleanTemplate"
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

    private fun encodePathSegment(segment: String): String =
        URLEncoder.encode(segment, "UTF-8").replace("+", "%20")

    private fun authorizedRequest(token: String, url: String): Request.Builder {
        val clean = sanitizeToken(token)
        return Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $clean")
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "TeriBono-Android")
    }

    private fun extractGitHubMessage(body: String): String =
        runCatching { JSONObject(body).optString("message") }.getOrNull().orEmpty()

    private fun friendlyHttpMessage(code: Int, fallbackTitle: String, body: String): String {
        val apiMessage = extractGitHubMessage(body)
        return when (code) {
            401 -> "Invalid GitHub token (HTTP 401). Regenerate a ghp_ or github_pat_ token."
            403 -> "Permission denied (HTTP 403)."
            404 -> "Resource not found (HTTP 404)."
            422 -> if (apiMessage.isNotBlank()) apiMessage else "Validation failed (HTTP 422)."
            else -> if (apiMessage.isNotBlank()) "$fallbackTitle: $apiMessage" else "$fallbackTitle (HTTP $code)."
        }
    }

    companion object {
        private const val API_BASE = "https://api.github.com"
        private val REPO_SEGMENT_REGEX = Regex("^[a-zA-Z0-9._-]+$")
        private val SOURCE_PREFIXES = listOf(
            "app/src/main/java/{{PACKAGE_PATH}}/",
            "app/src/main/java/com/template/app/"
        )

        fun parseOwnerAndRepo(
            repoUrl: String,
            fallbackOwner: String,
            fallbackRepo: String
        ): Pair<String, String> {
            val trimmed = repoUrl.trim()
                .removePrefix("https://github.com/")
                .removePrefix("http://github.com/")
                .removePrefix("github.com/")
                .trimEnd('/')
                .removeSuffix(".git")
            val parts = trimmed.split('/').filter { it.isNotBlank() }
            return if (parts.size >= 2) {
                parts[0] to parts[1]
            } else {
                fallbackOwner.trim() to fallbackRepo.trim()
            }
        }

        fun sanitizeToken(raw: String): String {
            var t = raw.trim().trim('"', '\'')
            if (t.startsWith("Bearer ", ignoreCase = true)) {
                t = t.substring(7).trim()
            } else if (t.startsWith("token ", ignoreCase = true)) {
                t = t.substring(6).trim()
            }
            return t.replace(Regex("[\\s\\u200B-\\u200D\\uFEFF]"), "")
        }
    }
}
