package com.teribono.ahsantcr

import com.teribono.ahsantcr.github.GitHubEngine
import com.teribono.ahsantcr.github.SealedBoxCrypto
import com.teribono.ahsantcr.model.AppMode
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.CurrencySymbol
import com.teribono.ahsantcr.model.FontStyle
import com.teribono.ahsantcr.model.GestureSide
import com.teribono.ahsantcr.model.GitHubCredentials
import com.teribono.ahsantcr.model.HeaderStyle
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.UiSkin
import com.teribono.ahsantcr.model.WizardStep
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
        assertEquals(20, AppMode.entries.size)
        assertEquals(10, IconSymbol.entries.size)
        assertTrue(IconSymbol.entries.contains(IconSymbol.ROCKET))
        assertTrue(IconSymbol.entries.contains(IconSymbol.FLAME))
        assertEquals(AppMode.DASHBOARD, defaults.appMode)
        assertEquals("", creds.username)
        assertEquals("ahsantcr/SupinoRatcher", creds.templateRepo)
        assertEquals("app123456", creds.storePassword)
        assertEquals("releasekey", creds.keyAlias)
        assertEquals("ahsantcr/TeriBono", BuildConfig.GITHUB_REPO)
        assertFalse(creds.hasRequiredFields)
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
    fun gitHubEngine_replacesAll44SupinoRatcherPlaceholders() {
        val engine = GitHubEngine()
        val config = AppProjectConfig(
            appName = "ShopFlow",
            packageName = "com.app.shopflow",
            repoName = "shopflow-android",
            versionName = "2.4.0",
            primaryColorHex = "#4F46E5",
            accentColorHex = "#0EA5E9",
            iconBgColorHex = "#EEF2FF",
            uiSkin = UiSkin.GLASS_MODERN,
            headerStyle = HeaderStyle.HERO_GREETING,
            fontStyle = FontStyle.EDITORIAL_SERIF,
            brandTagline = "Fast retail hub",
            developerName = "Ahsan Labs",
            contactEmail = "help@shopflow.app",
            socialUrl = "https://shopflow.app",
            privacyUrl = "https://shopflow.app/privacy",
            navigationStyle = NavigationStyle.BOTTOM_BAR,
            customHomeTab = "Shop",
            customExtraTab = "Deals",
            customSettingsTab = "More",
            appMode = AppMode.CATALOG_STORE,
            appUrl = "https://shopflow.app/web",
            appDataUrl = "https://shopflow.app/products.json",
            whatsappNumber = "923001234567",
            initialItemsJson = "[{\"name\":\"Mug\"}]",
            brightnessGestureSide = GestureSide.LEFT,
            volumeGestureSide = GestureSide.RIGHT,
            doubleTapSeekSec = 15,
            enableSpeedControl = true,
            enableAdBlocker = false,
            enablePullRefresh = true,
            showWebControls = false,
            gridColumns = 3,
            cardCornerDp = 24,
            showSearchBar = true,
            allowUserAddItems = false,
            quizTimerSeconds = 30,
            enableHapticsSound = true,
            currencySymbol = CurrencySymbol.RS,
            enableOnboarding = true,
            enableAutoUpdater = true,
            enableForceUpdate = true,
            updateDialogTitle = "New Build",
            enableOfflineBanner = true,
            remoteConfigUrl = "https://shopflow.app/notice.json"
        )

        val template = listOf(
            "{{APP_NAME}}", "{{PACKAGE_NAME}}", "{{PACKAGE_PATH}}", "{{VERSION_NAME}}",
            "{{PRIMARY_COLOR_HEX}}", "{{ACCENT_COLOR_HEX}}", "{{ICON_BG_HEX}}",
            "{{UI_SKIN}}", "{{HEADER_STYLE}}", "{{FONT_STYLE}}",
            "{{BRAND_TAGLINE}}", "{{DEVELOPER_NAME}}", "{{CONTACT_EMAIL}}",
            "{{SOCIAL_URL}}", "{{PRIVACY_URL}}",
            "{{NAV_STYLE}}", "{{CUSTOM_HOME_TAB}}", "{{CUSTOM_EXTRA_TAB}}", "{{CUSTOM_SETTINGS_TAB}}",
            "{{APP_MODE}}", "{{APP_URL}}", "{{APP_DATA_URL}}", "{{WHATSAPP_NUMBER}}", "{{INITIAL_ITEMS_JSON}}",
            "{{BRIGHTNESS_GESTURE_SIDE}}", "{{VOLUME_GESTURE_SIDE}}", "{{DOUBLE_TAP_SEEK_SEC}}", "{{ENABLE_SPEED_CONTROL}}",
            "{{ENABLE_AD_BLOCKER}}", "{{ENABLE_PULL_REFRESH}}", "{{SHOW_WEB_CONTROLS}}",
            "{{GRID_COLUMNS}}", "{{CARD_CORNER_DP}}", "{{SHOW_SEARCH_BAR}}", "{{ALLOW_USER_ADD_ITEMS}}",
            "{{QUIZ_TIMER_SECONDS}}", "{{ENABLE_HAPTICS_SOUND}}", "{{CURRENCY_SYMBOL}}",
            "{{ENABLE_ONBOARDING}}", "{{ENABLE_UPDATER}}", "{{FORCE_UPDATE}}",
            "{{UPDATE_DIALOG_TITLE}}", "{{ENABLE_OFFLINE_BANNER}}", "{{REMOTE_CONFIG_URL}}"
        ).joinToString("|")

        val result = engine.applyPlaceholders(template, config, "ahsantcr", escapeForKotlin = true)

        assertFalse("Leftover placeholder found: $result", result.contains("{{"))
        assertTrue(result.contains("ShopFlow"))
        assertTrue(result.contains("com/app/shopflow"))
        assertTrue(result.contains("0xFF4F46E5"))
        assertTrue(result.contains("#EEF2FF"))
        assertTrue(result.contains("GLASS_MODERN"))
        assertTrue(result.contains("HERO_GREETING"))
        assertTrue(result.contains("EDITORIAL_SERIF"))
        assertTrue(result.contains("CATALOG_STORE"))
        assertTrue(result.contains("923001234567"))
        assertTrue(result.contains("Rs"))
        assertTrue(result.contains("New Build"))
        assertTrue(result.contains("[{\\\"name\\\":\\\"Mug\\\"}]"))
        assertTrue(result.contains("https://shopflow.app/notice.json"))
    }

    @Test
    fun gitHubEngine_escapesKotlinStringLiteralsOnlyForKotlinFiles() {
        val engine = GitHubEngine()
        val config = AppProjectConfig(
            appName = "My \"\$App\"\nLine2",
            brandTagline = "Path C:\\Apps",
            initialItemsJson = "[{\"price\":\"$5\"}]"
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
}
