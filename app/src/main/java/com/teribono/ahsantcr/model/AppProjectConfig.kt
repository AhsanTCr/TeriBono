package com.teribono.ahsantcr.model

enum class WizardStep(val index: Int, val shortTitle: String) {
    GITHUB_SETUP(0, "GitHub"),
    IDENTITY(1, "Identity"),
    STUDIO(2, "Studio"),
    BUILD(3, "Build")
}

enum class StudioEditorTab(val label: String) {
    DESIGN("Design"),
    LAYOUT("Layout & Blocks"),
    CONTENT("Content"),
    MODE_STUDIO("Mode Studio"),
    WIDGETS_RULES("Widgets & Rules"),
    SECURITY("Security & Cloud")
}

enum class ThemePreset(
    val label: String,
    val primaryHex: String,
    val accentHex: String,
    val iconBgHex: String,
    val iconFgHex: String
) {
    CUSTOM("Custom", "#4F46E5", "#0EA5E9", "#EEF2FF", "#4F46E5"),
    MIDNIGHT_GOLD("Midnight Gold", "#1E293B", "#F59E0B", "#FEF3C7", "#1E293B"),
    EMERALD_NOOR("Emerald Noor", "#059669", "#14B8A6", "#ECFDF5", "#059669"),
    ROYAL_INDIGO("Royal Indigo", "#4F46E5", "#8B5CF6", "#EEF2FF", "#4F46E5"),
    SUNSET_CORAL("Sunset Coral", "#E11D48", "#F97316", "#FFE4E6", "#E11D48"),
    NORDIC_SLATE("Nordic Slate", "#334155", "#0EA5E9", "#F1F5F9", "#334155"),
    CYBER_NEON("Cyber Neon", "#7C3AED", "#06B6D4", "#F3E8FF", "#7C3AED"),
    DESERT_SAND("Desert Sand", "#B45309", "#D97706", "#FEF3C7", "#92400E")
}

enum class AppLanguage(val code: String, val label: String, val isRtl: Boolean) {
    EN("EN", "English", false),
    UR("UR", "Urdu", true),
    AR("AR", "Arabic", true),
    HI("HI", "Hindi", false);

    companion object {
        fun fromCode(raw: String): AppLanguage =
            entries.firstOrNull { it.code.equals(raw.trim(), ignoreCase = true) } ?: EN
    }
}

enum class NavigationStyle(val label: String) {
    FLOATING_PILL("Floating Pill"),
    BOTTOM_BAR("Bottom Bar"),
    SIDE_DRAWER("Side Drawer"),
    SINGLE_SCREEN("Single Screen")
}

enum class PageTransition(val label: String) {
    FADE_SCALE("Fade Scale"),
    SLIDE_HORIZONTAL("Slide"),
    INSTANT("Instant")
}

enum class ListLayoutMode(val label: String, val columns: Int) {
    LIST("List", 1),
    GRID_2("2-Col Grid", 2),
    GRID_3("3-Col Grid", 3),
    CAROUSEL("Carousel", 1)
}

enum class ButtonStyle(val label: String) {
    PILL("Pill"),
    ROUNDED("Rounded"),
    SHARP("Sharp")
}

enum class ContentDensity(val label: String) {
    COMPACT("Compact"),
    COMFORTABLE("Comfortable"),
    SPACIOUS("Spacious")
}

enum class HomeBlockType(val label: String) {
    BANNER("Banner"),
    QUICK_ACTIONS("Quick Actions"),
    SEARCH("Search Bar"),
    CATEGORIES("Categories"),
    FEATURED_CAROUSEL("Featured"),
    MAIN_CONTENT("Main Content"),
    PROMO_BANNER("Promo Banner");

