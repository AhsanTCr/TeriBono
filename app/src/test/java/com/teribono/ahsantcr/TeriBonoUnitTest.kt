package com.teribono.ahsantcr

import com.teribono.ahsantcr.data.ReadyToLaunchPresets
import com.teribono.ahsantcr.engine.SmartCommandParser
import com.teribono.ahsantcr.github.GitHubEngine
import com.teribono.ahsantcr.github.SealedBoxCrypto
import com.teribono.ahsantcr.model.*
import com.teribono.ahsantcr.ui.screens.parseBulkItemsText
import com.teribono.ahsantcr.updater.SelfUpdateChecker
import com.teribono.ahsantcr.utils.LauncherIconGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TeriBonoUnitTest {

    @Test
    fun studioSchema_matchesConfirmedCountsAndDefaults() {
        val defaults = AppProjectConfig()
        val creds = GitHubCredentials()
        assertEquals(4, WizardStep.entries.size)
        assertEquals(6, StudioEditorTab.entries.size)
        assertEquals(20, AppMode.entries.size)
        assertEquals(10, IconSymbol.entries.size)
        assertEquals(8, ThemePreset.entries.size)
        assertEquals(7, HomeBlockType.DEFAULT_ORDER.size)
        assertTrue(IconSymbol.entries.contains(IconSymbol.ROCKET))
        assertTrue(IconSymbol.entries.contains(IconSymbol.FLAME))
        assertEquals(AppMode.DASHBOARD, defaults.appMode)
        assertEquals(ThemePreset.CUSTOM, defaults.themePreset)
        assertEquals(NavigationStyle.FLOATING_PILL, defaults.navigationStyle)
        assertEquals(CurrencySymbol.RS, defaults.currencySymbol)
        assertEquals("Nothing Here Yet", defaults.emptyStateTitle)
        assertEquals("Open", defaults.primaryActionText)
        assertEquals("Hello! I would like to order:", defaults.orderMessageTemplate)
        assertEquals(AppLanguage.EN, defaults.appLanguage)
        assertEquals(18, defaults.cardCornerDp)
        assertEquals(2, defaults.cardElevationDp)
        assertEquals("1234", defaults.ownerAdminPin)
        assertFalse(defaults.enableOfflineBanner)
        assertEquals("", creds.username)
        assertEquals("ahsantcr/SupinoRatcher", creds.templateRepo)
        assertEquals("app123456", creds.storePassword)
        assertEquals("releasekey", creds.keyAlias)
        assertEquals("ahsantcr/TeriBono", BuildConfig.GITHUB_REPO)
        assertFalse(creds.hasRequiredFields)
    }

    @Test
    fun starterPresets_includeAllSixReadyToLaunchPresets() {
        val presets = ReadyToLaunchPresets.all
        assertEquals(6, presets.size)
        assertEquals(
            listOf(
                "Islamic App",
                "WhatsApp Store",
                "Quotes & Status",
                "Trivia Quiz",
                "Website App",
                "HD Wallpapers"
            ),
            presets.map { it.title }
        )

        presets.forEach { preset ->
            val applied = preset.apply(AppProjectConfig(appName = "DemoApp", packageName = "com.acme.demo", repoName = "demo-app"))
            assertEquals("DemoApp", applied.appName)
            assertEquals("com.acme.demo", applied.packageName)
            assertEquals("demo-app", applied.repoName)
            assertEquals(preset.appMode, applied.appMode)
            assertEquals(preset.themePreset, applied.themePreset)
            assertEquals(preset.iconSymbol, applied.iconSymbol)
            assertFalse("Offline banner should stay off for ${preset.id}", applied.enableOfflineBanner)
            if (preset.appMode == AppMode.WEBVIEW) {
                assertTrue(applied.appUrl.startsWith("https://"))
            } else {
                assertTrue("Expected starter items for ${preset.id}", applied.starterItems.isNotEmpty())
            }
        }
    }

    @Test
    fun gitHubEngine_resolvesTemplateSlugWithoutUsingEndUserAccount() {
        assertEquals("ahsantcr/SupinoRatcher", GitHubEngine.resolveTemplateSlug(""))
        assertEquals("ahsantcr/SupinoRatcher", GitHubEngine.resolveTemplateSlug("   "))
        assertEquals("ahsantcr/SupinoRatcher", GitHubEngine.resolveTemplateSlug("SupinoRatcher"))
        assertEquals("otherorg/custom-template", GitHubEngine.resolveTemplateSlug("otherorg/custom-template"))
        assertEquals(
            "otherorg/custom-template",
            GitHubEngine.resolveTemplateSlug("https://github.com/otherorg/custom-template.git")
        )
    }

    @Test
    fun gitHubEngine_replacesAll74SupinoRatcherPlaceholders() {
        val engine = GitHubEngine()
        val config = AppProjectConfig(
            appName = "ShopFlow",
            packageName = "com.app.shopflow",
            repoName = "shopflow-android",
            versionName = "2.4.0",
            themePreset = ThemePreset.EMERALD_NOOR,
            primaryColorHex = "#4F46E5",
            accentColorHex = "#0EA5E9",
            iconBgColorHex = "#EEF2FF",
            uiSkin = UiSkin.GLASS_MODERN,
            headerStyle = HeaderStyle.HERO_GREETING,
            fontStyle = FontStyle.EDITORIAL_SERIF,
            listLayoutMode = ListLayoutMode.GRID_3,
            buttonStyle = ButtonStyle.PILL,
            cardCornerDp = 24,
            cardElevationDp = 6,
            contentDensity = ContentDensity.SPACIOUS,
            brandTagline = "Fast retail hub",
            developerName = "Ahsan Labs",
            contactEmail = "help@shopflow.app",
            socialUrl = "https://shopflow.app",
            privacyUrl = "https://shopflow.app/privacy",
            navigationStyle = NavigationStyle.FLOATING_PILL,
            pageTransition = PageTransition.SLIDE_HORIZONTAL,
            customHomeTab = "Shop",
            customExtraTab = "Deals",
            customSettingsTab = "More",
            quickActions = listOf(QuickActionItem("Chat", "chat", "https://wa.me/123")),
            customScreens = listOf(ScreenTabConfig("Shop", "store", AppMode.CATALOG_STORE)),
            disabledHomeBlocks = setOf(HomeBlockType.PROMO_BANNER),
            showHeaderBanner = true,
            showCategoryChips = false,
            showSearchBar = true,
            showItemImages = true,
            showShareButton = true,
            showCopyButton = false,
            showFavoriteButton = true,
            showFabAddButton = false,
            appMode = AppMode.CATALOG_STORE,
            appUrl = "https://shopflow.app/web",
            appDataUrl = "https://shopflow.app/products.json",
            whatsappNumber = "923001234567",
            starterItems = listOf(UniversalItemConfig("1", "Ceramic Mug", "Handmade", "Home", price = "$18")),
            emptyStateTitle = "No products",
            emptyStateSubtitle = "Check back soon",
            primaryActionText = "Shop Now",
            brightnessGestureSide = GestureSide.LEFT,
            volumeGestureSide = GestureSide.RIGHT,
            doubleTapSeekSec = 15,
            enableSpeedControl = true,
            autoPlayNext = false,
            loopPlayback = true,
            enableAdBlocker = false,
            enablePullRefresh = true,
            showWebControls = false,
            enableDesktopMode = true,
            quizTimerSeconds = 30,
            shuffleQuestions = false,
            showExplanationAfterAnswer = true,
            enableHapticsSound = true,
            currencySymbol = CurrencySymbol.RS,
            orderMessageTemplate = "Order {{ITEM}} for {{PRICE}}",
            defaultTasbeehTarget = 99,
            dailyWaterGoalMl = 3000,
            modeExtras = ModeExtraKeys.defaultExtras(ThemePreset.EMERALD_NOOR) + mapOf(
                ModeExtraKeys.APP_LANGUAGE to "UR",
                ModeExtraKeys.FREE_DELIVERY_THRESHOLD to "2000",
                ModeExtraKeys.ENABLE_ASSIST_FAB to "true"
            ),
            enableOnboarding = true,
            enableAutoUpdater = true,
            enableForceUpdate = true,
            updateDialogTitle = "New Build",
            enableOfflineBanner = true,
            appLockPin = "4321",
            ownerAdminPin = "9876",
            promoBannerImage = "https://shopflow.app/promo.png",
            promoBannerLink = "https://shopflow.app/sale",
            remoteConfigUrl = "https://shopflow.app/notice.json"
        )

        val template = listOf(
            "{{APP_NAME}}", "{{PACKAGE_NAME}}", "{{PACKAGE_PATH}}", "{{VERSION_NAME}}",
            "{{THEME_PRESET}}", "{{PRIMARY_COLOR_HEX}}", "{{ACCENT_COLOR_HEX}}", "{{ICON_BG_HEX}}",
            "{{UI_SKIN}}", "{{HEADER_STYLE}}", "{{FONT_STYLE}}",
            "{{LIST_LAYOUT_MODE}}", "{{BUTTON_STYLE}}", "{{CARD_CORNER_DP}}", "{{CARD_ELEVATION_DP}}", "{{CONTENT_DENSITY}}",
            "{{BRAND_TAGLINE}}", "{{DEVELOPER_NAME}}", "{{CONTACT_EMAIL}}", "{{SOCIAL_URL}}", "{{PRIVACY_URL}}",
            "{{NAV_STYLE}}", "{{PAGE_TRANSITION}}", "{{CUSTOM_HOME_TAB}}", "{{CUSTOM_EXTRA_TAB}}", "{{CUSTOM_SETTINGS_TAB}}",
            "{{HOME_BLOCKS_ORDER}}", "{{QUICK_ACTIONS_JSON}}", "{{SCREENS_CONFIG_JSON}}",
            "{{SHOW_HEADER_BANNER}}", "{{SHOW_CATEGORY_CHIPS}}", "{{SHOW_SEARCH_BAR}}", "{{SHOW_ITEM_IMAGES}}",
            "{{SHOW_SHARE_BUTTON}}", "{{SHOW_COPY_BUTTON}}", "{{SHOW_FAVORITE_BUTTON}}", "{{SHOW_FAB_ADD_BUTTON}}",
            "{{APP_MODE}}", "{{APP_URL}}", "{{APP_DATA_URL}}", "{{WHATSAPP_NUMBER}}", "{{INITIAL_ITEMS_JSON}}",
            "{{EMPTY_STATE_TITLE}}", "{{EMPTY_STATE_SUBTITLE}}", "{{PRIMARY_ACTION_TEXT}}",
            "{{BRIGHTNESS_GESTURE_SIDE}}", "{{VOLUME_GESTURE_SIDE}}", "{{DOUBLE_TAP_SEEK_SEC}}",
            "{{ENABLE_SPEED_CONTROL}}", "{{AUTO_PLAY_NEXT}}", "{{LOOP_PLAYBACK}}",
            "{{ENABLE_AD_BLOCKER}}", "{{ENABLE_PULL_REFRESH}}", "{{SHOW_WEB_CONTROLS}}", "{{ENABLE_DESKTOP_MODE}}",
            "{{QUIZ_TIMER_SECONDS}}", "{{SHUFFLE_QUESTIONS}}", "{{SHOW_EXPLANATION_AFTER_ANSWER}}", "{{ENABLE_HAPTICS_SOUND}}",
            "{{CURRENCY_SYMBOL}}", "{{ORDER_MESSAGE_TEMPLATE}}", "{{DEFAULT_TASBEEH_TARGET}}", "{{DAILY_WATER_GOAL_ML}}",
            "{{MODE_EXTRAS_JSON}}",
            "{{ENABLE_ONBOARDING}}", "{{ENABLE_UPDATER}}", "{{FORCE_UPDATE}}", "{{UPDATE_DIALOG_TITLE}}",
            "{{ENABLE_OFFLINE_BANNER}}", "{{APP_LOCK_PIN}}", "{{OWNER_ADMIN_PIN}}",
            "{{PROMO_BANNER_IMAGE}}", "{{PROMO_BANNER_LINK}}", "{{REMOTE_CONFIG_URL}}"
        ).joinToString("|")

        val result = engine.applyPlaceholders(template, config, "ahsantcr", escapeForKotlin = true)
            // Order template intentionally preserves inner {{ITEM}} and {{PRICE}} tokens
            .replace("{{ITEM}}", "ITEM_TOKEN")
            .replace("{{PRICE}}", "PRICE_TOKEN")

        assertFalse("Leftover placeholder found: $result", result.contains("{{"))
        assertTrue(result.contains("ShopFlow"))
        assertTrue(result.contains("EMERALD_NOOR"))
        assertTrue(result.contains("GRID_3"))
        assertTrue(result.contains("PILL"))
        assertTrue(result.contains("FLOATING_PILL"))
        assertTrue(result.contains("SLIDE_HORIZONTAL"))
        assertTrue(result.contains("Ceramic Mug"))
        assertTrue(result.contains("free_delivery_threshold"))
        assertTrue(result.contains("2000"))
        assertTrue(result.contains("9876"))
        assertTrue(result.contains("4321"))
        assertTrue(result.contains("3000"))
        assertTrue(result.contains("99"))
        assertTrue(result.contains("https://shopflow.app/promo.png"))
        assertFalse(result.contains("PROMO_BANNER"))
    }

    @Test
    fun gitHubEngine_escapesKotlinStringLiteralsOnlyForKotlinFiles() {
        val engine = GitHubEngine()
        val config = AppProjectConfig(
            appName = "My \"\$App\"\nLine2",
            brandTagline = "Path C:\\Apps",
            legacyInitialItemsJson = "[{\"price\":\"$5\"}]"
        )

        val ktResult = engine.applyPlaceholders(
            "{{APP_NAME}}|{{BRAND_TAGLINE}}|{{INITIAL_ITEMS_JSON}}",
            config,
            "ahsantcr",
            escapeForKotlin = true
        )
        assertTrue(ktResult.contains("My \\\"\\\$App\\\"\\nLine2"))
        assertTrue(ktResult.contains("Path C:\\\\Apps"))
        assertTrue(ktResult.contains("[{\\\"price\\\":\\\"\\$5\\\"}]"))

        val xmlResult = engine.applyPlaceholders("{{APP_NAME}}", config, "ahsantcr", escapeForKotlin = false)
        assertEquals("My \"\$App\"\nLine2", xmlResult)
    }

    @Test
    fun smartCommandParser_parsesMultipleVisualAndBehaviorDirectives() {
        val initial = AppProjectConfig(currencySymbol = CurrencySymbol.USD)

        val res1 = SmartCommandParser.apply("2 column grid, glass skin, round cards, floating pill bar, hide search, emerald green", initial)
        assertEquals(ListLayoutMode.GRID_2, res1.config.listLayoutMode)
        assertEquals(UiSkin.GLASS_MODERN, res1.config.uiSkin)
        assertEquals(24, res1.config.cardCornerDp)
        assertEquals(NavigationStyle.FLOATING_PILL, res1.config.navigationStyle)
        assertFalse(res1.config.showSearchBar)
        assertEquals(ThemePreset.EMERALD_NOOR.primaryHex, res1.config.primaryColorHex)
        assertTrue(res1.changes.size >= 5)

        val res2 = SmartCommandParser.apply("left swipe brightness, no speed button, 15s seek, pkr", initial)
        assertEquals(GestureSide.LEFT, res2.config.brightnessGestureSide)
        assertFalse(res2.config.enableSpeedControl)
        assertEquals(15, res2.config.doubleTapSeekSec)
        assertEquals(CurrencySymbol.RS, res2.config.currencySymbol)

        // Ensure 'colors' / 'borders' do NOT accidentally switch currency to Rs
        val res3 = SmartCommandParser.apply("bold borders, modern colors", initial)
        assertEquals(CurrencySymbol.USD, res3.config.currencySymbol)

        // V5.0 presets, RTL languages, mode extras, and Roman Urdu
        val res4 = SmartCommandParser.apply("midnight gold, urdu, dark web, reels, assist button, free delivery 2000, auto night", initial)
        assertEquals(ThemePreset.MIDNIGHT_GOLD, res4.config.themePreset)
        assertEquals(ThemePreset.MIDNIGHT_GOLD.primaryHex, res4.config.primaryColorHex)
        assertEquals(AppLanguage.UR, res4.config.appLanguage)
        assertTrue(res4.config.extraBool(ModeExtraKeys.WEB_DARK_FILTER))
        assertEquals("REELS", res4.config.extra(ModeExtraKeys.VIDEO_LAYOUT))
        assertTrue(res4.config.extraBool(ModeExtraKeys.ENABLE_ASSIST_FAB))
        assertEquals("2000", res4.config.extra(ModeExtraKeys.FREE_DELIVERY_THRESHOLD))
        assertTrue(res4.config.extraBool(ModeExtraKeys.AUTO_NIGHT_MODE))

        val res5 = SmartCommandParser.apply("do column, sabz, gol card, search chupao", initial)
        assertEquals(ListLayoutMode.GRID_2, res5.config.listLayoutMode)
        assertEquals(ThemePreset.EMERALD_NOOR.primaryHex, res5.config.primaryColorHex)
        assertEquals(24, res5.config.cardCornerDp)
        assertFalse(res5.config.showSearchBar)
    }

    @Test
    fun selfUpdateChecker_comparesSemanticVersionsCorrectly() {
        assertTrue(SelfUpdateChecker.isNewerVersion("1.0.1", "1.0.0"))
        assertTrue(SelfUpdateChecker.isNewerVersion("1.1.0", "1.0.9"))
        assertFalse(SelfUpdateChecker.isNewerVersion("1.0.0", "1.0.0"))
        assertFalse(SelfUpdateChecker.isNewerVersion("1.0.4", "1.0.4"))
        assertFalse(SelfUpdateChecker.isNewerVersion("0.9.9", "1.0.0"))
    }

    @Test
    fun gitHubEngine_sanitizesPastedToken() {
        assertEquals("ghp_abc123", GitHubEngine.sanitizeToken("  Bearer ghp_abc123\n"))
        assertEquals("ghp_abc123", GitHubEngine.sanitizeToken("\"token ghp_abc123\""))
        assertEquals("github_pat_xyz", GitHubEngine.sanitizeToken("github_pat_\u200Bxyz "))
    }

    @Test
    fun sealedBoxCrypto_outputsExpectedSealedEnvelopeLength() {
        val recipientPk = ByteArray(32) { (it + 1).toByte() }
        val secret = "super-secret-password".toByteArray(Charsets.UTF_8)
        val sealed = SealedBoxCrypto.seal(secret, recipientPk)
        assertEquals(32 + 16 + secret.size, sealed.size)
    }

    @Test
    fun gitHubEngine_parsesOwnerAndRepoFromUrlWithFallback() {
        assertEquals(
            "ahsantcr" to "demo-app",
            GitHubEngine.parseOwnerAndRepo("https://github.com/ahsantcr/demo-app/", "fallback", "repo")
        )
        assertEquals(
            "ahsantcr" to "demo-app",
            GitHubEngine.parseOwnerAndRepo("https://github.com/ahsantcr/demo-app.git", "fallback", "repo")
        )
        assertEquals(
            "ahsantcr" to "my-repo",
            GitHubEngine.parseOwnerAndRepo("", "ahsantcr", "my-repo")
        )
    }

    @Test
    fun launcherIconGenerator_derivesCleanMonogram() {
        assertEquals("PN", LauncherIconGenerator.deriveMonogram("PulseNotes"))
        assertEquals("MT", LauncherIconGenerator.deriveMonogram("my tracker"))
        assertEquals("PO", LauncherIconGenerator.deriveMonogram("pocket"))
        assertEquals("AP", LauncherIconGenerator.deriveMonogram("   "))
    }

    @Test
    fun parseBulkItemsText_handlesPipeCsvPricesSubtitlesAndBlankLines() {
        val raw = """
            Espresso Roast | $12.50 | Coffee | Single origin beans | https://img.test/1.png

            Morning Reflection, Calm start, Wellness, Breathe deeply
            Tea Mug | Rs 950 | Kitchen | Matte ceramic
            | missing title
        """.trimIndent()

        val parsed = parseBulkItemsText(raw)
        assertEquals(3, parsed.size)

        assertEquals("Espresso Roast", parsed[0].title)
        assertEquals("$12.50", parsed[0].price)
        assertEquals("", parsed[0].subtitle)
        assertEquals("Coffee", parsed[0].category)
        assertEquals("Single origin beans", parsed[0].body)
        assertEquals("https://img.test/1.png", parsed[0].imageUrl)

        assertEquals("Morning Reflection", parsed[1].title)
        assertEquals("", parsed[1].price)
        assertEquals("Calm start", parsed[1].subtitle)
        assertEquals("Wellness", parsed[1].category)
        assertEquals("Breathe deeply", parsed[1].body)

        assertEquals("Tea Mug", parsed[2].title)
        assertEquals("Rs 950", parsed[2].price)
        assertEquals("Kitchen", parsed[2].category)
    }

    @Test
    fun modeExtraKeys_containsAll20ModeStudioDefaults() {
        val extras = ModeExtraKeys.defaultExtras()
        assertEquals("LINE", extras[ModeExtraKeys.WEB_PROGRESS_STYLE])
        assertEquals("0", extras[ModeExtraKeys.AUDIO_SLEEP_TIMER_MIN])
        assertEquals("true", extras[ModeExtraKeys.GALLERY_PINCH_ZOOM])
        assertEquals("16", extras[ModeExtraKeys.NEWS_FONT_SIZE_SP])
        assertEquals("2", extras[ModeExtraKeys.CALC_DECIMAL_PLACES])
        assertEquals("2", extras[ModeExtraKeys.RECIPE_DEFAULT_SERVINGS])
        assertEquals("true", extras[ModeExtraKeys.DASHBOARD_SHOW_STATS])
    }
}
