package com.teribono.ahsantcr.model

enum class WizardStep(val index: Int, val shortTitle: String) {
    GITHUB_SETUP(0, "GitHub"),
    IDENTITY(1, "Identity"),
    THEME_STUDIO(2, "Theme"),
    MODULES_BUILD(3, "Build")
}

enum class NavigationStyle(val label: String) {
    BOTTOM_BAR("Bottom Bar"),
    SINGLE_SCREEN("Single Screen")
}

data class GitHubCredentials(
    val token: String = "",
    val username: String = "",
    val templateRepo: String = DEFAULT_TEMPLATE_REPO,
    val keystoreBase64: String = "",
    val storePassword: String = "",
    val keyPassword: String = "",
    val keyAlias: String = "releasekey"
) {
    val hasRequiredFields: Boolean
        get() = token.isNotBlank() && username.isNotBlank() && templateRepo.isNotBlank()

    val hasReleaseSigning: Boolean
        get() = keystoreBase64.isNotBlank() && storePassword.isNotBlank()

    companion object {
        const val DEFAULT_TEMPLATE_REPO = "ahsantcr/SupinoRatcher"
    }
}

data class AppProjectConfig(
    val appName: String = "PulseNotes",
    val packageName: String = "com.app.pulsenotes",
    val repoName: String = "pulsenotes-android",
    val isPrivateRepo: Boolean = false,
    val primaryColorHex: String = "#4F46E5",
    val accentColorHex: String = "#0EA5E9",
    val iconBgColorHex: String = "#EEF2FF",
    val navigationStyle: NavigationStyle = NavigationStyle.BOTTOM_BAR,
    val enableAutoUpdater: Boolean = true,
    val enableForceUpdate: Boolean = false,
    val enableOfflineBanner: Boolean = true
) {
    val isIdentityValid: Boolean
        get() = appName.isNotBlank() &&
            packageName.matches(Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")) &&
            repoName.matches(Regex("^[a-zA-Z0-9._-]+$"))
}

enum class BuildPhase(val stepNumber: Int, val title: String) {
    CREATING_REPO(1, "Generate Repo"),
    SETTING_SECRETS(2, "Set Secrets"),
    PUSHING_CODE(3, "Single Commit"),
    COMPILING_APK(4, "Actions Build")
}

enum class BuildStepStatus {
    PENDING,
    RUNNING,
    DONE,
    FAILED
}

data class BuildStepItem(
    val phase: BuildPhase,
    val status: BuildStepStatus = BuildStepStatus.PENDING,
    val detail: String = ""
)

data class BuildErrorInfo(
    val stageTitle: String,
    val shortMessage: String,
    val httpStatusCode: Int? = null,
    val rawResponse: String = ""
)

data class BuildProgressState(
    val isBuilding: Boolean = false,
    val steps: List<BuildStepItem> = BuildPhase.entries.map { BuildStepItem(it) },
    val repoHtmlUrl: String? = null,
    val actionsUrl: String? = null,
    val apkDownloadUrl: String? = null,
    val errorInfo: BuildErrorInfo? = null
) {
    val isComplete: Boolean
        get() = steps.all { it.status == BuildStepStatus.DONE }

    val hasFailed: Boolean
        get() = errorInfo != null || steps.any { it.status == BuildStepStatus.FAILED }
}

sealed interface ConnectionCheckState {
    data object Idle : ConnectionCheckState
    data object Checking : ConnectionCheckState
    data class Success(val message: String) : ConnectionCheckState
    data class Error(val message: String) : ConnectionCheckState
}

sealed interface KeystoreGenState {
    data object Idle : KeystoreGenState
    data object Generating : KeystoreGenState
    data class Success(val message: String) : KeystoreGenState
    data class Error(val message: String) : KeystoreGenState
}

sealed interface DeleteRepoState {
    data object Idle : DeleteRepoState
    data object Deleting : DeleteRepoState
    data class Success(val message: String) : DeleteRepoState
    data class Error(val message: String) : DeleteRepoState
}

data class SavedProjectRecord(
    val id: String,
    val appName: String,
    val packageName: String,
    val newRepoName: String,
    val primaryColorHex: String,
    val accentColorHex: String,
    val iconBgColorHex: String,
    val navStyle: NavigationStyle,
    val enableUpdater: Boolean,
    val enableForceUpdate: Boolean,
    val enableOfflineBanner: Boolean,
    val isPrivateRepo: Boolean,
    val apkDownloadUrl: String,
    val repoUrl: String,
    val timestamp: Long
)

enum class InfoTopic(val title: String, val message: String) {
    GITHUB_TOKEN(
        title = "GitHub Token",
        message = "Go to GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic) → Generate new token. Check 'repo' and 'workflow' (plus 'delete_repo' to delete repos in-app), copy the ghp_... value, and paste it here."
    ),
    TEMPLATE_REPO(
        title = "Template Repo",
        message = "Source GitHub template repository (default: ahsantcr/SupinoRatcher) used to generate your new app project."
    ),
    RELEASE_SIGNING(
        title = "Release Signing",
        message = "Optional keystore secrets uploaded to GitHub Actions so your release APKs are signed with your production key. Leave empty to sign with a debug key."
    ),
    PACKAGE_NAME(
        title = "Package Name",
        message = "Unique Android applicationId (e.g., com.app.myapp). Lowercase letters, numbers, and dots only."
    ),
    AUTO_UPDATER(
        title = "Auto-Updater",
        message = "Checks your app's GitHub Releases on launch and prompts users to download newer APK versions."
    ),
    OFFLINE_BANNER(
        title = "Offline Banner",
        message = "Displays a compact status pill whenever the device loses internet connectivity."
    )
}