    companion object {
        val DEFAULT_ORDER: List<HomeBlockType> = entries.toList()
    }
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
            entries.firstOrNull { it.symbol == raw || it.name.equals(raw, ignoreCase = true) } ?: RS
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
    WEBVIEW(
        label = "WebView",
        category = AppModeCategory.WEB_DOCS,
        description = "Wraps any HTTPS website with optional ad blocking, dark filter, desktop mode, custom JS, and browser controls."
    ),
    NEWS_BLOG(
        label = "News & Blog",
        category = AppModeCategory.WEB_DOCS,
        description = "Editorial article reader powered by RSS/JSON feed, article TTS, and starter posts.",
        supportsRemoteData = true
    ),
    PDF_READER(
        label = "PDF Reader",
        category = AppModeCategory.WEB_DOCS,
        description = "Clean document browser and viewer with scroll/page modes and night reading filter."
    ),
    DOCUMENT_SCANNER(
        label = "Doc Scanner",
        category = AppModeCategory.WEB_DOCS,
        description = "Capture receipts, IDs, and pages with B&W/Magic filters and custom PDF footer export."
    ),
    VIDEO_PLAYER(
        label = "Video Player",
        category = AppModeCategory.MEDIA_GALLERY,
        description = "Gesture-enabled player with reels/feed layouts, pinch zoom, screen lock, speed control, and autoplay.",
        supportsRemoteData = true
    ),
    AUDIO_PLAYER(
        label = "Audio Player",
        category = AppModeCategory.MEDIA_GALLERY,
        description = "Minimalist audio/podcast player with vinyl/waveform visualizers, shuffle, repeat, and remote JSON feed.",
        supportsRemoteData = true
    ),
    GALLERY(
        label = "Gallery",
        category = AppModeCategory.MEDIA_GALLERY,
        description = "Adaptive photo gallery with wallpaper/download permissions and optional image watermark.",
        supportsRemoteData = true
    ),
    QUOTES(
        label = "Quotes",
        category = AppModeCategory.SOCIAL_STUDY,
        description = "Shareable quote cards with Save-as-Image, TTS read-aloud, and grid/list layouts.",
        supportsRemoteData = true
    ),
    QUIZ(
        label = "Quiz",
        category = AppModeCategory.SOCIAL_STUDY,
        description = "Timed trivia and exam engine with lives, option shuffle, passing score, and explanations.",
        supportsRemoteData = true
    ),
    FLASHCARDS_STUDY(
        label = "Flashcards",
        category = AppModeCategory.SOCIAL_STUDY,
        description = "Flip-card study deck with TTS pronunciation, auto-flip timer, and custom JSON decks.",
        supportsRemoteData = true
    ),
    EXPENSE_TRACKER(
        label = "Expenses",
        category = AppModeCategory.UTILITIES_VAULT,
        description = "Budget & expense ledger with monthly limit alerts, chart styles, and custom currency."
    ),
    QR_SCANNER(
        label = "QR Scanner",
        category = AppModeCategory.UTILITIES_VAULT,
        description = "Fast QR & barcode reader/generator with custom dot styles, colors, and instant copy."
    ),
    CALCULATOR_SUITE(
        label = "Calculator",
        category = AppModeCategory.UTILITIES_VAULT,
        description = "Multi-tool calculator suite including standard, tip, loan, discount, and unit tabs."
    ),
    PASSWORD_VAULT(
        label = "Pass Vault",
        category = AppModeCategory.UTILITIES_VAULT,
        description = "Private encrypted vault with configurable PIN length, auto-lock timer, and password generator."
    ),
    ISLAMIC_TOOLKIT(
        label = "Islamic Kit",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Daily toolkit with prayer times, tasbeeh counter, Qibla compass, Azkar, and Hijri banner."
    ),
    RECIPE_BOOK(
        label = "Recipes",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Step-by-step recipe cards with servings scaler, voice steps, and optional JSON feed.",
        supportsRemoteData = true
    ),
    HABIT_FITNESS(
        label = "Habits",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Daily habit streaks, hydration glass tracker, workout/rest timers, and celebrations."
    ),
    EVENT_COUNTDOWN(
        label = "Countdown",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Milestone and event timers with style options and live second ticks."
    ),
    CATALOG_STORE(
        label = "Catalog",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Product showcase with delivery fees, free delivery threshold, discounts, and WhatsApp checkout.",
        supportsRemoteData = true
    ),
    DASHBOARD(
        label = "Dashboard",
        category = AppModeCategory.LIFESTYLE_STORE,
        description = "Versatile starter hub with pinned mini-widgets, live polls, quick actions, and JSON data feed.",
        supportsRemoteData = true
    )
}

