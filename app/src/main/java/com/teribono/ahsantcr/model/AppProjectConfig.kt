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
    val templateRepo: String = "Master-Android-Template",
    val keystoreBase64: String = "",
    val storePassword: String = "",
    val keyPassword: String = "",
    val keyAlias: String = ""
) {
    val hasRequiredFields: Boolean
        get() = token.isNotBlank() && username.isNotBlank() && templateRepo.isNotBlank()

    val hasReleaseSigning: Boolean
        get() = keystoreBase64.isNotBlank() &&
            storePassword.isNotBlank() &&
            keyPassword.isNotBlank() &&
            keyAlias.isNotBlank()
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
    CREATING_REPO(1, "Creating Repo"),
    SETTING_SECRETS(2, "Setting Secrets"),
    PUSHING_CODE(3, "Pushing Code"),
    COMPILING_APK(4, "Compiling APK")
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

data class BuildProgressState(
    val isBuilding: Boolean = false,
    val steps: List<BuildStepItem> = BuildPhase.entries.map { BuildStepItem(it) },
    val repoHtmlUrl: String? = null,
    val actionsUrl: String? = null,
    val apkDownloadUrl: String? = null,
    val errorMessage: String? = null
) {
    val isComplete: Boolean
        get() = steps.all { it.status == BuildStepStatus.DONE }

    val hasFailed: Boolean
        get() = errorMessage != null || steps.any { it.status == BuildStepStatus.FAILED }
}

enum class InfoTopic(val title: String, val message: String) {
    GITHUB_TOKEN(
        title = "GitHub Token",
        message = "Personal Access Token (classic with 'repo' + 'workflow' scopes, or fine-grained with Repository & Actions write access). Stored encrypted on this device."
    ),
    TEMPLATE_REPO(
        title = "Template Repo",
        message = "Source GitHub template repository used to generate your new app project."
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
