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

enum class UiSkin(val label: String, val description: String) {
    SOFT_ELEVATED("Soft Elevated", "Subtle elevation and soft rounded cards."),
    CLEAN_FLAT("Clean Flat", "Crisp flat surfaces with thin 1dp borders."),
    GLASS_MODERN("Glass Modern", "Translucent pastel-tinted glass panels."),
    BOLD_CONTRAST("Bold Contrast", "High-contrast outlines and punchy accents.")
}

enum class HeaderStyle(val label: String) {
    COMPACT_LOGO("Compact Logo"),
    HERO_GREETING("Hero Greeting"),
    CENTER_MINIMAL("Center Minimal")
}

enum class FontStyle(val label: String) {
    MODERN_SANS("Modern Sans"),
    EDITORIAL_SERIF("Editorial Serif"),
    TECH_MONO("Tech Mono")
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
    CODE("Code"),
    ROCKET("Rocket"),
    FLAME("Flame")
}

enum class GestureSide(val label: String) {
    LEFT("Left"),
    RIGHT("Right"),
    NONE("None")
}

enum class CurrencySymbol(val symbol: String) {
    RS("Rs"),
    USD("$"),
    EUR("€"),
    SAR("SAR"),
    AED("AED");

    companion object {
        fun fromStored(raw: String): CurrencySymbol =
            entries.firstOrNull { it.symbol == raw || it.name.equals(raw, ignoreCase = true) } ?: USD
    }
}

enum class AppModeCategory(val title: String) {
    WEB_DOCS("Web & Docs"),
    MEDIA_GALLERY("Media & Gallery"),
    SOCIAL_STUDY("Social & Study"),
    UTILITIES_VAULT("Utilities & Vault"),
    LIFESTYLE_STORE("Lifestyle & Store")
}

enum class AppMode(
    val label: String,
    val category: AppModeCategory,
    val description: String,
    val supportsRemoteData: Boolean = false
) {
    // Web & Docs
    WEBVIEW(
        label = "WebView",
        category = AppModeCategory.WEB_DOCS,
        description = "Wraps any HTTPS website with optional ad blocking, pull-to-refresh, and browser controls."
    ),
    NEWS_BLOG(
        label = "News & Blog",
        category = AppModeCategory.WEB_DOCS,
        description = "Editorial article reader powered by an optional RSS/JSON feed or starter posts.",
        supportsRemoteData = true
    ),
    PDF_READER(
        label = "PDF Reader",
        category = AppModeCategory.WEB_DOCS,
        description = "Clean on-device document browser and page viewer for PDF files."
    ),
    DOCUMENT_SCANNER(
        label = "Doc Scanner",
        category = AppModeCategory.WEB_DOCS,
        description = "Capture receipts, IDs, and pages with instant crop and PDF export."
    ),

    // Media & Gallery
    VIDEO_PLAYER(
        label = "Video Player",
        category = AppModeCategory.MEDIA_GALLERY,
        description = "Gesture-enabled player with brightness/volume swipes, double-tap seek, and speed control.",
        supportsRemoteData = true
    ),
    AUDIO_PLAYER(
        label = "Audio Player",
        category = AppModeCategory.MEDIA_GALLERY,
        description = "Minimalist audio/podcast player with playlist queue and remote JSON support.",
        supportsRemoteData = true
    ),
    GALLERY(
        label = "Gallery",
        category = AppModeCategory.MEDIA_GALLERY,
        description = "Adaptive photo grid with optional remote feed and user-added images.",
        supportsRemoteData = true
    ),

    // Social & Study
    QUOTES(
        label = "Quotes",
        category = AppModeCategory.SOCIAL_STUDY,
        description = "Shareable quote cards with grid/list layouts and optional user submissions.",
        supportsRemoteData = true
    ),
    QUIZ(
        label = "Quiz",
        category = AppModeCategory.SOCIAL_STUDY,
        description = "Timed trivia and practice quiz engine with haptics, scoring, and remote question packs.",
        supportsRemoteData = true
    ),
    FLASHCARDS_STUDY(
        label = "Flashcards",
        category = AppModeCategory.SOCIAL_STUDY,
        description = "Flip-card study deck with optional countdown timer, haptics, and custom JSON decks.",
        supportsRemoteData = true
    ),

    // Utilities & Vault
    EXPENSE_TRACKER(
        label = "Expenses",
        category = AppModeCategory.UTILITIES_VAULT,
        description = "Lightweight income & expense ledger with category totals and custom currency."
    ),
    QR_SCANNER(
        label = "QR Scanner",
        category = AppModeCategory.UTILITIES_VAULT,
        description = "Fast QR & barcode reader with history log and instant copy/open actions."
    ),
    CALCULATOR_SUITE(
        label = "Calculator",
        category = AppModeCategory.UTILITIES_VAULT,
        description = "Multi-tool calculator suite including tip, loan, discount, and currency helpers."
    ),
    PASSWORD_VAULT(
        label = "Pass Vault",
        category = AppModeCategory.UTILITIES_VAULT,
        description = "Private encrypted credentials organizer with password generator and copy actions."
    ),

    // Lifestyle & Store
    ISLAMIC_TOOLKIT(
        label = "Islamic Kit",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Essential daily toolkit with prayer schedule, tasbeeh counter, and duas."
    ),
    RECIPE_BOOK(
        label = "Recipes",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Step-by-step recipe cards with ingredients, timers, and optional remote JSON feed.",
        supportsRemoteData = true
    ),
    HABIT_FITNESS(
        label = "Habits",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Daily habit streaks, workout check-ins, and clean progress rings."
    ),
    EVENT_COUNTDOWN(
        label = "Countdown",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Milestone and event timers with live day/hour/minute cards."
    ),
    CATALOG_STORE(
        label = "Catalog",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Product showcase grid with currency pricing and direct WhatsApp ordering.",
        supportsRemoteData = true
    ),
    DASHBOARD(
        label = "Dashboard",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Versatile starter hub with summary tiles, quick actions, and optional JSON data feed.",
        supportsRemoteData = true
    )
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
        get() = token.isNotBlank() && templateRepo.isNotBlank()

    val hasReleaseSigning: Boolean
        get() = keystoreBase64.isNotBlank() && storePassword.isNotBlank()

    companion object {
        const val DEFAULT_TEMPLATE_OWNER = "ahsantcr"
        const val DEFAULT_TEMPLATE_REPO = "ahsantcr/SupinoRatcher"
        const val DEFAULT_STORE_PASSWORD = "app123456"
        const val DEFAULT_KEY_ALIAS = "releasekey"
    }
}