data class QuickActionItem(
    val label: String,
    val iconName: String = "link",
    val url: String = ""
)

data class ScreenTabConfig(
    val title: String,
    val iconName: String = "explore",
    val mode: AppMode = AppMode.DASHBOARD,
    val url: String = "",
    val dataUrl: String = ""
)

data class UniversalItemConfig(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val category: String = "",
    val body: String = "",
    val imageUrl: String = "",
    val badge: String = "",
    val price: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = ""
)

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

object ModeExtraKeys {
    const val APP_LANGUAGE = "app_language"
    const val TAP_ANIMATION = "tap_animation"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val WELCOME_POPUP_TITLE = "welcome_popup_title"
    const val WELCOME_POPUP_BODY = "welcome_popup_body"
    const val WELCOME_POPUP_COUPON = "welcome_popup_coupon"
    const val CUSTOM_FORM_FIELDS = "custom_form_fields"
    const val VIDEO_LAYOUT = "video_layout"
    const val VIDEO_SWIPE_SEEK = "video_swipe_seek"
    const val VIDEO_PINCH_ZOOM = "video_pinch_zoom"
    const val VIDEO_LOCK_BUTTON = "video_lock_button"
    const val VIDEO_ALLOW_LOCAL = "video_allow_local"
    const val AUDIO_VISUAL_STYLE = "audio_visual_style"
    const val AUDIO_SHUFFLE_ENABLED = "audio_shuffle_enabled"
    const val AUDIO_REPEAT_MODE = "audio_repeat_mode"
    const val AUDIO_SLEEP_TIMER_MIN = "audio_sleep_timer_min"
    const val AUDIO_ALLOW_LOCAL = "audio_allow_local"
    const val GALLERY_LAYOUT = "gallery_layout"
    const val GALLERY_ALLOW_WALLPAPER = "gallery_allow_wallpaper"
    const val GALLERY_ALLOW_DOWNLOAD = "gallery_allow_download"
    const val GALLERY_PINCH_ZOOM = "gallery_pinch_zoom"
    const val GALLERY_WATERMARK_TEXT = "gallery_watermark_text"
    const val WEB_CHROME_STYLE = "web_chrome_style"
    const val WEB_DARK_FILTER = "web_dark_filter"
    const val WEB_ENABLE_ZOOM = "web_enable_zoom"
    const val WEB_PROGRESS_STYLE = "web_progress_style"
    const val WEB_CUSTOM_JS = "web_custom_js"
    const val NEWS_LAYOUT = "news_layout"
    const val NEWS_TTS_ENABLED = "news_tts_enabled"
    const val NEWS_FONT_SIZE_SP = "news_font_size_sp"
    const val NEWS_READ_TIME_BADGE = "news_read_time_badge"
    const val PDF_SCROLL_MODE = "pdf_scroll_mode"
    const val PDF_NIGHT_MODE = "pdf_night_mode"
    const val SCANNER_DEFAULT_FILTER = "scanner_default_filter"
    const val PDF_FOOTER_TEXT = "pdf_footer_text"
    const val STORE_LAYOUT = "store_layout"
    const val STORE_DELIVERY_FEE = "store_delivery_fee"
    const val STORE_MIN_ORDER = "store_min_order"
    const val STORE_SHOW_DISCOUNT = "store_show_discount"
    const val STORE_CHECKOUT_MODE = "store_checkout_mode"
    const val BUDGET_MONTHLY_LIMIT = "budget_monthly_limit"
    const val BUDGET_CHART_STYLE = "budget_chart_style"
    const val BUDGET_CSV_EXPORT = "budget_csv_export"
    const val QR_DOT_STYLE = "qr_dot_style"
    const val QR_FG_COLOR = "qr_fg_color"
    const val QR_BG_COLOR = "qr_bg_color"
    const val QR_AUTO_COPY = "qr_auto_copy"
    const val VAULT_PIN_LENGTH = "vault_pin_length"
    const val VAULT_AUTO_LOCK_SEC = "vault_auto_lock_sec"
    const val VAULT_GEN_LENGTH = "vault_gen_length"
    const val QUOTE_CARD_STYLE = "quote_card_style"
    const val QUOTE_SAVE_AS_IMAGE = "quote_save_as_image"
    const val QUOTE_TTS_ENABLED = "quote_tts_enabled"
    const val QUIZ_LIVES_COUNT = "quiz_lives_count"
    const val QUIZ_SHUFFLE_OPTIONS = "quiz_shuffle_options"
    const val QUIZ_PASSING_PERCENT = "quiz_passing_percent"
    const val FLASHCARD_TTS_PRONOUNCE = "flashcard_tts_pronounce"
    const val FLASHCARD_AUTO_FLIP_SEC = "flashcard_auto_flip_sec"
    const val ISLAMIC_TASBEEH_SOUND = "islamic_tasbeeh_sound"
    const val ISLAMIC_SHOW_QIBLA = "islamic_show_qibla"
    const val ISLAMIC_SHOW_AZKAR = "islamic_show_azkar"
    const val ISLAMIC_HIJRI_BANNER = "islamic_hijri_banner"
    const val CALC_ENABLED_TABS = "calc_enabled_tabs"
    const val CALC_DECIMAL_PLACES = "calc_decimal_places"
    const val RECIPE_SERVINGS_SCALER = "recipe_servings_scaler"
    const val RECIPE_DEFAULT_SERVINGS = "recipe_default_servings"
    const val RECIPE_VOICE_STEPS = "recipe_voice_steps"
    const val HABIT_GLASS_SIZE_ML = "habit_glass_size_ml"
    const val WORKOUT_EXERCISE_SEC = "workout_exercise_sec"
    const val WORKOUT_REST_SEC = "workout_rest_sec"
    const val HABIT_SHOW_CHART = "habit_show_chart"
    const val COUNTDOWN_STYLE = "countdown_style"
    const val COUNTDOWN_SHOW_SECONDS = "countdown_show_seconds"
    const val DASHBOARD_SHOW_STATS = "dashboard_show_stats"
    const val DASHBOARD_SHOW_NOTES = "dashboard_show_notes"
    const val DASHBOARD_CONTACT_FAB = "dashboard_contact_fab"
    const val AUTO_NIGHT_MODE = "auto_night_mode"
    const val FREE_DELIVERY_THRESHOLD = "free_delivery_threshold"
    const val BUDGET_ALERT_PERCENT = "budget_alert_percent"
    const val STREAK_CELEBRATION_DAYS = "streak_celebration_days"
    const val PINNED_MINI_WIDGET = "pinned_mini_widget"
    const val THEME_PRESET = "theme_preset"
    const val POLL_QUESTION = "poll_question"
    const val POLL_OPTIONS_CSV = "poll_options_csv"
    const val ENABLE_ASSIST_FAB = "enable_assist_fab"

