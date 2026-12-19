package com.teribono.ahsantcr

import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import android.util.Base64
import com.teribono.ahsantcr.data.AppProjectConfigJson
import com.teribono.ahsantcr.model.AppMode
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.CurrencySymbol
import com.teribono.ahsantcr.model.FontStyle
import com.teribono.ahsantcr.model.HeaderStyle
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.UiSkin
import com.teribono.ahsantcr.utils.KeystoreGenerator
import com.teribono.ahsantcr.utils.LauncherIconGenerator
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.security.KeyStore
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPublicKey

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read TeriBono app_name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("TeriBono", appName)
    }

    @Test
    fun `generatePkcs12Keystore produces valid reloadable RSA-2048 keystore`() {
        val generated = KeystoreGenerator.generatePkcs12Keystore(
            alias = "releasekey",
            password = "app123456"
        )
        assertTrue(generated.keystoreBase64.isNotBlank())

        val decoded = Base64.decode(generated.keystoreBase64, Base64.NO_WRAP)
        val ks = KeyStore.getInstance("PKCS12")
        ks.load(ByteArrayInputStream(decoded), "app123456".toCharArray())

        assertTrue(ks.containsAlias("releasekey"))
        val key = ks.getKey("releasekey", "app123456".toCharArray())
        assertNotNull(key)

        val cert = ks.getCertificate("releasekey") as X509Certificate
        cert.verify(cert.publicKey)
        assertEquals(2048, (cert.publicKey as RSAPublicKey).modulus.bitLength())
        assertTrue(cert.subjectX500Principal.name.contains("CN=Android Release"))
        assertTrue(cert.subjectX500Principal.name.contains("O=App"))
        assertTrue(cert.subjectX500Principal.name.contains("C=US"))

        val validityYears = (cert.notAfter.time - cert.notBefore.time) / (1000L * 60 * 60 * 24 * 365)
        assertTrue("Expected ~25 years validity, got $validityYears", validityYears in 24..26)
    }

    @Test
    fun `launcher icon generator produces valid 432x432 PNGs`() {
        val monogramPng = LauncherIconGenerator.generateForegroundPng(
            iconType = IconType.MONOGRAM,
            monogram = "TB",
            symbol = IconSymbol.BOLT,
            foregroundHex = "#4F46E5"
        )
        assertTrue(monogramPng.isNotEmpty())
        val monoBmp = BitmapFactory.decodeByteArray(monogramPng, 0, monogramPng.size)
        assertNotNull(monoBmp)
        assertEquals(432, monoBmp.width)
        assertEquals(432, monoBmp.height)

        IconSymbol.entries.forEach { symbol ->
            val symbolPng = LauncherIconGenerator.generateForegroundPng(
                iconType = IconType.SYMBOL,
                monogram = "TB",
                symbol = symbol,
                foregroundHex = "#0EA5E9"
            )
            assertTrue("Empty PNG for $symbol", symbolPng.isNotEmpty())
        }
    }

    @Test
    fun `configJson round-trips all fields and handles legacy json`() {
        val original = AppProjectConfig(
            appName = "StudyDeck",
            packageName = "com.app.studydeck",
            repoName = "studydeck-android",
            versionName = "1.5.2",
            isPrivateRepo = true,
            brandTagline = "Learn daily",
            developerName = "Study Studio",
            contactEmail = "hi@studydeck.io",
            socialUrl = "https://studydeck.io",
            privacyUrl = "https://studydeck.io/privacy",
            uiSkin = UiSkin.BOLD_CONTRAST,
            headerStyle = HeaderStyle.CENTER_MINIMAL,
            fontStyle = FontStyle.TECH_MONO,
            iconType = IconType.SYMBOL,
            iconSymbol = IconSymbol.FLAME,
            customHomeTab = "Decks",
            customExtraTab = "Stats",
            customSettingsTab = "Prefs",
            appMode = AppMode.QUIZ,
            quizTimerSeconds = 15,
            enableHapticsSound = false,
            currencySymbol = CurrencySymbol.SAR,
            cardCornerDp = 24,
            gridColumns = 3,
            enableOnboarding = false,
            remoteConfigUrl = "https://studydeck.io/notice.json"
        )

        val restored = AppProjectConfigJson.fromJson(AppProjectConfigJson.toJson(original))
        assertEquals(original, restored)

        val legacy = JSONObject().apply {
            put("appName", "LegacyWeb")
            put("packageName", "com.app.legacy")
            put("enableWebView", true)
            put("iconBgColorHex", "#112233")
        }
        val legacyConfig = AppProjectConfigJson.fromJson(legacy)
        assertEquals(AppMode.WEBVIEW, legacyConfig.appMode)
        assertEquals("#112233", legacyConfig.iconBgColorHex)
        assertEquals(UiSkin.SOFT_ELEVATED, legacyConfig.uiSkin)
    }
}
