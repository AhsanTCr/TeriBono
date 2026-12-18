package com.teribono.ahsantcr

import com.teribono.ahsantcr.github.GitHubEngine
import com.teribono.ahsantcr.github.SealedBoxCrypto
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.updater.SelfUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TeriBonoUnitTest {

    @Test
    fun gitHubEngine_replacesAllTemplatePlaceholdersCorrectly() {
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
            enableForceUpdate = false
        )

        val template = """
            package com.template.app
            val appName = "{{APP_NAME}}"
            val pkg = "{{PACKAGE_NAME}}"
            val primary = Color({{PRIMARY_COLOR_HEX}})
            val accent = Color({{ACCENT_COLOR_HEX}})
            val iconBg = "{{ICON_BG_HEX}}"
            val updater = {{ENABLE_UPDATER}}
            val force = {{FORCE_UPDATE}}
            val nav = "{{NAV_STYLE}}"
        """.trimIndent()

        val result = engine.applyPlaceholders(template, config, "ahsantcr")

        assertTrue(result.contains("package com.app.pocketcalc"))
        assertTrue(result.contains("val appName = \"PocketCalc\""))
        assertTrue(result.contains("val pkg = \"com.app.pocketcalc\""))
        assertTrue(result.contains("Color(0xFF4F46E5)"))
        assertTrue(result.contains("Color(0xFF0EA5E9)"))
        assertTrue(result.contains("val iconBg = \"#EEF2FF\""))
        assertTrue(result.contains("val updater = true"))
        assertTrue(result.contains("val force = false"))
        assertTrue(result.contains("val nav = \"BOTTOM_BAR\""))
        assertFalse(result.contains("{{"))
    }

    @Test
    fun selfUpdateChecker_comparesSemanticVersionsCorrectly() {
        assertTrue(SelfUpdateChecker.isNewerVersion("1.0.1", "1.0.0"))
        assertTrue(SelfUpdateChecker.isNewerVersion("1.1.0", "1.0.9"))
        assertFalse(SelfUpdateChecker.isNewerVersion("1.0.0", "1.0.0"))
        assertFalse(SelfUpdateChecker.isNewerVersion("0.9.9", "1.0.0"))
    }

    @Test
    fun sealedBoxCrypto_outputsExpectedSealedEnvelopeLength() {
        val recipientPk = ByteArray(32) { (it + 1).toByte() }
        val secret = "super-secret-password".toByteArray(Charsets.UTF_8)
        val sealed = SealedBoxCrypto.seal(secret, recipientPk)
        assertEquals(32 + 16 + secret.size, sealed.size)
    }
}