    fun defaultExtras(themePreset: ThemePreset = ThemePreset.CUSTOM): Map<String, String> = mapOf(
        APP_LANGUAGE to "EN",
        TAP_ANIMATION to "SPRING",
        KEEP_SCREEN_AWAKE to "false",
        WELCOME_POPUP_TITLE to "",
        WELCOME_POPUP_BODY to "",
        WELCOME_POPUP_COUPON to "",
        CUSTOM_FORM_FIELDS to "",
        VIDEO_LAYOUT to "FEED",
        VIDEO_SWIPE_SEEK to "true",
        VIDEO_PINCH_ZOOM to "true",
        VIDEO_LOCK_BUTTON to "true",
        VIDEO_ALLOW_LOCAL to "true",
        AUDIO_VISUAL_STYLE to "WAVEFORM",
        AUDIO_SHUFFLE_ENABLED to "true",
        AUDIO_REPEAT_MODE to "ALL",
        AUDIO_SLEEP_TIMER_MIN to "0",
        AUDIO_ALLOW_LOCAL to "true",
        GALLERY_LAYOUT to "MASONRY",
        GALLERY_ALLOW_WALLPAPER to "true",
        GALLERY_ALLOW_DOWNLOAD to "true",
        GALLERY_PINCH_ZOOM to "true",
        GALLERY_WATERMARK_TEXT to "",
        WEB_CHROME_STYLE to "MINIMAL",
        WEB_DARK_FILTER to "false",
        WEB_ENABLE_ZOOM to "true",
        WEB_PROGRESS_STYLE to "LINE",
        WEB_CUSTOM_JS to "",
        NEWS_LAYOUT to "MAGAZINE",
        NEWS_TTS_ENABLED to "true",
        NEWS_FONT_SIZE_SP to "16",
        NEWS_READ_TIME_BADGE to "true",
        PDF_SCROLL_MODE to "VERTICAL",
        PDF_NIGHT_MODE to "false",
        SCANNER_DEFAULT_FILTER to "MAGIC",
        PDF_FOOTER_TEXT to "",
        STORE_LAYOUT to "GRID",
        STORE_DELIVERY_FEE to "0",
        STORE_MIN_ORDER to "0",
        STORE_SHOW_DISCOUNT to "true",
        STORE_CHECKOUT_MODE to "WHATSAPP",
        BUDGET_MONTHLY_LIMIT to "50000",
        BUDGET_CHART_STYLE to "DONUT",
        BUDGET_CSV_EXPORT to "true",
        QR_DOT_STYLE to "ROUNDED",
        QR_FG_COLOR to "#1A1C1E",
        QR_BG_COLOR to "#FFFFFF",
        QR_AUTO_COPY to "false",
        VAULT_PIN_LENGTH to "4",
        VAULT_AUTO_LOCK_SEC to "60",
        VAULT_GEN_LENGTH to "16",
        QUOTE_CARD_STYLE to "MINIMAL",
        QUOTE_SAVE_AS_IMAGE to "true",
        QUOTE_TTS_ENABLED to "true",
        QUIZ_LIVES_COUNT to "3",
        QUIZ_SHUFFLE_OPTIONS to "true",
        QUIZ_PASSING_PERCENT to "60",
        FLASHCARD_TTS_PRONOUNCE to "true",
        FLASHCARD_AUTO_FLIP_SEC to "0",
        ISLAMIC_TASBEEH_SOUND to "true",
        ISLAMIC_SHOW_QIBLA to "true",
        ISLAMIC_SHOW_AZKAR to "true",
        ISLAMIC_HIJRI_BANNER to "true",
        CALC_ENABLED_TABS to "STANDARD,BMI,AGE,LOAN",
        CALC_DECIMAL_PLACES to "2",
        RECIPE_SERVINGS_SCALER to "true",
        RECIPE_DEFAULT_SERVINGS to "2",
        RECIPE_VOICE_STEPS to "true",
        HABIT_GLASS_SIZE_ML to "250",
        WORKOUT_EXERCISE_SEC to "45",
        WORKOUT_REST_SEC to "15",
        HABIT_SHOW_CHART to "true",
        COUNTDOWN_STYLE to "FLIP",
        COUNTDOWN_SHOW_SECONDS to "true",
        DASHBOARD_SHOW_STATS to "true",
        DASHBOARD_SHOW_NOTES to "true",
        DASHBOARD_CONTACT_FAB to "false",
        AUTO_NIGHT_MODE to "false",
        FREE_DELIVERY_THRESHOLD to "0",
        BUDGET_ALERT_PERCENT to "80",
        STREAK_CELEBRATION_DAYS to "7",
        PINNED_MINI_WIDGET to "NONE",
        THEME_PRESET to themePreset.name,
        POLL_QUESTION to "",
        POLL_OPTIONS_CSV to "",
        ENABLE_ASSIST_FAB to "false"
    )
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

