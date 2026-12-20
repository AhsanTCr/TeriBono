package com.teribono.ahsantcr.data

import com.teribono.ahsantcr.model.AppMode
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.CurrencySymbol
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.ListLayoutMode
import com.teribono.ahsantcr.model.ModeExtraKeys
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.ThemePreset
import com.teribono.ahsantcr.model.UniversalItemConfig

data class StarterPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val appMode: AppMode,
    val themePreset: ThemePreset,
    val iconSymbol: IconSymbol,
    val apply: (AppProjectConfig) -> AppProjectConfig
)

object ReadyToLaunchPresets {
    val all: List<StarterPreset> = listOf(
        StarterPreset(
            id = "islamic_app",
            title = "Islamic App",
            subtitle = "Prayer, Tasbeeh & Azkar",
            appMode = AppMode.ISLAMIC_TOOLKIT,
            themePreset = ThemePreset.EMERALD_NOOR,
            iconSymbol = IconSymbol.COMPASS,
            apply = { current ->
                current.copy(
                    appMode = AppMode.ISLAMIC_TOOLKIT,
                    themePreset = ThemePreset.EMERALD_NOOR,
                    primaryColorHex = ThemePreset.EMERALD_NOOR.primaryHex,
                    accentColorHex = ThemePreset.EMERALD_NOOR.accentHex,
                    iconBgColorHex = ThemePreset.EMERALD_NOOR.iconBgHex,
                    iconForegroundHex = ThemePreset.EMERALD_NOOR.iconFgHex,
                    iconType = IconType.SYMBOL,
                    iconSymbol = IconSymbol.COMPASS,
                    brandTagline = "Daily prayers, tasbeeh & azkar",
                    navigationStyle = NavigationStyle.BOTTOM_BAR,
                    listLayoutMode = ListLayoutMode.LIST,
                    defaultTasbeehTarget = 33,
                    enableHapticsSound = true,
                    enableOfflineBanner = false,
                    starterItems = listOf(
                        UniversalItemConfig(
                            id = "azkar_morning",
                            title = "SubhanAllah wa bihamdihi",
                            subtitle = "100x Morning & Evening",
                            category = "Morning Azkar",
                            body = "Recite 100 times daily for peace and blessings."
                        ),
                        UniversalItemConfig(
                            id = "azkar_istighfar",
                            title = "Astaghfirullah al-Azim",
                            subtitle = "Daily Remembrance",
                            category = "Istighfar",
                            body = "Seek forgiveness throughout the day with a calm heart."
                        ),
                        UniversalItemConfig(
                            id = "azkar_salawat",
                            title = "Allahumma salli 'ala Muhammad",
                            subtitle = "Salawat",
                            category = "Blessings",
                            body = "Send blessings upon the Prophet (peace be upon him)."
                        )
                    ),
                    legacyInitialItemsJson = ""
                ).withExtras(
                    ModeExtraKeys.THEME_PRESET to ThemePreset.EMERALD_NOOR.name,
                    ModeExtraKeys.ISLAMIC_TASBEEH_SOUND to "true",
                    ModeExtraKeys.ISLAMIC_SHOW_QIBLA to "true",
                    ModeExtraKeys.ISLAMIC_SHOW_AZKAR to "true",
                    ModeExtraKeys.ISLAMIC_HIJRI_BANNER to "true"
                )
            }
        ),
        StarterPreset(
            id = "whatsapp_store",
            title = "WhatsApp Store",
            subtitle = "Catalog + Cart Orders",
            appMode = AppMode.CATALOG_STORE,
            themePreset = ThemePreset.SUNSET_CORAL,
            iconSymbol = IconSymbol.WALLET,
            apply = { current ->
                current.copy(
                    appMode = AppMode.CATALOG_STORE,
                    themePreset = ThemePreset.SUNSET_CORAL,
                    primaryColorHex = ThemePreset.SUNSET_CORAL.primaryHex,
                    accentColorHex = ThemePreset.SUNSET_CORAL.accentHex,
                    iconBgColorHex = ThemePreset.SUNSET_CORAL.iconBgHex,
                    iconForegroundHex = ThemePreset.SUNSET_CORAL.iconFgHex,
                    iconType = IconType.SYMBOL,
                    iconSymbol = IconSymbol.WALLET,
                    brandTagline = "Tap items & order instantly on WhatsApp",
                    navigationStyle = NavigationStyle.BOTTOM_BAR,
                    listLayoutMode = ListLayoutMode.GRID_2,
                    currencySymbol = CurrencySymbol.RS,
                    orderMessageTemplate = "Hello! I would like to order:",
                    primaryActionText = "Order",
                    enableOfflineBanner = false,
                    starterItems = listOf(
                        UniversalItemConfig(
                            id = "store_tee",
                            title = "Essential Cotton Tee",
                            subtitle = "Breathable 100% cotton",
                            category = "Apparel",
                            price = "Rs 1490",
                            badge = "Popular",
                            body = "Available in S, M, L and XL."
                        ),
                        UniversalItemConfig(
                            id = "store_wallet",
                            title = "Slim Leather Cardholder",
                            subtitle = "6 slots • RFID safe",
                            category = "Accessories",
                            price = "Rs 2200",
                            badge = "New",
                            body = "Hand-stitched full-grain leather sleeve."
                        ),
                        UniversalItemConfig(
                            id = "store_bottle",
                            title = "Insulated Steel Flask",
                            subtitle = "750 ml • Keeps cold 24h",
                            category = "Lifestyle",
                            price = "Rs 1850",
                            body = "Matte powder-coated stainless steel."
                        )
                    ),
                    legacyInitialItemsJson = ""
                ).withExtras(
                    ModeExtraKeys.THEME_PRESET to ThemePreset.SUNSET_CORAL.name,
                    ModeExtraKeys.STORE_LAYOUT to "GRID",
                    ModeExtraKeys.STORE_CHECKOUT_MODE to "WHATSAPP"
                )
            }
        ),
        StarterPreset(
            id = "quotes_status",
            title = "Quotes & Status",
            subtitle = "Shareable Daily Cards",
            appMode = AppMode.QUOTES,
            themePreset = ThemePreset.ROYAL_INDIGO,
            iconSymbol = IconSymbol.NOTES,
            apply = { current ->
                current.copy(
                    appMode = AppMode.QUOTES,
                    themePreset = ThemePreset.ROYAL_INDIGO,
                    primaryColorHex = ThemePreset.ROYAL_INDIGO.primaryHex,
                    accentColorHex = ThemePreset.ROYAL_INDIGO.accentHex,
                    iconBgColorHex = ThemePreset.ROYAL_INDIGO.iconBgHex,
                    iconForegroundHex = ThemePreset.ROYAL_INDIGO.iconFgHex,
                    iconType = IconType.SYMBOL,
                    iconSymbol = IconSymbol.NOTES,
                    brandTagline = "Curated daily quotes & status lines",
                    navigationStyle = NavigationStyle.BOTTOM_BAR,
                    listLayoutMode = ListLayoutMode.LIST,
                    showShareButton = true,
                    showCopyButton = true,
                    showFavoriteButton = true,
                    enableOfflineBanner = false,
                    starterItems = listOf(
                        UniversalItemConfig(
                            id = "quote_1",
                            title = "Small steps every day build things that last.",
                            subtitle = "Consistency",
                            category = "Mindset",
                            body = "Focus on showing up today rather than waiting for perfection."
                        ),
                        UniversalItemConfig(
                            id = "quote_2",
                            title = "Clarity comes from action, not overthinking.",
                            subtitle = "Focus",
                            category = "Productivity",
                            body = "Start with one small task and momentum follows."
                        ),
                        UniversalItemConfig(
                            id = "quote_3",
                            title = "Gratitude turns ordinary days into blessings.",
                            subtitle = "Calm",
                            category = "Life",
                            body = "Notice three good things before the day ends."
                        )
                    ),
                    legacyInitialItemsJson = ""
                ).withExtras(
                    ModeExtraKeys.THEME_PRESET to ThemePreset.ROYAL_INDIGO.name,
                    ModeExtraKeys.QUOTE_SAVE_AS_IMAGE to "true",
                    ModeExtraKeys.QUOTE_TTS_ENABLED to "true"
                )
            }
        ),
        StarterPreset(
            id = "trivia_quiz",
            title = "Trivia Quiz",
            subtitle = "Timed Questions & Score",
            appMode = AppMode.QUIZ,
            themePreset = ThemePreset.CYBER_NEON,
            iconSymbol = IconSymbol.BOLT,
            apply = { current ->
                current.copy(
                    appMode = AppMode.QUIZ,
                    themePreset = ThemePreset.CYBER_NEON,
                    primaryColorHex = ThemePreset.CYBER_NEON.primaryHex,
                    accentColorHex = ThemePreset.CYBER_NEON.accentHex,
                    iconBgColorHex = ThemePreset.CYBER_NEON.iconBgHex,
                    iconForegroundHex = ThemePreset.CYBER_NEON.iconFgHex,
                    iconType = IconType.SYMBOL,
                    iconSymbol = IconSymbol.BOLT,
                    brandTagline = "Fast brain challenges & trivia rounds",
                    navigationStyle = NavigationStyle.SINGLE_SCREEN,
                    listLayoutMode = ListLayoutMode.LIST,
                    quizTimerSeconds = 20,
                    shuffleQuestions = true,
                    showExplanationAfterAnswer = true,
                    enableHapticsSound = true,
                    enableOfflineBanner = false,
                    starterItems = listOf(
                        UniversalItemConfig(
                            id = "quiz_1",
                            title = "Which planet has the most moons in our solar system?",
                            category = "Space",
                            options = listOf("Mars", "Saturn", "Venus", "Mercury"),
                            correctIndex = 1,
                            explanation = "Saturn leads with well over 140 confirmed moons."
                        ),
                        UniversalItemConfig(
                            id = "quiz_2",
                            title = "What is the chemical symbol for Gold?",
                            category = "Science",
                            options = listOf("Gd", "Ag", "Au", "Go"),
                            correctIndex = 2,
                            explanation = "Au comes from the Latin word 'aurum'."
                        ),
                        UniversalItemConfig(
                            id = "quiz_3",
                            title = "Which language runs natively on modern Android UI with Compose?",
                            category = "Tech",
                            options = listOf("Kotlin", "Ruby", "PHP", "Perl"),
                            correctIndex = 0,
                            explanation = "Jetpack Compose is built in Kotlin."
                        )
                    ),
                    legacyInitialItemsJson = ""
                ).withExtras(
                    ModeExtraKeys.THEME_PRESET to ThemePreset.CYBER_NEON.name,
                    ModeExtraKeys.QUIZ_LIVES_COUNT to "3",
                    ModeExtraKeys.QUIZ_PASSING_PERCENT to "60"
                )
            }
        ),
        StarterPreset(
            id = "website_app",
            title = "Website App",
            subtitle = "Fast Native Web Wrapper",
            appMode = AppMode.WEBVIEW,
            themePreset = ThemePreset.NORDIC_SLATE,
            iconSymbol = IconSymbol.ROCKET,
            apply = { current ->
                current.copy(
                    appMode = AppMode.WEBVIEW,
                    themePreset = ThemePreset.NORDIC_SLATE,
                    primaryColorHex = ThemePreset.NORDIC_SLATE.primaryHex,
                    accentColorHex = ThemePreset.NORDIC_SLATE.accentHex,
                    iconBgColorHex = ThemePreset.NORDIC_SLATE.iconBgHex,
                    iconForegroundHex = ThemePreset.NORDIC_SLATE.iconFgHex,
                    iconType = IconType.SYMBOL,
                    iconSymbol = IconSymbol.ROCKET,
                    brandTagline = "Fast native browser for your site",
                    navigationStyle = NavigationStyle.SINGLE_SCREEN,
                    appUrl = current.appUrl.ifBlank { "https://en.m.wikipedia.org" },
                    enableAdBlocker = true,
                    enablePullRefresh = true,
                    showWebControls = true,
                    enableOfflineBanner = false,
                    legacyInitialItemsJson = ""
                ).withExtras(
                    ModeExtraKeys.THEME_PRESET to ThemePreset.NORDIC_SLATE.name,
                    ModeExtraKeys.WEB_CHROME_STYLE to "MINIMAL",
                    ModeExtraKeys.WEB_ENABLE_ZOOM to "true"
                )
            }
        ),
        StarterPreset(
            id = "hd_wallpapers",
            title = "HD Wallpapers",
            subtitle = "2-Col Visual Gallery",
            appMode = AppMode.GALLERY,
            themePreset = ThemePreset.MIDNIGHT_GOLD,
            iconSymbol = IconSymbol.FLAME,
            apply = { current ->
                current.copy(
                    appMode = AppMode.GALLERY,
                    themePreset = ThemePreset.MIDNIGHT_GOLD,
                    primaryColorHex = ThemePreset.MIDNIGHT_GOLD.primaryHex,
                    accentColorHex = ThemePreset.MIDNIGHT_GOLD.accentHex,
                    iconBgColorHex = ThemePreset.MIDNIGHT_GOLD.iconBgHex,
                    iconForegroundHex = ThemePreset.MIDNIGHT_GOLD.iconFgHex,
                    iconType = IconType.SYMBOL,
                    iconSymbol = IconSymbol.FLAME,
                    brandTagline = "Minimal AMOLED & scenic wallpapers",
                    navigationStyle = NavigationStyle.BOTTOM_BAR,
                    listLayoutMode = ListLayoutMode.GRID_2,
                    showItemImages = true,
                    enableOfflineBanner = false,
                    starterItems = listOf(
                        UniversalItemConfig(
                            id = "wall_1",
                            title = "Alpine Dusk",
                            subtitle = "4K Portrait",
                            category = "Nature",
                            imageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=800"
                        ),
                        UniversalItemConfig(
                            id = "wall_2",
                            title = "Obsidian Dunes",
                            subtitle = "AMOLED Dark",
                            category = "Minimal",
                            imageUrl = "https://images.unsplash.com/photo-1509316975850-ff9c5deb0cd9?w=800"
                        ),
                        UniversalItemConfig(
                            id = "wall_3",
                            title = "Nordic Mist",
                            subtitle = "Crisp Minimal",
                            category = "Nature",
                            imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=800"
                        )
                    ),
                    legacyInitialItemsJson = ""
                ).withExtras(
                    ModeExtraKeys.THEME_PRESET to ThemePreset.MIDNIGHT_GOLD.name,
                    ModeExtraKeys.GALLERY_LAYOUT to "MASONRY",
                    ModeExtraKeys.GALLERY_ALLOW_WALLPAPER to "true",
                    ModeExtraKeys.GALLERY_ALLOW_DOWNLOAD to "true"
                )
            }
        )
    )
}
