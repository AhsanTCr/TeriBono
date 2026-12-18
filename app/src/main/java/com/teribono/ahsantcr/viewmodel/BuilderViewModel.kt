package com.teribono.ahsantcr.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.teribono.ahsantcr.data.SecurePrefsRepository
import com.teribono.ahsantcr.github.GitHubEngine
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.BuildPhase
import com.teribono.ahsantcr.model.BuildProgressState
import com.teribono.ahsantcr.model.BuildStepItem
import com.teribono.ahsantcr.model.BuildStepStatus
import com.teribono.ahsantcr.model.GitHubCredentials
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.WizardStep
import com.teribono.ahsantcr.updater.SelfUpdateChecker
import com.teribono.ahsantcr.updater.UpdateInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BuilderViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepository = SecurePrefsRepository(application)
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

    private val _activeInfoTopic = MutableStateFlow<InfoTopic?>(null)
    val activeInfoTopic: StateFlow<InfoTopic?> = _activeInfoTopic.asStateFlow()

    private val _availableUpdate = MutableStateFlow<UpdateInfo?>(null)
    val availableUpdate: StateFlow<UpdateInfo?> = _availableUpdate.asStateFlow()

    private var packageManuallyEdited = false
    private var repoManuallyEdited = false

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
    }

    fun updateAppName(name: String) {
        val cleanPkgSuffix = sanitizePackageSegment(name)
        val cleanRepoSlug = sanitizeRepoSegment(name)
        _config.update { current ->
            current.copy(
                appName = name,
                packageName = if (packageManuallyEdited) current.packageName else "com.app.$cleanPkgSuffix",
                repoName = if (repoManuallyEdited) current.repoName else "$cleanRepoSlug-android"
            )
        }
    }

    fun updatePackageName(pkg: String) {
        packageManuallyEdited = true
        _config.update { it.copy(packageName = pkg.lowercase().replace(" ", "")) }
    }

    fun updateRepoName(repo: String) {
        repoManuallyEdited = true
        _config.update { it.copy(repoName = repo.replace(" ", "-")) }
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

    fun updateNavigationStyle(style: NavigationStyle) {
        _config.update { it.copy(navigationStyle = style) }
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
    }

    fun startBuild() {
        val creds = _credentials.value
        val cfg = _config.value
        prefsRepository.saveCredentials(creds)

        val owner = creds.username.trim()
        val repo = cfg.repoName.trim()
        val expectedRepoUrl = if (owner.isNotBlank() && repo.isNotBlank()) "https://github.com/$owner/$repo" else null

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

            val result = runCatching {
                gitHubEngine.runBuildPipeline(
                    credentials = creds,
                    config = cfg
                ) { phase, detail ->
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
                }
            }

            result.onSuccess { outcome ->
                _buildProgress.update { state ->
                    state.copy(
                        isBuilding = false,
                        steps = state.steps.map { it.copy(status = BuildStepStatus.DONE) },
                        repoHtmlUrl = outcome.repoHtmlUrl,
                        actionsUrl = outcome.actionsUrl,
                        apkDownloadUrl = outcome.apkDownloadUrl,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _buildProgress.update { state ->
                    state.copy(
                        isBuilding = false,
                        steps = state.steps.map { item ->
                            when {
                                item.phase == currentActivePhase ->
                                    item.copy(status = BuildStepStatus.FAILED, detail = err.message ?: "Failed")
                                item.phase.stepNumber < currentActivePhase.stepNumber ->
                                    item.copy(status = BuildStepStatus.DONE)
                                else -> item
                            }
                        },
                        errorMessage = err.message ?: "Build failed"
                    )
                }
            }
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