    // Visual Skin, Theme Preset, Geometry & Typography
    val themePreset: ThemePreset = ThemePreset.CUSTOM,
    val uiSkin: UiSkin = UiSkin.SOFT_ELEVATED,
    val headerStyle: HeaderStyle = HeaderStyle.COMPACT_LOGO,
    val fontStyle: FontStyle = FontStyle.MODERN_SANS,
    val listLayoutMode: ListLayoutMode = ListLayoutMode.LIST,
    val buttonStyle: ButtonStyle = ButtonStyle.ROUNDED,
    val cardCornerDp: Int = 18,
    val cardElevationDp: Int = 2,
    val contentDensity: ContentDensity = ContentDensity.COMFORTABLE,
    val primaryColorHex: String = "#4F46E5",
    val accentColorHex: String = "#0EA5E9",

    // Launcher Icon
    val iconBgColorHex: String = "#EEF2FF",
    val iconForegroundHex: String = "#4F46E5",
    val iconType: IconType = IconType.MONOGRAM,
    val iconMonogram: String = "PN",
    val iconSymbol: IconSymbol = IconSymbol.BOLT,

    // Navigation, Blocks & Custom Tabs
    val navigationStyle: NavigationStyle = NavigationStyle.FLOATING_PILL,
    val pageTransition: PageTransition = PageTransition.FADE_SCALE,
    val customHomeTab: String = "Home",
    val customExtraTab: String = "Explore",
    val customSettingsTab: String = "Settings",
    val homeBlocksOrder: List<HomeBlockType> = HomeBlockType.DEFAULT_ORDER,
    val disabledHomeBlocks: Set<HomeBlockType> = emptySet(),
    val quickActions: List<QuickActionItem> = emptyList(),
    val customScreens: List<ScreenTabConfig> = defaultScreens(),

