package com.teribono.ahsantcr.github

import android.util.Base64
import com.teribono.ahsantcr.data.StudioPayloadJson
import com.teribono.ahsantcr.model.ActionsJobInfo
import com.teribono.ahsantcr.model.ActionsJobStep
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.BuildErrorInfo
import com.teribono.ahsantcr.model.BuildPhase
import com.teribono.ahsantcr.model.GitHubCredentials
import com.teribono.ahsantcr.model.RepoAvailabilityState
import com.teribono.ahsantcr.utils.LauncherIconGenerator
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
    val owner: String,
    val repoHtmlUrl: String,
    val actionsUrl: String,
    val apkDownloadUrl: String
)

data class ConnectionVerificationResult(
    val login: String,
    val templateSlug: String,
    val message: String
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
        templateRepo: String
    ): Result<ConnectionVerificationResult> = withContext(Dispatchers.IO) {
        val cleanToken = sanitizeToken(token)
        if (cleanToken.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter GitHub token first."))
        }
        val slug = resolveTemplateSlug(templateRepo)

        runCatching {
            val login = fetchAuthenticatedUserLogin(cleanToken)
            val templateReq = authorizedRequest(cleanToken, "$API_BASE/repos/$slug").get().build()
            client.newCall(templateReq).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val apiMsg = extractGitHubMessage(body)
                    val msg = when (response.code) {
                        401 -> "HTTP 401: Bad credentials. Paste a valid ghp_ or github_pat_ token."
                        404 -> "Master template '$slug' not found (HTTP 404)."
                        else -> if (apiMsg.isNotBlank()) "HTTP ${response.code}: $apiMsg" else "HTTP ${response.code}"
                    }
                    throw IllegalStateException(msg)
                }
            }
            ConnectionVerificationResult(
                login = login,
                templateSlug = slug,
                message = "Connected as @$login"
            )
        }
    }

    private fun fetchAuthenticatedUserLogin(cleanToken: String): String {
        val req = authorizedRequest(cleanToken, "$API_BASE/user").get().build()
        client.newCall(req).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful || body.isBlank()) {
                val apiMsg = extractGitHubMessage(body)
                val msg = when (response.code) {
                    401 -> "HTTP 401: Bad credentials. Paste a valid ghp_ or github_pat_ token."
                    else -> if (apiMsg.isNotBlank()) "HTTP ${response.code}: $apiMsg" else "Failed to verify GitHub user (HTTP ${response.code})."
                }
                throw GitHubApiException(
                    stage = BuildPhase.CREATING_REPO,
                    shortMessage = msg,
                    httpStatusCode = response.code,
                    rawResponse = body.ifBlank { response.message }
                )
            }
            val login = JSONObject(body).optString("login").trim()
            if (login.isBlank()) {
                throw GitHubApiException(
                    stage = BuildPhase.CREATING_REPO,
                    shortMessage = "GitHub token did not return a user login.",
                    httpStatusCode = response.code,
                    rawResponse = body
                )
            }
            return login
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

    suspend fun checkRepoAvailability(
        token: String,
        owner: String,
        repoName: String
    ): RepoAvailabilityState = withContext(Dispatchers.IO) {
        val cleanToken = sanitizeToken(token)
        val cleanRepo = repoName.trim()

        if (cleanToken.isBlank()) {
            return@withContext RepoAvailabilityState.Error("Enter GitHub token first.")
        }
        if (cleanRepo.isBlank() || !REPO_SEGMENT_REGEX.matches(cleanRepo)) {
            return@withContext RepoAvailabilityState.Error("Invalid repo name.")
        }

        runCatching {
            val targetOwner = fetchAuthenticatedUserLogin(cleanToken)
                .ifBlank { owner.trim() }
            val url = "$API_BASE/repos/${encodePathSegment(targetOwner)}/${encodePathSegment(cleanRepo)}"
            val req = authorizedRequest(cleanToken, url).get().build()
            client.newCall(req).execute().use { response ->
                when (response.code) {
                    404 -> RepoAvailabilityState.Available("$targetOwner/$cleanRepo is available")
                    in 200..299 -> RepoAvailabilityState.Taken("$targetOwner/$cleanRepo already exists")
                    401 -> RepoAvailabilityState.Error("Invalid GitHub token (HTTP 401).")
                    else -> RepoAvailabilityState.Error("Check failed (HTTP ${response.code}).")
                }
            }
        }.getOrElse { err ->
            RepoAvailabilityState.Error(err.message ?: "Check failed.")
        }
    }

    suspend fun fetchJobLogTail(
        token: String,
        owner: String,
        repoName: String,
        jobId: Long,
        maxLines: Int = 80
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanToken = sanitizeToken(token)
        if (cleanToken.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter GitHub token first."))
        }
        runCatching {
            val url = "$API_BASE/repos/${encodePathSegment(owner.trim())}/${encodePathSegment(repoName.trim())}/actions/jobs/$jobId/logs"
            val req = authorizedRequest(cleanToken, url).get().build()
            client.newCall(req).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("Logs unavailable (HTTP ${response.code}).")
                }
                val lines = text.lines()
                if (lines.size <= maxLines) text.ifBlank { "No log output yet." }
                else lines.takeLast(maxLines).joinToString("\n")
            }
        }
    }

    suspend fun resumePolling(
        token: String,
        owner: String,
        repoName: String,
        repoHtmlUrl: String,
        actionsUrl: String,
        targetCommitSha: String,
        knownRunId: Long? = null,
        onStatus: (String) -> Unit,
        onRunDiscovered: (Long) -> Unit,
        onJobsUpdate: (List<ActionsJobInfo>) -> Unit
    ): BuildOutcome = withContext(Dispatchers.IO) {
        val cleanToken = sanitizeToken(token)
        if (cleanToken.isBlank()) {
            throw GitHubApiException(BuildPhase.COMPILING_APK, "GitHub token is required.")
        }
        val apkDownloadUrl = pollActionsAndResolveApk(
            githubToken = cleanToken,
            githubOwner = owner.trim(),
            newRepoName = repoName.trim(),
            targetCommitSha = targetCommitSha,
            actionsUrl = actionsUrl,
            knownRunId = knownRunId,
            onStatus = onStatus,
            onRunDiscovered = onRunDiscovered,
            onJobsUpdate = onJobsUpdate
        )
        BuildOutcome(
            owner = owner.trim(),
            repoHtmlUrl = repoHtmlUrl,
            actionsUrl = actionsUrl,
            apkDownloadUrl = apkDownloadUrl
        )
    }

    suspend fun runBuildPipeline(
        credentials: GitHubCredentials,
        config: AppProjectConfig,
        onPhaseUpdate: (BuildPhase, String) -> Unit,
        onUserResolved: (String) -> Unit = {},
        onCommitReady: (owner: String, repoHtmlUrl: String, actionsUrl: String, commitSha: String) -> Unit = { _, _, _, _ -> },
        onRunDiscovered: (Long) -> Unit = {},
        onJobsUpdate: (List<ActionsJobInfo>) -> Unit = {}
    ): BuildOutcome = withContext(Dispatchers.IO) {
        val githubToken = sanitizeToken(credentials.token)
        val newRepoName = config.repoName.trim()
        val templateSlug = resolveTemplateSlug(credentials.templateRepo)
        val (templateOwner, templateRepoName) = splitTemplateSlug(templateSlug)

        if (githubToken.isBlank()) {
            throw GitHubApiException(BuildPhase.CREATING_REPO, "GitHub token is required.")
        }
        if (newRepoName.isBlank()) {
            throw GitHubApiException(BuildPhase.CREATING_REPO, "Repository name is required.")
        }

        // Stage 1: Auto-detect authenticated target user from token, then generate from master template
        onPhaseUpdate(BuildPhase.CREATING_REPO, "Verifying GitHub account")
        val authenticatedUserLogin = fetchAuthenticatedUserLogin(githubToken)
        onUserResolved(authenticatedUserLogin)

        onPhaseUpdate(BuildPhase.CREATING_REPO, "Generating $authenticatedUserLogin/$newRepoName")
        val repoHtmlUrl = generateRepositoryFromTemplate(
            githubToken = githubToken,
            templateOwner = templateOwner,
            templateRepoName = templateRepoName,
            targetOwner = authenticatedUserLogin,
            newRepoName = newRepoName,
            isPrivateRepo = config.isPrivateRepo,
            onStatus = { status -> onPhaseUpdate(BuildPhase.CREATING_REPO, status) }
        )
        // Wait 3.5 seconds so GitHub finishes initializing template files
        delay(3500)

        // Stage 2: Inject Release Signing Secrets (If Keystore + Password Provided)
        if (credentials.keystoreBase64.isNotBlank() && credentials.storePassword.isNotBlank()) {
            onPhaseUpdate(BuildPhase.SETTING_SECRETS, "Encrypting signing secrets")
            injectReleaseSigningSecrets(
                githubToken = githubToken,
                githubOwner = authenticatedUserLogin,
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
            githubOwner = authenticatedUserLogin,
            newRepoName = newRepoName,
            config = config,
            onProgress = { detail -> onPhaseUpdate(BuildPhase.PUSHING_CODE, detail) }
        )

        // Stage 4: Track Live Build & Download APK
        val actionsUrl = "$repoHtmlUrl/actions"
        onCommitReady(authenticatedUserLogin, repoHtmlUrl, actionsUrl, commitSha)
        onPhaseUpdate(BuildPhase.COMPILING_APK, "Queued")
        val apkDownloadUrl = pollActionsAndResolveApk(
            githubToken = githubToken,
            githubOwner = authenticatedUserLogin,
            newRepoName = newRepoName,
            targetCommitSha = commitSha,
            actionsUrl = actionsUrl,
            onStatus = { status -> onPhaseUpdate(BuildPhase.COMPILING_APK, status) },
            onRunDiscovered = onRunDiscovered,
            onJobsUpdate = onJobsUpdate
        )

        BuildOutcome(
            owner = authenticatedUserLogin,
            repoHtmlUrl = repoHtmlUrl,
            actionsUrl = actionsUrl,
            apkDownloadUrl = apkDownloadUrl
        )
    }

    internal suspend fun generateRepositoryFromTemplate(
        githubToken: String,
        templateOwner: String,
        templateRepoName: String,
        targetOwner: String,
        newRepoName: String,
        isPrivateRepo: Boolean,
        cooldownDelayMs: Long = 12_000L,
        onStatus: (String) -> Unit = {}
    ): String {
        val payload = JSONObject().apply {
            put("owner", targetOwner)
            put("name", newRepoName)
            put("private", isPrivateRepo)
            put("include_all_branches", false)
        }
        val url = "$API_BASE/repos/${encodePathSegment(templateOwner)}/${encodePathSegment(templateRepoName)}/generate"

        val maxRetries = 2
        for (attempt in 0..maxRetries) {
            val request = authorizedRequest(githubToken, url)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            var shouldRetryCooldown = false
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val htmlUrl = if (body.isNotBlank()) {
                        runCatching { JSONObject(body).optString("html_url") }.getOrNull().orEmpty()
                    } else {
                        ""
                    }
                    return htmlUrl.ifBlank { "https://github.com/$targetOwner/$newRepoName" }
                }

                val isTooQuickly = response.code == 422 && body.contains("too quickly", ignoreCase = true)
                if (isTooQuickly && attempt < maxRetries) {
                    shouldRetryCooldown = true
                } else {
                    throw GitHubApiException(
                        stage = BuildPhase.CREATING_REPO,
                        shortMessage = friendlyHttpMessage(response.code, "Template generation failed", body),
                        httpStatusCode = response.code,
                        rawResponse = body.ifBlank { response.message }
                    )
                }
            }

            if (shouldRetryCooldown) {
                onStatus("GitHub cooldown, retrying in 12s...")
                delay(cooldownDelayMs)
                onStatus("Generating $targetOwner/$newRepoName")
            }
        }

        throw GitHubApiException(
            stage = BuildPhase.CREATING_REPO,
            shortMessage = "Template generation failed after cooldown retries.",
            httpStatusCode = 422
        )
    }

    private suspend fun injectReleaseSigningSecrets(
        githubToken: String,
        githubOwner: String,
        newRepoName: String,
        credentials: GitHubCredentials
    ) {
        val pkReq = authorizedRequest(
            githubToken,
            "$API_BASE/repos/$githubOwner/$newRepoName/actions/secrets/public-key"
        ).get().build()

        var fetchedKey: Pair<String, String>? = null
        var lastErrorCode: Int? = null
        var lastErrorBody = ""
        var lastErrorMsg = "Failed to fetch Actions key"

        for (attempt in 1..5) {
            val attemptResult = runCatching {
                client.newCall(pkReq).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (response.isSuccessful && body.isNotBlank()) {
                        val json = JSONObject(body)
                        json.getString("key_id") to json.getString("key")
                    } else {
                        lastErrorCode = response.code
                        lastErrorBody = body.ifBlank { response.message }
                        lastErrorMsg = friendlyHttpMessage(response.code, "Failed to fetch Actions key", body)
                        null
                    }
                }
            }.getOrElse { err ->
                lastErrorCode = null
                lastErrorBody = err.message.orEmpty()
                lastErrorMsg = err.message ?: "Failed to fetch Actions key"
                null
            }

            if (attemptResult != null) {
                fetchedKey = attemptResult
                break
            }
            if (attempt < 5) {
                delay(2500)
            }
        }

        val (keyId, publicKey) = fetchedKey ?: throw GitHubApiException(
            stage = BuildPhase.SETTING_SECRETS,
            shortMessage = lastErrorMsg,
            httpStatusCode = lastErrorCode,
            rawResponse = lastErrorBody
        )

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

    internal suspend fun pushSingleTreeCommit(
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

        val editableBlobs = blobs.filter { (path, _) ->
            isEditableTemplateFile(path) && !isReadmePath(path) && !isTemplateDocToDelete(path)
        }
        val newPkgPath = config.packageName.trim().replace('.', '/')
        val treeEntries = JSONArray()

        for ((index, blob) in editableBlobs.withIndex()) {
            val (path, blobSha) = blob
            onProgress("Processing ${index + 1}/${editableBlobs.size}")

            val originalContent = fetchBlobUtf8(githubToken, githubOwner, newRepoName, blobSha)
                ?: continue
            val isKotlinFile = path.endsWith(".kt", ignoreCase = true)
            val updatedContent = applyPlaceholders(
                source = originalContent,
                config = config,
                githubOwner = githubOwner,
                escapeForKotlin = isKotlinFile
            )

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

        // Upload generated adaptive launcher foreground PNG inside the same single commit
        val iconPngBytes = runCatching {
            LauncherIconGenerator.generateForegroundPng(
                iconType = config.iconType,
                monogram = config.iconMonogram,
                symbol = config.iconSymbol,
                foregroundHex = config.iconForegroundHex
            )
        }.getOrNull()
        if (iconPngBytes != null && iconPngBytes.isNotEmpty()) {
            onProgress("Generating launcher icon")
            val iconBlobSha = createBinaryBlob(githubToken, githubOwner, newRepoName, iconPngBytes)
            if (iconBlobSha != null) {
                val targetIconPath = "app/src/main/res/drawable-nodpi/ic_launcher_foreground.png"
                // Delete conflicting foreground drawable resources so Android resource merger stays clean
                blobs.forEach { (path, _) ->
                    val isConflicting = path != targetIconPath && (
                        path == "app/src/main/res/drawable/ic_launcher_foreground.xml" ||
                            path == "app/src/main/res/drawable/ic_launcher_foreground.png" ||
                            path == "app/src/main/res/drawable/ic_launcher_foreground.webp" ||
                            path == "app/src/main/res/drawable-v24/ic_launcher_foreground.xml"
                        )
                    if (isConflicting) {
                        treeEntries.put(JSONObject().apply {
                            put("path", path)
                            put("mode", "100644")
                            put("type", "blob")
                            put("sha", JSONObject.NULL)
                        })
                    }
                }
                treeEntries.put(JSONObject().apply {
                    put("path", targetIconPath)
                    put("mode", "100644")
                    put("type", "blob")
                    put("sha", iconBlobSha)
                })
            }
        }

        // Overwrite README.md with a bespoke app README and remove template-only documentation files
        blobs.forEach { (path, _) ->
            if ((isReadmePath(path) && path != "README.md") || isTemplateDocToDelete(path)) {
                treeEntries.put(JSONObject().apply {
                    put("path", path)
                    put("mode", "100644")
                    put("type", "blob")
                    put("sha", JSONObject.NULL)
                })
            }
        }
        treeEntries.put(JSONObject().apply {
            put("path", "README.md")
            put("mode", "100644")
            put("type", "blob")
            put("content", buildCustomReadme(config, githubOwner))
        })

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
                val body = response.body?.string().orEmpty()
                if (body.isNotBlank()) {
                    val json = JSONObject(body)
                    return json.optString("default_branch", "main").ifBlank { "main" }
                }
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

    private fun createBinaryBlob(
        githubToken: String,
        owner: String,
        repo: String,
        bytes: ByteArray
    ): String? {
        val payload = JSONObject().apply {
            put("content", Base64.encodeToString(bytes, Base64.NO_WRAP))
            put("encoding", "base64")
        }
        val req = authorizedRequest(githubToken, "$API_BASE/repos/$owner/$repo/git/blobs")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        return client.newCall(req).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful || body.isBlank()) return@use null
            runCatching { JSONObject(body).optString("sha").ifBlank { null } }.getOrNull()
        }
    }

    private fun fetchRunJobs(
        githubToken: String,
        owner: String,
        repo: String,
        runId: Long
    ): List<ActionsJobInfo> {
        val req = authorizedRequest(
            githubToken,
            "$API_BASE/repos/$owner/$repo/actions/runs/$runId/jobs?per_page=20"
        ).get().build()
        return runCatching {
            client.newCall(req).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful || body.isBlank()) return@use emptyList()
                val jobsArr = JSONObject(body).optJSONArray("jobs") ?: return@use emptyList()
                buildList {
                    for (i in 0 until jobsArr.length()) {
                        val job = jobsArr.getJSONObject(i)
                        val stepsArr = job.optJSONArray("steps") ?: JSONArray()
                        val steps = buildList {
                            for (s in 0 until stepsArr.length()) {
                                val step = stepsArr.getJSONObject(s)
                                add(
                                    ActionsJobStep(
                                        name = step.optString("name", "Step ${s + 1}"),
                                        status = step.optString("status", "queued"),
                                        conclusion = step.optString("conclusion")
                                    )
                                )
                            }
                        }
                        add(
                            ActionsJobInfo(
                                jobId = job.optLong("id", 0L),
                                name = job.optString("name", "Build"),
                                status = job.optString("status", "queued"),
                                conclusion = job.optString("conclusion"),
                                steps = steps
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private suspend fun pollActionsAndResolveApk(
        githubToken: String,
        githubOwner: String,
        newRepoName: String,
        targetCommitSha: String,
        actionsUrl: String,
        knownRunId: Long? = null,
        onStatus: (String) -> Unit,
        onRunDiscovered: (Long) -> Unit,
        onJobsUpdate: (List<ActionsJobInfo>) -> Unit
    ): String {
        var latestRunUrl = actionsUrl
        var discoveredRunId = knownRunId
        // Poll every 8 seconds up to ~8 minutes (60 attempts)
        for (attempt in 0 until 60) {
            if (attempt > 0 || knownRunId == null) {
                delay(8000)
            }
            val runEndpoint = if (discoveredRunId != null && discoveredRunId > 0L) {
                "$API_BASE/repos/$githubOwner/$newRepoName/actions/runs/$discoveredRunId"
            } else {
                "$API_BASE/repos/$githubOwner/$newRepoName/actions/runs?per_page=10"
            }
            val req = authorizedRequest(githubToken, runEndpoint).get().build()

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
                val json = JSONObject(body)
                val matchedRun = if (discoveredRunId != null && discoveredRunId > 0L) {
                    json
                } else {
                    val runs = json.optJSONArray("workflow_runs")
                    if (runs != null && runs.length() > 0) {
                        findTargetRun(runs, targetCommitSha, allowFallback = attempt >= 2)
                    } else null
                }

                if (matchedRun != null) {
                    val runId = matchedRun.optLong("id", 0L)
                    if (runId > 0L && discoveredRunId != runId) {
                        discoveredRunId = runId
                        onRunDiscovered(runId)
                    }
                    if (runId > 0L) {
                        val jobs = fetchRunJobs(githubToken, githubOwner, newRepoName, runId)
                        if (jobs.isNotEmpty()) {
                            onJobsUpdate(jobs)
                        }
                    }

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
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return@use null
            val json = JSONObject(body)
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
        githubOwner: String,
        escapeForKotlin: Boolean = false
    ): String {
        fun lit(value: String): String =
            if (escapeForKotlin) escapeKotlinString(value) else value

        val pkg = config.packageName.trim()
        val pkgPath = pkg.replace('.', '/')
        val appName = config.appName.trim()
        val versionName = config.versionName.trim().ifBlank { "1.0.0" }
        val primaryHex = cleanHex6(config.primaryColorHex, "4F46E5")
        val accentHex = cleanHex6(config.accentColorHex, "0EA5E9")
        val iconBgHex = cleanHex6(config.iconBgColorHex, "EEF2FF")
        val homeTab = config.customHomeTab.trim().ifBlank { "Home" }
        val extraTab = config.customExtraTab.trim().ifBlank { "Explore" }
        val settingsTab = config.customSettingsTab.trim().ifBlank { "Settings" }
        val updateDialogTitle = config.updateDialogTitle.trim().ifBlank { "Update Available" }
        val homeBlocksCsv = config.activeHomeBlocks.joinToString(",") { it.name }
        val quickActionsJson = StudioPayloadJson.encodeQuickActions(config.quickActions)
        val screensConfigJson = StudioPayloadJson.encodeScreens(config.customScreens)
        val initialItemsJson = if (config.starterItems.isNotEmpty()) {
            StudioPayloadJson.encodeUniversalItems(config.starterItems)
        } else {
            config.legacyInitialItemsJson.trim().ifBlank { "[]" }
        }
        val emptyStateTitle = config.emptyStateTitle.trim().ifBlank { "Nothing here yet" }
        val emptyStateSubtitle = config.emptyStateSubtitle.trim().ifBlank { "Tap + to add your first item" }
        val primaryActionText = config.primaryActionText.trim().ifBlank { "Explore" }
        val orderTemplate = config.orderMessageTemplate.trim()
            .ifBlank { "Hi, I want to order {{ITEM}} ({{PRICE}})." }
        val ownerPin = config.ownerAdminPin.filter { it.isDigit() }.take(4).ifBlank { "1234" }
        val appLockPin = config.appLockPin.filter { it.isDigit() }.take(4)
        val modeExtrasJson = StudioPayloadJson.encodeModeExtras(config.mergedModeExtras())

        return source
            // 1-4: Core Identity
            .replace("{{APP_NAME}}", lit(appName))
            .replace("{{PACKAGE_NAME}}", pkg)
            .replace("{{PACKAGE_PATH}}", pkgPath)
            .replace("{{VERSION_NAME}}", versionName)
            // 5-7: Colors
            .replace("{{PRIMARY_COLOR_HEX}}", "0xFF$primaryHex")
            .replace("{{ACCENT_COLOR_HEX}}", "0xFF$accentHex")
            .replace("{{ICON_BG_HEX}}", "#$iconBgHex")
            // 8-16: Skin, Preset, Geometry & Typography
            .replace("{{THEME_PRESET}}", config.themePreset.name)
            .replace("{{UI_SKIN}}", config.uiSkin.name)
            .replace("{{HEADER_STYLE}}", config.headerStyle.name)
            .replace("{{FONT_STYLE}}", config.fontStyle.name)
            .replace("{{LIST_LAYOUT_MODE}}", config.listLayoutMode.name)
            .replace("{{BUTTON_STYLE}}", config.buttonStyle.name)
            .replace("{{CARD_CORNER_DP}}", config.cardCornerDp.toString())
            .replace("{{CARD_ELEVATION_DP}}", config.cardElevationDp.toString())
            .replace("{{CONTENT_DENSITY}}", config.contentDensity.name)
            // 17-21: Brand Identity
            .replace("{{BRAND_TAGLINE}}", lit(config.brandTagline.trim()))
            .replace("{{DEVELOPER_NAME}}", lit(config.developerName.trim()))
            .replace("{{CONTACT_EMAIL}}", lit(config.contactEmail.trim()))
            .replace("{{SOCIAL_URL}}", lit(config.socialUrl.trim()))
            .replace("{{PRIVACY_URL}}", lit(config.privacyUrl.trim()))
            // 22-29: Navigation, Blocks & Custom Tabs
            .replace("{{NAV_STYLE}}", config.navigationStyle.name)
            .replace("{{PAGE_TRANSITION}}", config.pageTransition.name)
            .replace("{{CUSTOM_HOME_TAB}}", lit(homeTab))
            .replace("{{CUSTOM_EXTRA_TAB}}", lit(extraTab))
            .replace("{{CUSTOM_SETTINGS_TAB}}", lit(settingsTab))
            .replace("{{HOME_BLOCKS_ORDER}}", lit(homeBlocksCsv))
            .replace("{{QUICK_ACTIONS_JSON}}", lit(quickActionsJson))
            .replace("{{SCREENS_CONFIG_JSON}}", lit(screensConfigJson))
            // 30-37: Widget Visibility Matrix
            .replace("{{SHOW_HEADER_BANNER}}", config.showHeaderBanner.toString())
            .replace("{{SHOW_CATEGORY_CHIPS}}", config.showCategoryChips.toString())
            .replace("{{SHOW_SEARCH_BAR}}", config.showSearchBar.toString())
            .replace("{{SHOW_ITEM_IMAGES}}", config.showItemImages.toString())
            .replace("{{SHOW_SHARE_BUTTON}}", config.showShareButton.toString())
            .replace("{{SHOW_COPY_BUTTON}}", config.showCopyButton.toString())
            .replace("{{SHOW_FAVORITE_BUTTON}}", config.showFavoriteButton.toString())
            .replace("{{SHOW_FAB_ADD_BUTTON}}", config.showFabAddButton.toString())
            // 38-45: App Mode, Real Content & Empty States
            .replace("{{APP_MODE}}", config.appMode.name)
            .replace("{{APP_URL}}", lit(config.appUrl.trim()))
            .replace("{{APP_DATA_URL}}", lit(config.appDataUrl.trim()))
            .replace("{{WHATSAPP_NUMBER}}", lit(config.whatsappNumber.trim()))
            .replace("{{INITIAL_ITEMS_JSON}}", lit(initialItemsJson))
            .replace("{{EMPTY_STATE_TITLE}}", lit(emptyStateTitle))
            .replace("{{EMPTY_STATE_SUBTITLE}}", lit(emptyStateSubtitle))
            .replace("{{PRIMARY_ACTION_TEXT}}", lit(primaryActionText))
            // 46-51: Video Player Gestures & Playback
            .replace("{{BRIGHTNESS_GESTURE_SIDE}}", config.brightnessGestureSide.name)
            .replace("{{VOLUME_GESTURE_SIDE}}", config.volumeGestureSide.name)
            .replace("{{DOUBLE_TAP_SEEK_SEC}}", config.doubleTapSeekSec.toString())
            .replace("{{ENABLE_SPEED_CONTROL}}", config.enableSpeedControl.toString())
            .replace("{{AUTO_PLAY_NEXT}}", config.autoPlayNext.toString())
            .replace("{{LOOP_PLAYBACK}}", config.loopPlayback.toString())
            // 52-55: WebView Controls
            .replace("{{ENABLE_AD_BLOCKER}}", config.enableAdBlocker.toString())
            .replace("{{ENABLE_PULL_REFRESH}}", config.enablePullRefresh.toString())
            .replace("{{SHOW_WEB_CONTROLS}}", config.showWebControls.toString())
            .replace("{{ENABLE_DESKTOP_MODE}}", config.enableDesktopMode.toString())
            // 56-63: Study, Commerce & Lifestyle
            .replace("{{QUIZ_TIMER_SECONDS}}", config.quizTimerSeconds.toString())
            .replace("{{SHUFFLE_QUESTIONS}}", config.shuffleQuestions.toString())
            .replace("{{SHOW_EXPLANATION_AFTER_ANSWER}}", config.showExplanationAfterAnswer.toString())
            .replace("{{ENABLE_HAPTICS_SOUND}}", config.enableHapticsSound.toString())
            .replace("{{CURRENCY_SYMBOL}}", lit(config.currencySymbol.symbol))
            .replace("{{ORDER_MESSAGE_TEMPLATE}}", lit(orderTemplate))
            .replace("{{DEFAULT_TASBEEH_TARGET}}", config.defaultTasbeehTarget.toString())
            .replace("{{DAILY_WATER_GOAL_ML}}", config.dailyWaterGoalMl.toString())
            // 64: V5.0 Deep Extras JSON Map
            .replace("{{MODE_EXTRAS_JSON}}", lit(modeExtrasJson))
            // 65-74: Ecosystem, Security & Monetization
            .replace("{{ENABLE_ONBOARDING}}", config.enableOnboarding.toString())
            .replace("{{ENABLE_UPDATER}}", config.enableAutoUpdater.toString())
            .replace("{{FORCE_UPDATE}}", config.enableForceUpdate.toString())
            .replace("{{UPDATE_DIALOG_TITLE}}", lit(updateDialogTitle))
            .replace("{{ENABLE_OFFLINE_BANNER}}", config.enableOfflineBanner.toString())
            .replace("{{APP_LOCK_PIN}}", lit(appLockPin))
            .replace("{{OWNER_ADMIN_PIN}}", lit(ownerPin))
            .replace("{{PROMO_BANNER_IMAGE}}", lit(config.promoBannerImage.trim()))
            .replace("{{PROMO_BANNER_LINK}}", lit(config.promoBannerLink.trim()))
            .replace("{{REMOTE_CONFIG_URL}}", lit(config.remoteConfigUrl.trim()))
            // Legacy compatibility aliases
            .replace("{{GRID_COLUMNS}}", config.gridColumns.toString())
            .replace("{{ALLOW_USER_ADD_ITEMS}}", config.allowUserAddItems.toString())
            .replace("{{ENABLE_WEBVIEW}}", config.enableWebView.toString())
            .replace("{{REPO_NAME}}", config.repoName.trim())
            .replace("{{GITHUB_REPO}}", "$githubOwner/${config.repoName.trim()}")
            .replace("com.template.app", pkg)
    }

    internal fun escapeKotlinString(input: String): String =
        input
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\r", "")
            .replace("\n", "\\n")
            .replace("$", "\\$")

    private fun splitTemplateSlug(slug: String): Pair<String, String> {
        val resolved = resolveTemplateSlug(slug)
        val parts = resolved.split("/")
        return parts[0] to parts[1]
    }

    internal fun buildCustomReadme(
        config: AppProjectConfig,
        githubOwner: String
    ): String {
        val appName = config.appName.trim().ifBlank { "Android App" }
        val tagline = config.brandTagline.trim()
            .ifBlank { "Modern Android application built with Kotlin and Jetpack Compose." }
        val modeLabel = config.appMode.label
        val modeCode = config.appMode.name
        val versionName = config.versionName.trim().ifBlank { "1.0.0" }
        val developerName = config.developerName.trim()
            .ifBlank { githubOwner.trim().ifBlank { "App Developer" } }
        val packageName = config.packageName.trim()

        return buildString {
            appendLine("# $appName")
            appendLine()
            appendLine(tagline)
            appendLine()
            appendLine("## App Details")
            appendLine()
            appendLine("- **App Mode:** $modeLabel (`$modeCode`)")
            appendLine("- **Version:** $versionName")
            if (packageName.isNotBlank()) {
                appendLine("- **Package ID:** `$packageName`")
            }
            appendLine("- **Developer:** $developerName")
            config.contactEmail.trim().takeIf { it.isNotBlank() }?.let {
                appendLine("- **Contact:** $it")
            }
            config.socialUrl.trim().takeIf { it.isNotBlank() }?.let {
                appendLine("- **Website:** $it")
            }
            config.privacyUrl.trim().takeIf { it.isNotBlank() }?.let {
                appendLine("- **Privacy Policy:** $it")
            }
            appendLine()
            appendLine("## Build")
            appendLine()
            appendLine("Automated Android release APKs are built via GitHub Actions on push to the default branch.")
        }.trimEnd() + "\n"
    }

    internal fun isReadmePath(path: String): Boolean =
        path.trim().replace('\\', '/').equals("README.md", ignoreCase = true)

    internal fun isTemplateDocToDelete(path: String): Boolean {
        val normalized = path.trim().replace('\\', '/')
        if (isReadmePath(normalized)) return false
        val lower = normalized.lowercase()
        val fileName = lower.substringAfterLast('/')
        if (fileName in TEMPLATE_DOC_FILENAMES) return true
        if (lower.startsWith("docs/") && lower.endsWith(".md")) return true
        return false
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
        private val TEMPLATE_DOC_FILENAMES = setOf(
            "plan.md",
            "notes.md",
            "todo.md",
            "roadmap.md",
            "template.md",
            "setup.md",
            "instructions.md",
            "spec.md",
            "docs.md",
            "guide.md",
            "architecture.md",
            "changelog.md",
            "agents.md",
            "claude.md",
            "gemini.md",
            "plan.txt",
            "notes.txt",
            "todo.txt"
        )

        fun resolveTemplateSlug(templateRepo: String): String {
            val cleaned = templateRepo.trim()
                .removePrefix("https://github.com/")
                .removePrefix("http://github.com/")
                .removePrefix("github.com/")
                .trim('/')
                .removeSuffix(".git")
            if (cleaned.isBlank()) return GitHubCredentials.DEFAULT_TEMPLATE_REPO
            val parts = cleaned.split('/').filter { it.isNotBlank() }
            return when {
                parts.size >= 2 -> "${parts[0]}/${parts[1]}"
                parts.size == 1 -> "${GitHubCredentials.DEFAULT_TEMPLATE_OWNER}/${parts[0]}"
                else -> GitHubCredentials.DEFAULT_TEMPLATE_REPO
            }
        }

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
