package com.teribono.ahsantcr

import com.teribono.ahsantcr.github.GitHubEngine
import com.teribono.ahsantcr.github.SealedBoxCrypto
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.GitHubCredentials
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.updater.SelfUpdateChecker
import com.teribono.ahsantcr.utils.LauncherIconGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TeriBonoUnitTest {

    @Test
    fun gitHubEngine_replacesAllSupinoRatcherPlaceholdersCorrectly() {
        val engine = GitHubEngine()
        val config = AppProjectConfig(
            appName = "PocketCalc",
            packageName = "com.app.pocketcalc",
            repoName = "pocketcalc-android",
            primaryColorHex = "#4F46E5",
            accentColorHex = "#0EA5E9",
            iconBgColorHex = "#EEF2FF",
            navigationStyle = NavigationStyle.BOTTOM_BAR,
            enableAutoUpdater = true,
            enableForceUpdate = false,
            enableOfflineBanner = true
        )

        val template = """
            package {{PACKAGE_NAME}}
            // path: app/src/main/java/{{PACKAGE_PATH}}/MainActivity.kt
            val appName = "{{APP_NAME}}"
            val pkg = "{{PACKAGE_NAME}}"
            val primary = Color({{PRIMARY_COLOR_HEX}})
            val accent = Color({{ACCENT_COLOR_HEX}})
            val iconBg = "{{ICON_BG_HEX}}"
            val updater = {{ENABLE_UPDATER}}
            val force = {{FORCE_UPDATE}}
            val offline = {{ENABLE_OFFLINE_BANNER}}
            val nav = "{{NAV_STYLE}}"
            val updateTitle = "{{UPDATE_DIALOG_TITLE}}"
        """.trimIndent()

        val result = engine.applyPlaceholders(template, config, "ahsantcr")

        assertTrue(result.contains("package com.app.pocketcalc"))
        assertTrue(result.contains("app/src/main/java/com/app/pocketcalc/MainActivity.kt"))
        assertTrue(result.contains("val appName = \"PocketCalc\""))
        assertTrue(result.contains("val pkg = \"com.app.pocketcalc\""))
        assertTrue(result.contains("Color(0xFF4F46E5)"))
        assertTrue(result.contains("Color(0xFF0EA5E9)"))
        assertTrue(result.contains("val iconBg = \"#EEF2FF\""))
        assertTrue(result.contains("val updater = true"))
        assertTrue(result.contains("val force = false"))
        assertTrue(result.contains("val offline = true"))
        assertTrue(result.contains("val nav = \"BOTTOM_BAR\""))
        assertTrue(result.contains("val updateTitle = \"Update Available\""))
        assertFalse(result.contains("{{"))
    }

    @Test
    fun defaultTemplateRepo_matchesSupinoRatcher() {
        val defaults = GitHubCredentials()
        assertEquals("ahsantcr/SupinoRatcher", GitHubCredentials.DEFAULT_TEMPLATE_REPO)
        assertEquals("ahsantcr/TeriBono", BuildConfig.GITHUB_REPO)
        assertEquals("app123456", defaults.storePassword)
        assertEquals("releasekey", defaults.keyAlias)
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
    fun gitHubEngine_replacesExtraAppConfigPlaceholders() {
        val engine = GitHubEngine()
        val config = AppProjectConfig(
            appName = "QuickWeb",
            packageName = "com.app.quickweb",
            repoName = "quickweb-android",
            versionName = "2.1.0",
            updateDialogTitle = "New Release Ready",
            enableWebView = true,
            appUrl = "https://example.org"
        )
        val template = "{{VERSION_NAME}}|{{UPDATE_DIALOG_TITLE}}|{{ENABLE_WEBVIEW}}|{{APP_URL}}"
        assertEquals(
            "2.1.0|New Release Ready|true|https://example.org",
            engine.applyPlaceholders(template, config, "ahsantcr")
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