    // Widget Visibility Matrix
    val showHeaderBanner: Boolean = true,
    val showCategoryChips: Boolean = true,
    val showSearchBar: Boolean = true,
    val showItemImages: Boolean = true,
    val showShareButton: Boolean = true,
    val showCopyButton: Boolean = true,
    val showFavoriteButton: Boolean = true,
    val showFabAddButton: Boolean = true,

    // App Mode, Real Content & Behavioral Controls
    val appMode: AppMode = AppMode.DASHBOARD,
    val appUrl: String = "",
    val appDataUrl: String = "",
    val whatsappNumber: String = "",
    val starterItems: List<UniversalItemConfig> = emptyList(),
    val legacyInitialItemsJson: String = "",
    val emptyStateTitle: String = "Nothing Here Yet",
    val emptyStateSubtitle: String = "Tap + to add your first item",
    val primaryActionText: String = "Open",
    val brightnessGestureSide: GestureSide = GestureSide.LEFT,
    val volumeGestureSide: GestureSide = GestureSide.RIGHT,
    val doubleTapSeekSec: Int = 10,
    val enableSpeedControl: Boolean = true,
    val autoPlayNext: Boolean = true,
    val loopPlayback: Boolean = false,
    val enableAdBlocker: Boolean = true,
    val enablePullRefresh: Boolean = true,
    val showWebControls: Boolean = true,
    val enableDesktopMode: Boolean = false,
    val quizTimerSeconds: Int = 20,
    val shuffleQuestions: Boolean = true,
    val showExplanationAfterAnswer: Boolean = true,
    val enableHapticsSound: Boolean = true,
    val currencySymbol: CurrencySymbol = CurrencySymbol.RS,
    val orderMessageTemplate: String = "Hello! I would like to order:",
    val defaultTasbeehTarget: Int = 33,
    val dailyWaterGoalMl: Int = 2500,
    val modeExtras: Map<String, String> = ModeExtraKeys.defaultExtras(),

