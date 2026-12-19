package com.teribono.ahsantcr.model

enum class WizardStep(val index: Int, val shortTitle: String) {
    GITHUB_SETUP(0, "GitHub"),
    IDENTITY(1, "Identity"),
    THEME_STUDIO(2, "Theme"),
    SCREENS_STUDIO(3, "Screens"),
    MODULES_BUILD(4, "Build")
}

enum class NavigationStyle(val label: String) {
    BOTTOM_BAR("Bottom Bar"),
    SINGLE_SCREEN("Single Screen")
}

enum class IconType(val label: String) {
    MONOGRAM("Monogram"),
    SYMBOL("Symbol")
}

enum class IconSymbol(val label: String) {
    BOLT("Bolt"),
    STAR("Star"),
    HEART("Heart"),
    WALLET("Wallet"),
    COMPASS("Compass"),
    NOTES("Notes"),
    SHIELD("Shield"),
    CODE("Code")
}

enum class ScreenIcon(val label: String, val materialRef: String) {
    HOME("Home", "Icons.Rounded.Home"),
    EXPLORE("Explore", "Icons.Rounded.Explore"),
    WEB("Web", "Icons.Rounded.Language"),
    VIDEO("Video", "Icons.Rounded.PlayCircle"),
    NOTES("Notes", "Icons.Rounded.Description"),
    STAR("Star", "Icons.Rounded.Star"),
    FAVORITE("Favorite", "Icons.Rounded.Favorite"),
    SHOPPING_BAG("Bag", "Icons.Rounded.ShoppingBag"),
    PERSON("Profile", "Icons.Rounded.Person"),
    INFO("Info", "Icons.Rounded.Info"),
    DASHBOARD("Board", "Icons.Rounded.Dashboard"),
    SETTINGS("Settings", "Icons.Rounded.Settings")
}

enum class ScreenType(val label: String) {
    DASHBOARD("Dashboard"),
    WEBVIEW("WebView"),
    NOTES_TODO("Notes/Todo"),
    CARDS_FEED("Cards Feed"),
    SETTINGS("Settings")
}

data class CustomScreenConfig(
    val id: String,
    val name: String,
    val icon: ScreenIcon = ScreenIcon.HOME,
    val type: ScreenType = ScreenType.DASHBOARD,
    val webUrl: String = ""
) {
    companion object {
        const val MAX_SCREENS = 5

        fun defaultScreens(): List<CustomScreenConfig> = listOf(
            CustomScreenConfig(
                id = "screen_home",
                name = "Home",
                icon = ScreenIcon.HOME,
                type = ScreenType.DASHBOARD
            ),
            CustomScreenConfig(
                id = "screen_settings",
                name = "Settings",
                icon = ScreenIcon.SETTINGS,
                type = ScreenType.SETTINGS
            )
        )
    }
}

data class GitHubCredentials(
    val token: String = "",
    val username: String = "",
    val templateRepo: String = DEFAULT_TEMPLATE_REPO,
    val keystoreBase64: String = "",
    val storePassword: String = DEFAULT_STORE_PASSWORD,
    val keyPassword: String = DEFAULT_STORE_PASSWORD,
    val keyAlias: String = DEFAULT_KEY_ALIAS
) {
    val hasRequiredFields: Boolean
        get() = token.isNotBlank() && username.isNotBlank() && templateRepo.isNotBlank()

    val hasReleaseSigning: Boolean
        get() = keystoreBase64.isNotBlank() && storePassword.isNotBlank()

    companion object {
        const val DEFAULT_TEMPLATE_REPO = "ahsantcr/SupinoRatcher"
        const val DEFAULT_STORE_PASSWORD = "app123456"
        const val DEFAULT_KEY_ALIAS = "releasekey"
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
    val iconType: IconType = IconType.MONOGRAM,
    val iconMonogram: String = "PN",
    val iconSymbol: IconSymbol = IconSymbol.BOLT,
    val iconForegroundHex: String = "#4F46E5",
    val navigationStyle: NavigationStyle = NavigationStyle.BOTTOM_BAR,
    val versionName: String = "1.0.0",
    val updateDialogTitle: String = "Update Available",
    val enableWebView: Boolean = false,
    val appUrl: String = "",
    val enableAutoUpdater: Boolean = true,
    val enableForceUpdate: Boolean = false,
    val enableOfflineBanner: Boolean = true,
    val screens: List<CustomScreenConfig> = CustomScreenConfig.defaultScreens()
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

data class ActionsJobStep(
    val name: String,
    val status: String,
    val conclusion: String
)

data class ActionsJobInfo(
    val jobId: Long,
    val name: String,
    val status: String,
    val conclusion: String,
    val steps: List<ActionsJobStep> = emptyList()
)

sealed interface JobLogState {
    data object Idle : JobLogState
    data class Loading(val jobName: String) : JobLogState
    data class Loaded(val jobName: String, val text: String) : JobLogState
    data class Error(val jobName: String, val message: String) : JobLogState
}

data class ActiveBuildSnapshot(
    val owner: String,
    val repoName: String,
    val repoHtmlUrl: String,
    val actionsUrl: String,
    val targetCommitSha: String,
    val runId: Long? = null,
    val startedAt: Long = System.currentTimeMillis()
)

data class BuildProgressState(
    val isBuilding: Boolean = false,
    val steps: List<BuildStepItem> = BuildPhase.entries.map { BuildStepItem(it) },
    val jobs: List<ActionsJobInfo> = emptyList(),
    val activeRunId: Long? = null,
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

sealed interface RepoAvailabilityState {
    data object Idle : RepoAvailabilityState
    data object Checking : RepoAvailabilityState
    data class Available(val message: String) : RepoAvailabilityState
    data class Taken(val message: String) : RepoAvailabilityState
    data class Error(val message: String) : RepoAvailabilityState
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
    val iconType: IconType = IconType.MONOGRAM,
    val iconMonogram: String = "APP",
    val iconSymbol: IconSymbol = IconSymbol.BOLT,
    val iconForegroundHex: String = "#4F46E5",
    val navStyle: NavigationStyle,
    val versionName: String = "1.0.0",
    val updateDialogTitle: String = "Update Available",
    val enableWebView: Boolean = false,
    val appUrl: String = "",
    val enableUpdater: Boolean,
    val enableForceUpdate: Boolean,
    val enableOfflineBanner: Boolean,
    val isPrivateRepo: Boolean,
    val apkDownloadUrl: String,
    val repoUrl: String,
    val timestamp: Long,
    val screens: List<CustomScreenConfig> = CustomScreenConfig.defaultScreens()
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
    ICON_STUDIO(
        title = "Launcher Icon",
        message = "Generates a crisp 432×432 adaptive foreground PNG from your monogram or chosen symbol and commits it directly to your new repository."
    ),
    SCREENS_STUDIO(
        title = "Screens Studio",
        message = "Design up to 5 app screens with custom names, Material Rounded icons, and starter layouts. Generated Kotlin navigation code is injected into {{CUSTOM_SCREENS_CODE}} inside AppNavigation.kt."
    ),
    APP_URL(
        title = "WebView URL",
        message = "Optional HTTPS URL injected as {{APP_URL}} and {{ENABLE_WEBVIEW}} so your template can launch as a clean WebView wrapper."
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
