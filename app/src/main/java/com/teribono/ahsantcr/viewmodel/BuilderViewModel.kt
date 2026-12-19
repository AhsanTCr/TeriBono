package com.teribono.ahsantcr.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.teribono.ahsantcr.data.ActiveBuildRepository
import com.teribono.ahsantcr.data.ProjectHistoryRepository
import com.teribono.ahsantcr.data.SecurePrefsRepository
import com.teribono.ahsantcr.github.GitHubApiException
import com.teribono.ahsantcr.github.GitHubEngine
import com.teribono.ahsantcr.model.ActiveBuildSnapshot
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.BuildErrorInfo
import com.teribono.ahsantcr.model.BuildPhase
import com.teribono.ahsantcr.model.BuildProgressState
import com.teribono.ahsantcr.model.BuildStepItem
import com.teribono.ahsantcr.model.BuildStepStatus
import com.teribono.ahsantcr.model.ConnectionCheckState
import com.teribono.ahsantcr.model.CustomScreenConfig
import com.teribono.ahsantcr.model.DeleteRepoState
import com.teribono.ahsantcr.model.GitHubCredentials
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.model.JobLogState
import com.teribono.ahsantcr.model.KeystoreGenState
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.RepoAvailabilityState
import com.teribono.ahsantcr.model.SavedProjectRecord
import com.teribono.ahsantcr.model.ScreenIcon
import com.teribono.ahsantcr.model.ScreenType
import com.teribono.ahsantcr.model.WizardStep
import com.teribono.ahsantcr.updater.SelfUpdateChecker
import com.teribono.ahsantcr.updater.UpdateInfo
import com.teribono.ahsantcr.utils.KeystoreGenerator
import com.teribono.ahsantcr.utils.LauncherIconGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class BuilderViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepository = SecurePrefsRepository(application)
    private val historyRepository = ProjectHistoryRepository(application)
    private val activeBuildRepository = ActiveBuildRepository(application)
    private val gitHubEngine = GitHubEngine()

    private val _credentials = MutableStateFlow(prefsRepository.loadCredentials())
    val credentials: StateFlow<GitHubCredentials> = _credentials.asStateFlow()

    private val _config = MutableStateFlow(AppProjectConfig())
    val config: StateFlow<AppProjectConfig> = _config.asStateFlow()

    private val _currentStep = MutableStateFlow(WizardStep.GITHUB_SETUP)
    val currentStep: StateFlow<WizardStep> = _currentStep.asStateFlow()

    private val _isShowingBuildProgress = MutableStateFlow(false)
    val isShowingBuildProgress: StateFlow<Boolean> = _isShowingBuildProgress.asStateFlow()

    private val _buildProgress = MutableStateFlow(BuildProgressState())
    val buildProgress: StateFlow<BuildProgressState> = _buildProgress.asStateFlow()

    private val _pendingBuild = MutableStateFlow(activeBuildRepository.load())
    val pendingBuild: StateFlow<ActiveBuildSnapshot?> = _pendingBuild.asStateFlow()

    private val _jobLogState = MutableStateFlow<JobLogState>(JobLogState.Idle)
    val jobLogState: StateFlow<JobLogState> = _jobLogState.asStateFlow()

    private val _connectionState = MutableStateFlow<ConnectionCheckState>(ConnectionCheckState.Idle)
    val connectionState: StateFlow<ConnectionCheckState> = _connectionState.asStateFlow()

    private val _repoAvailabilityState = MutableStateFlow<RepoAvailabilityState>(RepoAvailabilityState.Idle)
    val repoAvailabilityState: StateFlow<RepoAvailabilityState> = _repoAvailabilityState.asStateFlow()

    private val _keystoreGenState = MutableStateFlow<KeystoreGenState>(KeystoreGenState.Idle)
    val keystoreGenState: StateFlow<KeystoreGenState> = _keystoreGenState.asStateFlow()

    private val _deleteRepoState = MutableStateFlow<DeleteRepoState>(DeleteRepoState.Idle)
    val deleteRepoState: StateFlow<DeleteRepoState> = _deleteRepoState.asStateFlow()

    private val _savedProjects = MutableStateFlow(historyRepository.loadProjects())
    val savedProjects: StateFlow<List<SavedProjectRecord>> = _savedProjects.asStateFlow()

    private val _activeInfoTopic = MutableStateFlow<InfoTopic?>(null)
    val activeInfoTopic: StateFlow<InfoTopic?> = _activeInfoTopic.asStateFlow()

    private val _availableUpdate = MutableStateFlow<UpdateInfo?>(null)
    val availableUpdate: StateFlow<UpdateInfo?> = _availableUpdate.asStateFlow()

    private var packageManuallyEdited = false
    private var repoManuallyEdited = false
    private var monogramManuallyEdited = false

    init {
        viewModelScope.launch {
            _availableUpdate.value = SelfUpdateChecker.checkForUpdate()
        }
    }

    fun dismissUpdateDialog() {
        _availableUpdate.value = null
    }

    fun showInfo(topic: InfoTopic) {
        _activeInfoTopic.value = topic
    }

    fun dismissInfo() {
        _activeInfoTopic.value = null
    }

    fun updateCredentials(transform: (GitHubCredentials) -> GitHubCredentials) {
        _credentials.update { current ->
            val updated = transform(current)
            prefsRepository.saveCredentials(updated)
            updated
        }
        _connectionState.value = ConnectionCheckState.Idle
    }

    fun verifyConnection() {
        val creds = _credentials.value
        _connectionState.value = ConnectionCheckState.Checking
        viewModelScope.launch {
            val result = gitHubEngine.verifyConnection(
                token = creds.token,
                githubOwner = creds.username,
                templateRepo = creds.templateRepo
            )
            _connectionState.value = result.fold(
                onSuccess = { msg -> ConnectionCheckState.Success(msg) },
                onFailure = { err -> ConnectionCheckState.Error(err.message ?: "Connection failed") }
            )
        }
    }

    fun generateKeystore() {
        val creds = _credentials.value
        val password = creds.storePassword
        val alias = creds.keyAlias.trim().ifBlank { "releasekey" }

        if (password.length < 6) {
            _keystoreGenState.value = KeystoreGenState.Error("Password needs 6+ characters")
            return
        }

        _keystoreGenState.value = KeystoreGenState.Generating
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                runCatching {
                    KeystoreGenerator.generatePkcs12Keystore(
                        alias = alias,
                        password = password
                    )
                }
            }
            result.onSuccess { generated ->
                _credentials.update { current ->
                    val updated = current.copy(
                        keystoreBase64 = generated.keystoreBase64,
                        storePassword = password,
                        keyPassword = password,
                        keyAlias = generated.alias
                    )
                    prefsRepository.saveCredentials(updated)
                    updated
                }
                _keystoreGenState.value = KeystoreGenState.Success("Generated PKCS12 (${generated.alias})")
            }.onFailure { err ->
                _keystoreGenState.value = KeystoreGenState.Error(err.message ?: "Generation failed")
            }
        }
    }

    fun updateAppName(name: String) {
        val cleanPkgSuffix = sanitizePackageSegment(name)
        val cleanRepoSlug = sanitizeRepoSegment(name)
        val derivedMonogram = LauncherIconGenerator.deriveMonogram(name)
        _config.update { current ->
            current.copy(
                appName = name,
                packageName = if (packageManuallyEdited) current.packageName else "com.app.$cleanPkgSuffix",
                repoName = if (repoManuallyEdited) current.repoName else "$cleanRepoSlug-android",
                iconMonogram = if (monogramManuallyEdited) current.iconMonogram else derivedMonogram
            )
        }
        if (!repoManuallyEdited) {
            _repoAvailabilityState.value = RepoAvailabilityState.Idle
        }
    }

    fun updatePackageName(pkg: String) {
        packageManuallyEdited = true
        _config.update { it.copy(packageName = pkg.lowercase().replace(" ", "")) }
    }

    fun updateRepoName(repo: String) {
        repoManuallyEdited = true
        _repoAvailabilityState.value = RepoAvailabilityState.Idle
        _config.update { it.copy(repoName = repo.replace(" ", "-")) }
    }

    fun checkRepoAvailability() {
        val creds = _credentials.value
        val repoName = _config.value.repoName.trim()
        _repoAvailabilityState.value = RepoAvailabilityState.Checking
        viewModelScope.launch {
            _repoAvailabilityState.value = gitHubEngine.checkRepoAvailability(
                token = creds.token,
                owner = creds.username,
                repoName = repoName
            )
        }
    }

    fun updatePrivateRepo(isPrivate: Boolean) {
        _config.update { it.copy(isPrivateRepo = isPrivate) }
    }

    fun updatePrimaryColor(hex: String) {
        _config.update { it.copy(primaryColorHex = hex) }
    }

    fun updateAccentColor(hex: String) {
        _config.update { it.copy(accentColorHex = hex) }
    }

    fun updateIconBgColor(hex: String) {
        _config.update { it.copy(iconBgColorHex = hex) }
    }

    fun updateIconType(type: IconType) {
        _config.update { it.copy(iconType = type) }
    }

    fun updateIconMonogram(monogram: String) {
        monogramManuallyEdited = true
        val cleaned = monogram.uppercase().filter { it.isLetterOrDigit() }.take(2)
        _config.update { it.copy(iconMonogram = cleaned) }
    }

    fun updateIconSymbol(symbol: IconSymbol) {
        _config.update { it.copy(iconSymbol = symbol) }
    }

    fun updateIconForeground(hex: String) {
        _config.update { it.copy(iconForegroundHex = hex) }
    }

    fun updateNavigationStyle(style: NavigationStyle) {
        _config.update { it.copy(navigationStyle = style) }
    }

    fun updateVersionName(version: String) {
        _config.update { it.copy(versionName = version.replace(" ", "").take(20)) }
    }

    fun updateUpdateDialogTitle(title: String) {
        _config.update { it.copy(updateDialogTitle = title.take(48)) }
    }

    fun updateEnableWebView(enabled: Boolean) {
        _config.update { it.copy(enableWebView = enabled) }
    }

    fun updateAppUrl(url: String) {
        _config.update { it.copy(appUrl = url.trim()) }
    }

    fun updateAutoUpdater(enabled: Boolean) {
        _config.update {
            it.copy(
                enableAutoUpdater = enabled,
                enableForceUpdate = if (enabled) it.enableForceUpdate else false
            )
        }
    }

    fun updateForceUpdate(enabled: Boolean) {
        _config.update { it.copy(enableForceUpdate = enabled) }
    }

    fun updateOfflineBanner(enabled: Boolean) {
        _config.update { it.copy(enableOfflineBanner = enabled) }
    }

    fun addScreen() {
        _config.update { current ->
            if (current.screens.size >= CustomScreenConfig.MAX_SCREENS) return@update current
            val nextIdx = current.screens.size + 1
            val newScreen = CustomScreenConfig(
                id = UUID.randomUUID().toString(),
                name = "Screen $nextIdx",
                icon = ScreenIcon.EXPLORE,
                type = ScreenType.CARDS_FEED
            )
            current.copy(screens = current.screens + newScreen)
        }
    }

    fun removeScreen(id: String) {
        _config.update { current ->
            if (current.screens.size <= 1) return@update current
            current.copy(screens = current.screens.filterNot { it.id == id })
        }
    }

    fun moveScreenUp(id: String) {
        _config.update { current ->
            val list = current.screens.toMutableList()
            val idx = list.indexOfFirst { it.id == id }
            if (idx <= 0) return@update current
            val item = list.removeAt(idx)
            list.add(idx - 1, item)
            current.copy(screens = list)
        }
    }

    fun moveScreenDown(id: String) {
        _config.update { current ->
            val list = current.screens.toMutableList()
            val idx = list.indexOfFirst { it.id == id }
            if (idx < 0 || idx >= list.lastIndex) return@update current
            val item = list.removeAt(idx)
            list.add(idx + 1, item)
            current.copy(screens = list)
        }
    }

    fun updateScreen(id: String, transform: (CustomScreenConfig) -> CustomScreenConfig) {
        _config.update { current ->
            current.copy(
                screens = current.screens.map { if (it.id == id) transform(it) else it }
            )
        }
    }

    fun goToStep(step: WizardStep) {
        if (step == WizardStep.GITHUB_SETUP || _credentials.value.hasRequiredFields) {
            _currentStep.value = step
        }
    }

    fun nextStep() {
        val nextIndex = (_currentStep.value.index + 1).coerceAtMost(WizardStep.entries.lastIndex)
        _currentStep.value = WizardStep.entries[nextIndex]
    }

    fun previousStep() {
        val prevIndex = (_currentStep.value.index - 1).coerceAtLeast(0)
        _currentStep.value = WizardStep.entries[prevIndex]
    }

    fun closeBuildProgress() {
        _isShowingBuildProgress.value = false
        _deleteRepoState.value = DeleteRepoState.Idle
        _jobLogState.value = JobLogState.Idle
    }

    fun cloneProject(record: SavedProjectRecord) {
        packageManuallyEdited = true
        repoManuallyEdited = true
        monogramManuallyEdited = true
        _repoAvailabilityState.value = RepoAvailabilityState.Idle
        _config.value = AppProjectConfig(
            appName = record.appName,
            packageName = record.packageName,
            repoName = record.newRepoName,
            isPrivateRepo = record.isPrivateRepo,
            primaryColorHex = record.primaryColorHex,
            accentColorHex = record.accentColorHex,
            iconBgColorHex = record.iconBgColorHex,
            iconType = record.iconType,
            iconMonogram = record.iconMonogram,
            iconSymbol = record.iconSymbol,
            iconForegroundHex = record.iconForegroundHex,
            navigationStyle = record.navStyle,
            versionName = record.versionName,
            updateDialogTitle = record.updateDialogTitle,
            enableWebView = record.enableWebView,
            appUrl = record.appUrl,
            enableAutoUpdater = record.enableUpdater,
            enableForceUpdate = record.enableForceUpdate,
            enableOfflineBanner = record.enableOfflineBanner,
            screens = record.screens.ifEmpty { CustomScreenConfig.defaultScreens() }
        )
        _isShowingBuildProgress.value = false
        _currentStep.value = WizardStep.IDENTITY
    }

    fun exportHistoryJson(): String = historyRepository.exportAllJson()

    fun importHistoryJson(raw: String): Result<Int> {
        val result = historyRepository.importJson(raw)
        result.onSuccess {
            _savedProjects.value = historyRepository.loadProjects()
        }
        return result
    }

    fun deleteProject(id: String) {
        _savedProjects.value = historyRepository.deleteProject(id)
    }

    fun dismissPendingBuild() {
        activeBuildRepository.clear()
        _pendingBuild.value = null
    }

    fun clearJobLog() {
        _jobLogState.value = JobLogState.Idle
    }

    fun loadJobLog(jobId: Long, jobName: String) {
        val repoUrl = _buildProgress.value.repoHtmlUrl.orEmpty()
        val (owner, repo) = GitHubEngine.parseOwnerAndRepo(
            repoUrl = repoUrl,
            fallbackOwner = _credentials.value.username,
            fallbackRepo = _config.value.repoName
        )
        _jobLogState.value = JobLogState.Loading(jobName)
        viewModelScope.launch {
            val result = gitHubEngine.fetchJobLogTail(
                token = _credentials.value.token,
                owner = owner,
                repoName = repo,
                jobId = jobId
            )
            _jobLogState.value = result.fold(
                onSuccess = { text -> JobLogState.Loaded(jobName, text) },
                onFailure = { err -> JobLogState.Error(jobName, err.message ?: "Logs unavailable") }
            )
        }
    }

    fun resumePendingBuild() {
        val snapshot = _pendingBuild.value ?: return
        val token = _credentials.value.token

        _deleteRepoState.value = DeleteRepoState.Idle
        _jobLogState.value = JobLogState.Idle
        _isShowingBuildProgress.value = true
        _buildProgress.value = BuildProgressState(
            isBuilding = true,
            activeRunId = snapshot.runId,
            repoHtmlUrl = snapshot.repoHtmlUrl,
            actionsUrl = snapshot.actionsUrl,
            steps = BuildPhase.entries.map { phase ->
                BuildStepItem(
                    phase = phase,
                    status = if (phase == BuildPhase.COMPILING_APK) BuildStepStatus.RUNNING else BuildStepStatus.DONE,
                    detail = if (phase == BuildPhase.COMPILING_APK) "Resuming..." else ""
                )
            }
        )

        viewModelScope.launch {
            val result = runCatching {
                gitHubEngine.resumePolling(
                    token = token,
                    owner = snapshot.owner,
                    repoName = snapshot.repoName,
                    repoHtmlUrl = snapshot.repoHtmlUrl,
                    actionsUrl = snapshot.actionsUrl,
                    targetCommitSha = snapshot.targetCommitSha,
                    knownRunId = snapshot.runId,
                    onStatus = { detail ->
                        _buildProgress.update { state ->
                            state.copy(
                                steps = state.steps.map { item ->
                                    if (item.phase == BuildPhase.COMPILING_APK) {
                                        item.copy(status = BuildStepStatus.RUNNING, detail = detail)
                                    } else item
                                }
                            )
                        }
                    },
                    onRunDiscovered = { runId ->
                        val updated = snapshot.copy(runId = runId)
                        activeBuildRepository.save(updated)
                        _pendingBuild.value = updated
                        _buildProgress.update { it.copy(activeRunId = runId) }
                    },
                    onJobsUpdate = { jobs ->
                        _buildProgress.update { it.copy(jobs = jobs) }
                    }
                )
            }

            result.onSuccess { outcome ->
                activeBuildRepository.clear()
                _pendingBuild.value = null
                _buildProgress.update { state ->
                    state.copy(
                        isBuilding = false,
                        steps = state.steps.map { it.copy(status = BuildStepStatus.DONE) },
                        repoHtmlUrl = outcome.repoHtmlUrl,
                        actionsUrl = outcome.actionsUrl,
                        apkDownloadUrl = outcome.apkDownloadUrl,
                        errorInfo = null
                    )
                }
            }.onFailure { err ->
                activeBuildRepository.clear()
                _pendingBuild.value = null
                handleBuildFailure(err, BuildPhase.COMPILING_APK)
            }
        }
    }

    fun resetDeleteRepoState() {
        _deleteRepoState.value = DeleteRepoState.Idle
    }

    fun deleteSavedProjectRepo(record: SavedProjectRecord) {
        val (owner, repo) = GitHubEngine.parseOwnerAndRepo(
            repoUrl = record.repoUrl,
            fallbackOwner = _credentials.value.username,
            fallbackRepo = record.newRepoName
        )
        deleteGitHubRepo(
            owner = owner,
            repoName = repo,
            historyRecordId = record.id
        )
    }

    fun deleteCurrentBuildRepo() {
        val (owner, repo) = GitHubEngine.parseOwnerAndRepo(
            repoUrl = _buildProgress.value.repoHtmlUrl.orEmpty(),
            fallbackOwner = _credentials.value.username,
            fallbackRepo = _config.value.repoName
        )
        deleteGitHubRepo(
            owner = owner,
            repoName = repo,
            onDeleted = {
                _buildProgress.update { state ->
                    state.copy(
                        repoHtmlUrl = null,
                        actionsUrl = null,
                        apkDownloadUrl = null
                    )
                }
            }
        )
    }

    private fun deleteGitHubRepo(
        owner: String,
        repoName: String,
        historyRecordId: String? = null,
        onDeleted: () -> Unit = {}
    ) {
        val token = _credentials.value.token
        _deleteRepoState.value = DeleteRepoState.Deleting
        viewModelScope.launch {
            val result = gitHubEngine.deleteRepository(
                token = token,
                owner = owner,
                repoName = repoName
            )
            result.onSuccess { message ->
                if (historyRecordId != null) {
                    _savedProjects.value = historyRepository.deleteProject(historyRecordId)
                } else {
                    val targetUrl = "https://github.com/$owner/$repoName".lowercase()
                    val matchingIds = _savedProjects.value
                        .filter {
                            it.repoUrl.trimEnd('/').lowercase() == targetUrl ||
                                it.newRepoName.equals(repoName, ignoreCase = true)
                        }
                        .map { it.id }
                    matchingIds.forEach { id ->
                        _savedProjects.value = historyRepository.deleteProject(id)
                    }
                }
                _deleteRepoState.value = DeleteRepoState.Success(message)
                onDeleted()
            }.onFailure { err ->
                _deleteRepoState.value = DeleteRepoState.Error(err.message ?: "Delete failed")
            }
        }
    }

    fun startBuild() {
        val creds = _credentials.value
        val cfg = _config.value
        prefsRepository.saveCredentials(creds)

        val owner = creds.username.trim()
        val repo = cfg.repoName.trim()
        val expectedRepoUrl = if (owner.isNotBlank() && repo.isNotBlank()) "https://github.com/$owner/$repo" else null

        _deleteRepoState.value = DeleteRepoState.Idle
        _jobLogState.value = JobLogState.Idle
        _isShowingBuildProgress.value = true
        _buildProgress.value = BuildProgressState(
            isBuilding = true,
            repoHtmlUrl = expectedRepoUrl,
            steps = BuildPhase.entries.mapIndexed { idx, phase ->
                BuildStepItem(
                    phase = phase,
                    status = if (idx == 0) BuildStepStatus.RUNNING else BuildStepStatus.PENDING
                )
            }
        )

        viewModelScope.launch {
            var currentActivePhase = BuildPhase.CREATING_REPO
            var latestSnapshot: ActiveBuildSnapshot? = null

            val result = runCatching {
                gitHubEngine.runBuildPipeline(
                    credentials = creds,
                    config = cfg,
                    onPhaseUpdate = { phase, detail ->
                        currentActivePhase = phase
                        _buildProgress.update { state ->
                            val updatedSteps = state.steps.map { item ->
                                when {
                                    item.phase.stepNumber < phase.stepNumber ->
                                        item.copy(status = BuildStepStatus.DONE)
                                    item.phase == phase ->
                                        item.copy(status = BuildStepStatus.RUNNING, detail = detail)
                                    else ->
                                        item.copy(status = BuildStepStatus.PENDING)
                                }
                            }
                            state.copy(steps = updatedSteps)
                        }
                    },
                    onCommitReady = { repoHtmlUrl, actionsUrl, commitSha ->
                        val snap = ActiveBuildSnapshot(
                            owner = owner,
                            repoName = repo,
                            repoHtmlUrl = repoHtmlUrl,
                            actionsUrl = actionsUrl,
                            targetCommitSha = commitSha
                        )
                        latestSnapshot = snap
                        activeBuildRepository.save(snap)
                        _pendingBuild.value = snap
                        _buildProgress.update {
                            it.copy(repoHtmlUrl = repoHtmlUrl, actionsUrl = actionsUrl)
                        }
                    },
                    onRunDiscovered = { runId ->
                        latestSnapshot = latestSnapshot?.copy(runId = runId)
                        latestSnapshot?.let { snap ->
                            activeBuildRepository.save(snap)
                            _pendingBuild.value = snap
                        }
                        _buildProgress.update { it.copy(activeRunId = runId) }
                    },
                    onJobsUpdate = { jobs ->
                        _buildProgress.update { it.copy(jobs = jobs) }
                    }
                )
            }

            result.onSuccess { outcome ->
                activeBuildRepository.clear()
                _pendingBuild.value = null
                _savedProjects.value = historyRepository.saveProject(
                    SavedProjectRecord(
                        id = UUID.randomUUID().toString(),
                        appName = cfg.appName.trim(),
                        packageName = cfg.packageName.trim(),
                        newRepoName = cfg.repoName.trim(),
                        primaryColorHex = cfg.primaryColorHex,
                        accentColorHex = cfg.accentColorHex,
                        iconBgColorHex = cfg.iconBgColorHex,
                        iconType = cfg.iconType,
                        iconMonogram = cfg.iconMonogram,
                        iconSymbol = cfg.iconSymbol,
                        iconForegroundHex = cfg.iconForegroundHex,
                        navStyle = cfg.navigationStyle,
                        versionName = cfg.versionName.trim().ifBlank { "1.0.0" },
                        updateDialogTitle = cfg.updateDialogTitle.trim().ifBlank { "Update Available" },
                        enableWebView = cfg.enableWebView,
                        appUrl = cfg.appUrl.trim(),
                        enableUpdater = cfg.enableAutoUpdater,
                        enableForceUpdate = cfg.enableForceUpdate,
                        enableOfflineBanner = cfg.enableOfflineBanner,
                        isPrivateRepo = cfg.isPrivateRepo,
                        apkDownloadUrl = outcome.apkDownloadUrl,
                        repoUrl = outcome.repoHtmlUrl,
                        timestamp = System.currentTimeMillis(),
                        screens = cfg.screens
                    )
                )

                _buildProgress.update { state ->
                    state.copy(
                        isBuilding = false,
                        steps = state.steps.map { it.copy(status = BuildStepStatus.DONE) },
                        repoHtmlUrl = outcome.repoHtmlUrl,
                        actionsUrl = outcome.actionsUrl,
                        apkDownloadUrl = outcome.apkDownloadUrl,
                        errorInfo = null
                    )
                }
            }.onFailure { err ->
                activeBuildRepository.clear()
                _pendingBuild.value = null
                handleBuildFailure(err, currentActivePhase)
            }
        }
    }

    private fun handleBuildFailure(err: Throwable, fallbackPhase: BuildPhase) {
        val errorInfo = if (err is GitHubApiException) {
            err.toBuildErrorInfo()
        } else {
            BuildErrorInfo(
                stageTitle = fallbackPhase.title,
                shortMessage = err.message ?: "Build failed",
                httpStatusCode = null,
                rawResponse = err.stackTraceToString().take(1500)
            )
        }
        val failedStage = if (err is GitHubApiException) err.stage else fallbackPhase

        _buildProgress.update { state ->
            state.copy(
                isBuilding = false,
                steps = state.steps.map { item ->
                    when {
                        item.phase == failedStage ->
                            item.copy(status = BuildStepStatus.FAILED, detail = errorInfo.shortMessage)
                        item.phase.stepNumber < failedStage.stepNumber ->
                            item.copy(status = BuildStepStatus.DONE)
                        else -> item
                    }
                },
                errorInfo = errorInfo
            )
        }
    }

    private fun sanitizePackageSegment(raw: String): String {
        val cleaned = raw.lowercase().replace(Regex("[^a-z0-9]"), "")
        val safe = cleaned.ifBlank { "myapp" }
        return if (safe.first().isDigit()) "app$safe" else safe
    }

    private fun sanitizeRepoSegment(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
        return cleaned.ifBlank { "my-app" }
    }
}