    // Ecosystem, Security & Monetization
    val enableOnboarding: Boolean = true,
    val enableAutoUpdater: Boolean = true,
    val enableForceUpdate: Boolean = false,
    val updateDialogTitle: String = "Update Available",
    val enableOfflineBanner: Boolean = false,
    val appLockPin: String = "",
    val ownerAdminPin: String = "1234",
    val promoBannerImage: String = "",
    val promoBannerLink: String = "",
    val remoteConfigUrl: String = ""
) {
    val isIdentityValid: Boolean
        get() = appName.isNotBlank() &&
            packageName.matches(Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")) &&
            repoName.matches(Regex("^[a-zA-Z0-9._-]+$"))

    val enableWebView: Boolean
        get() = appMode == AppMode.WEBVIEW

    val gridColumns: Int
        get() = listLayoutMode.columns

    val activeHomeBlocks: List<HomeBlockType>
        get() = homeBlocksOrder.filterNot { it in disabledHomeBlocks }

    val allowUserAddItems: Boolean
        get() = showFabAddButton

    val appLanguage: AppLanguage
        get() = AppLanguage.fromCode(extra(ModeExtraKeys.APP_LANGUAGE, "EN"))

    fun extra(key: String, default: String = ""): String =
        modeExtras[key] ?: ModeExtraKeys.defaultExtras(themePreset)[key] ?: default

    fun extraBool(key: String, default: Boolean = false): Boolean =
        extra(key, default.toString()).equals("true", ignoreCase = true)

    fun extraInt(key: String, default: Int = 0): Int =
        extra(key, default.toString()).toIntOrNull() ?: default

    fun withExtra(key: String, value: String): AppProjectConfig =
        copy(modeExtras = modeExtras + (key to value))

    fun withExtras(vararg pairs: Pair<String, String>): AppProjectConfig =
        copy(modeExtras = modeExtras + pairs)

    fun mergedModeExtras(): Map<String, String> =
        ModeExtraKeys.defaultExtras(themePreset) + modeExtras + (ModeExtraKeys.THEME_PRESET to themePreset.name)

    companion object {
        fun defaultScreens(): List<ScreenTabConfig> = listOf(
            ScreenTabConfig(title = "Home", iconName = "home", mode = AppMode.DASHBOARD),
            ScreenTabConfig(title = "Explore", iconName = "explore", mode = AppMode.DASHBOARD)
        )
    }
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
    THEME_PRESET(
        title = "Theme Presets",
        message = "One-tap curated V5.0 palettes (Midnight Gold, Emerald Noor, Royal Indigo, Sunset Coral, Nordic Slate, Cyber Neon, Desert Sand)."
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
    BUTTON_STYLE(
        title = "Button Style",
        message = "Select Pill (fully rounded), Rounded (soft corners), or Sharp (editorial square edges) for buttons and action chips."
    ),
    DENSITY(
        title = "Content Density",
        message = "Adjusts padding and spacing rhythm between cards and list rows (Compact, Comfortable, or Spacious)."
    ),
    CARD_RADIUS(
        title = "Card Radius",
        message = "Corner roundness (0dp sharp to 32dp pill-soft) applied across cards in the generated app."
    ),
    ELEVATION(
        title = "Card Elevation",
        message = "Drop shadow depth (0dp flat to 12dp lifted) on surfaces when using elevated skins."
    ),
    PAGE_TRANSITION(
        title = "Page Transition",
        message = "Animation style used when switching tabs or screens inside the generated app."
    ),
    CUSTOM_TABS(
        title = "Bottom Tabs",
        message = "Rename the three default navigation labels injected as {{CUSTOM_HOME_TAB}}, {{CUSTOM_EXTRA_TAB}}, and {{CUSTOM_SETTINGS_TAB}}."
    ),
    MULTI_TABS(
        title = "Custom Screens",
        message = "Configure 1 to 5 custom navigation tabs with independent icons, app modes, and optional URLs."
    ),
    HOME_BLOCKS(
        title = "Home Blocks",
        message = "Reorder or hide the 7 modular blocks that build your generated app's Home screen."
    ),
    SMART_COMMAND(
        title = "Quick Edit",
        message = "Type commands offline in English or Roman Urdu—like \"glass skin, 2 col grid, midnight gold\", \"urdu\", \"left brightness, no speed\", or \"free delivery 2000\"—to update live."
    ),
    APP_URL(
        title = "Website URL",
        message = "HTTPS website loaded when the app runs in WEBVIEW mode."
    ),
    REMOTE_DATA_URL(
        title = "Remote Feed URL",
        message = "Optional HTTPS JSON or RSS URL fetched dynamically by data-capable modes."
    ),
    WHATSAPP_NUMBER(
        title = "WhatsApp Number",
        message = "International number with country code (digits only, e.g. 923001234567) for direct catalog order links."
    ),
    ORDER_TEMPLATE(
        title = "Order Template",
        message = "Pre-filled WhatsApp message shown before ordered items."
    ),
    VIDEO_GESTURES(
        title = "Player Gestures",
        message = "Choose which side controls vertical brightness and volume swipes, double-tap seek seconds, pinch zoom, lock button, speed control, and autoplay."
    ),
    QUIZ_CONTROLS(
        title = "Quiz & Study",
        message = "Configure timer seconds, lives count, option shuffling, passing percentage, and post-answer explanations."
    ),
    TASBEEH_TARGET(
        title = "Tasbeeh Target",
        message = "Default dhikr bead count target (33, 99, or 100) for the Islamic Kit mode."
    ),
    WATER_GOAL(
        title = "Water Goal",
        message = "Default daily hydration target in milliliters (2000, 2500, or 3000 ml) for Habits mode."
    ),
    APP_LANGUAGE(
        title = "App Language",
        message = "Sets localization and automatic RTL layout direction (Urdu & Arabic mirror the UI right-to-left)."
    ),
    MODE_EXTRAS(
        title = "V5.0 Extras",
        message = "Per-mode behavioral flags, visualizers, alerts, mini-widgets, polls, and Assistive FAB exported in {{MODE_EXTRAS_JSON}}."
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
    OWNER_ADMIN_PIN(
        title = "Owner Studio PIN",
        message = "4-digit PIN (default 1234) that unlocks the built-in Owner Studio inside your generated app for live edits and JSON export."
    ),
    APP_LOCK_PIN(
        title = "App Launch PIN",
        message = "Optional 4-digit passcode required before users can open the generated app. Leave blank to disable."
    ),
    PROMO_BANNER(
        title = "Promo Banner",
        message = "Optional sponsor or promo banner image URL and click destination shown in the PROMO_BANNER home block."
    ),
    REMOTE_CONFIG_URL(
        title = "Remote Notice URL",
        message = "Optional HTTPS JSON endpoint for remote announcements, banners, or maintenance notices."
    ),
    STARTER_PRESETS(
        title = "Starter Presets",
        message = "One-tap curated templates that pre-fill realistic starter items, matching colors, and optimal mode settings."
    ),
    NAVIGATION_MODE(
        title = "Navigation",
        message = "Choose Bottom Bar for multi-tab navigation or Single Screen for a focused one-page experience."
    );

    fun toDialogContent(): InfoDialogContent = InfoDialogContent(title = title, message = message)
}