data class AppProjectConfig(
    // Identity & White-Label
    val appName: String = "PulseNotes",
    val packageName: String = "com.app.pulsenotes",
    val repoName: String = "pulsenotes-android",
    val versionName: String = "1.0.0",
    val isPrivateRepo: Boolean = false,
    val brandTagline: String = "",
    val developerName: String = "",
    val contactEmail: String = "",
    val socialUrl: String = "",
    val privacyUrl: String = "",

    // Visual Skin, Typography & Icon
    val uiSkin: UiSkin = UiSkin.SOFT_ELEVATED,
    val headerStyle: HeaderStyle = HeaderStyle.COMPACT_LOGO,
    val fontStyle: FontStyle = FontStyle.MODERN_SANS,
    val primaryColorHex: String = "#4F46E5",
    val accentColorHex: String = "#0EA5E9",
    val iconBgColorHex: String = "#EEF2FF",
    val iconForegroundHex: String = "#4F46E5",
    val iconType: IconType = IconType.MONOGRAM,
    val iconMonogram: String = "PN",
    val iconSymbol: IconSymbol = IconSymbol.BOLT,
    val navigationStyle: NavigationStyle = NavigationStyle.BOTTOM_BAR,
    val customHomeTab: String = "Home",
    val customExtraTab: String = "Explore",
    val customSettingsTab: String = "Settings",

    // App Mode & Deep Customization
    val appMode: AppMode = AppMode.DASHBOARD,
    val appUrl: String = "",
    val appDataUrl: String = "",
    val whatsappNumber: String = "",
    val initialItemsJson: String = "",
    val brightnessGestureSide: GestureSide = GestureSide.LEFT,
    val volumeGestureSide: GestureSide = GestureSide.RIGHT,
    val doubleTapSeekSec: Int = 10,
    val enableSpeedControl: Boolean = true,
    val enableAdBlocker: Boolean = true,
    val enablePullRefresh: Boolean = true,
    val showWebControls: Boolean = true,
    val gridColumns: Int = 2,
    val cardCornerDp: Int = 16,
    val showSearchBar: Boolean = true,
    val allowUserAddItems: Boolean = true,
    val quizTimerSeconds: Int = 20,
    val enableHapticsSound: Boolean = true,
    val currencySymbol: CurrencySymbol = CurrencySymbol.USD,

    // System & Ecosystem Modules
    val enableOnboarding: Boolean = true,
    val enableAutoUpdater: Boolean = true,
    val enableForceUpdate: Boolean = false,
    val updateDialogTitle: String = "Update Available",
    val enableOfflineBanner: Boolean = true,
    val remoteConfigUrl: String = ""
) {
    val isIdentityValid: Boolean
        get() = appName.isNotBlank() &&
            packageName.matches(Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")) &&
            repoName.matches(Regex("^[a-zA-Z0-9._-]+$"))

    val enableWebView: Boolean
        get() = appMode == AppMode.WEBVIEW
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
    val config: AppProjectConfig,
    val apkDownloadUrl: String,
    val repoUrl: String,
    val timestamp: Long
) {
    val appName: String get() = config.appName
    val packageName: String get() = config.packageName
    val newRepoName: String get() = config.repoName
    val primaryColorHex: String get() = config.primaryColorHex
}

data class InfoDialogContent(
    val title: String,
    val message: String
)

enum class InfoTopic(val title: String, val message: String) {
    GITHUB_TOKEN(
        title = "GitHub Token",
        message = "Go to GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic). Check 'repo' and 'workflow' (plus 'delete_repo' to delete repos in-app), copy the ghp_... value, and paste it here."
    ),
    TEMPLATE_REPO(
        title = "Template Repo",
        message = "Public master template in owner/repo format (default: ahsantcr/SupinoRatcher). Your target GitHub username is auto-detected from your token."
    ),
    RELEASE_SIGNING(
        title = "Release Signing",
        message = "Optional PKCS12 keystore secrets uploaded to GitHub Actions for production APK signing. Leave empty to let CI auto-generate a private keystore."
    ),
    PACKAGE_NAME(
        title = "Package Name",
        message = "Unique Android applicationId (e.g., com.app.myapp). Lowercase letters, numbers, and dots only."
    ),
    BRAND_TAGLINE(
        title = "Tagline",
        message = "Short subtitle shown in the app header, onboarding, and About screen."
    ),
    DEVELOPER_NAME(
        title = "Developer Name",
        message = "Publisher or studio name displayed on the app's About and privacy screens."
    ),
    CONTACT_EMAIL(
        title = "Support Email",
        message = "Email address linked from the generated app's Support / Contact action."
    ),
    SOCIAL_URL(
        title = "Website / Social",
        message = "Optional brand homepage or social link opened from the generated app."
    ),
    PRIVACY_URL(
        title = "Privacy Policy",
        message = "Optional HTTPS link to your privacy policy for store compliance and Settings."
    ),
    ICON_STUDIO(
        title = "Launcher Icon",
        message = "Generates a crisp 432×432 adaptive foreground PNG from your monogram or chosen symbol and replaces conflicting XML drawables in your repo."
    ),
    UI_SKIN(
        title = "UI Skin",
        message = "Controls card depth, borders, and surface contrast across the generated app (Soft Elevated, Clean Flat, Glass Modern, or Bold Contrast)."
    ),
    HEADER_STYLE(
        title = "Header Style",
        message = "Sets the top app bar layout: compact icon + title, tall hero greeting with tagline, or centered minimalist title."
    ),
    FONT_STYLE(
        title = "Font Style",
        message = "Applies Modern Sans, Editorial Serif, or Tech Mono typography across titles and UI text."
    ),
    CUSTOM_TABS(
        title = "Bottom Tabs",
        message = "Rename the three bottom navigation labels injected as {{CUSTOM_HOME_TAB}}, {{CUSTOM_EXTRA_TAB}}, and {{CUSTOM_SETTINGS_TAB}}."
    ),
    APP_URL(
        title = "Website URL",
        message = "HTTPS website loaded when the app runs in WEBVIEW mode."
    ),
    REMOTE_DATA_URL(
        title = "Remote Feed URL",
        message = "Optional HTTPS JSON or RSS URL fetched dynamically by data-capable modes (quotes, quiz, catalog, news, video, audio, gallery, recipes, flashcards, dashboard)."
    ),
    STARTER_ITEMS_JSON(
        title = "Starter Items JSON",
        message = "Optional bundled JSON array so the generated app displays content immediately offline before any remote sync."
    ),
    WHATSAPP_NUMBER(
        title = "WhatsApp Number",
        message = "International number with country code (digits only, e.g. 923001234567) for direct catalog order links."
    ),
    VIDEO_GESTURES(
        title = "Player Gestures",
        message = "Choose which side controls vertical brightness and volume swipes, double-tap seek seconds, and playback speed toggle."
    ),
    QUIZ_CONTROLS(
        title = "Quiz & Study",
        message = "Configure per-question countdown timer (0 disables timer) and optional sound/haptic feedback."
    ),
    GRID_COLUMNS(
        title = "Grid Columns",
        message = "Number of columns (1, 2, or 3) used in gallery, quotes, and catalog grids."
    ),
    CARD_RADIUS(
        title = "Card Radius",
        message = "Corner roundness (8dp sharp, 16dp balanced, 24dp pill-soft) applied across cards in the generated app."
    ),
    ONBOARDING(
        title = "3-Page Onboarding",
        message = "Shows a sleek 3-slide welcome walkthrough on first launch before entering the main screen."
    ),
    AUTO_UPDATER(
        title = "Auto-Updater",
        message = "Checks your app's GitHub Releases on launch and prompts users to download newer APK versions."
    ),
    OFFLINE_BANNER(
        title = "Offline Banner",
        message = "Displays a compact status pill whenever the device loses internet connectivity."
    ),
    REMOTE_CONFIG_URL(
        title = "Remote Notice URL",
        message = "Optional HTTPS JSON endpoint for remote announcements, banners, or maintenance notices."
    );

    fun toDialogContent(): InfoDialogContent = InfoDialogContent(title = title, message = message)
}
