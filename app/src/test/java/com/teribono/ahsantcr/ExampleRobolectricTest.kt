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
import com.teribono.ahsantcr.model.ModeExtraKeys
import com.teribono.ahsantcr.model.ThemePreset
import com.teribono.ahsantcr.model.UiSkin
import com.teribono.ahsantcr.github.GitHubEngine
import com.teribono.ahsantcr.utils.KeystoreGenerator
import com.teribono.ahsantcr.utils.LauncherIconGenerator
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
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
            themePreset = ThemePreset.CYBER_NEON,
            uiSkin = UiSkin.BOLD_CONTRAST,
            headerStyle = HeaderStyle.CENTER_MINIMAL,
            fontStyle = FontStyle.TECH_MONO,
            listLayoutMode = com.teribono.ahsantcr.model.ListLayoutMode.GRID_3,
            buttonStyle = com.teribono.ahsantcr.model.ButtonStyle.PILL,
            cardCornerDp = 24,
            cardElevationDp = 6,
            contentDensity = com.teribono.ahsantcr.model.ContentDensity.SPACIOUS,
            iconType = IconType.SYMBOL,
            iconSymbol = IconSymbol.FLAME,
            navigationStyle = com.teribono.ahsantcr.model.NavigationStyle.FLOATING_PILL,
            pageTransition = com.teribono.ahsantcr.model.PageTransition.SLIDE_HORIZONTAL,
            customHomeTab = "Decks",
            customExtraTab = "Stats",
            customSettingsTab = "Prefs",
            homeBlocksOrder = listOf(
                com.teribono.ahsantcr.model.HomeBlockType.SEARCH,
                com.teribono.ahsantcr.model.HomeBlockType.BANNER,
                com.teribono.ahsantcr.model.HomeBlockType.QUICK_ACTIONS,
                com.teribono.ahsantcr.model.HomeBlockType.CATEGORIES,
                com.teribono.ahsantcr.model.HomeBlockType.FEATURED_CAROUSEL,
                com.teribono.ahsantcr.model.HomeBlockType.MAIN_CONTENT,
                com.teribono.ahsantcr.model.HomeBlockType.PROMO_BANNER
            ),
            disabledHomeBlocks = setOf(com.teribono.ahsantcr.model.HomeBlockType.PROMO_BANNER),
            quickActions = listOf(com.teribono.ahsantcr.model.QuickActionItem("Help", "mail", "mailto:hi@studydeck.io")),
            customScreens = listOf(
                com.teribono.ahsantcr.model.ScreenTabConfig("Decks", "star", AppMode.QUIZ, "", "")
            ),
            showCategoryChips = false,
            showCopyButton = false,
            appMode = AppMode.QUIZ,
            starterItems = listOf(
                com.teribono.ahsantcr.model.UniversalItemConfig(
                    id = "q1",
                    title = "2 + 2?",
                    category = "Math",
                    options = listOf("3", "4", "5"),
                    correctIndex = 1,
                    explanation = "Basic addition"
                )
            ),
            quizTimerSeconds = 15,
            shuffleQuestions = false,
            showExplanationAfterAnswer = true,
            enableHapticsSound = false,
            currencySymbol = CurrencySymbol.SAR,
            defaultTasbeehTarget = 1000,
            dailyWaterGoalMl = 3000,
            modeExtras = ModeExtraKeys.defaultExtras(ThemePreset.CYBER_NEON) + mapOf(
                ModeExtraKeys.APP_LANGUAGE to "UR",
                ModeExtraKeys.FREE_DELIVERY_THRESHOLD to "2000",
                ModeExtraKeys.POLL_QUESTION to "Best deck?"
            ),
            enableOnboarding = false,
            appLockPin = "2468",
            ownerAdminPin = "9999",
            promoBannerImage = "https://studydeck.io/ad.png",
            promoBannerLink = "https://studydeck.io/pro",
            remoteConfigUrl = "https://studydeck.io/notice.json"
        )

        val singleJson = AppProjectConfigJson.toJson(original)
        val restored = AppProjectConfigJson.fromJson(singleJson)
        assertEquals(original, restored)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val historyRepo = com.teribono.ahsantcr.data.ProjectHistoryRepository(context)
        val imported = historyRepo.importJson(singleJson.toString(2))
        assertTrue(imported.isSuccess)
        assertEquals(1, imported.getOrThrow())
        assertEquals(1000, historyRepo.loadProjects().first().config.defaultTasbeehTarget)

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

    @Test
    fun `verifyConnection calls user first then public template repo`() = runBlocking {
        val requestedUrls = mutableListOf<String>()
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                requestedUrls.add(url)
                val body = when {
                    url == "https://api.github.com/user" -> """{"login":"otheruser"}"""
                    url == "https://api.github.com/repos/ahsantcr/SupinoRatcher" -> """{"full_name":"ahsantcr/SupinoRatcher"}"""
                    else -> """{"message":"Unexpected URL: $url"}"""
                }
                val code = if (url.endsWith("/user") || url.endsWith("/repos/ahsantcr/SupinoRatcher")) 200 else 404
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val engine = GitHubEngine(mockClient)
        val result = engine.verifyConnection(token = "ghp_test123", templateRepo = "SupinoRatcher")

        assertTrue(result.isSuccess)
        val verified = result.getOrThrow()
        assertEquals("otheruser", verified.login)
        assertEquals("ahsantcr/SupinoRatcher", verified.templateSlug)
        assertEquals("Connected as @otheruser", verified.message)
        assertEquals(
            listOf(
                "https://api.github.com/user",
                "https://api.github.com/repos/ahsantcr/SupinoRatcher"
            ),
            requestedUrls
        )
    }

    @Test
    fun `generateRepositoryFromTemplate targets template owner and sets body owner to authenticated user`() {
        var capturedUrl = ""
        var capturedMethod = ""
        var capturedBody = ""
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedUrl = req.url.toString()
                capturedMethod = req.method
                val buffer = Buffer()
                req.body?.writeTo(buffer)
                capturedBody = buffer.readUtf8()
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(201)
                    .message("Created")
                    .body("""{"html_url":"https://github.com/otheruser/my-new-app"}""".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val engine = GitHubEngine(mockClient)
        val htmlUrl = engine.generateRepositoryFromTemplate(
            githubToken = "ghp_test123",
            templateOwner = "ahsantcr",
            templateRepoName = "SupinoRatcher",
            targetOwner = "otheruser",
            newRepoName = "my-new-app",
            isPrivateRepo = true
        )

        assertEquals("POST", capturedMethod)
        assertEquals("https://api.github.com/repos/ahsantcr/SupinoRatcher/generate", capturedUrl)
        val payload = JSONObject(capturedBody)
        assertEquals("otheruser", payload.getString("owner"))
        assertEquals("my-new-app", payload.getString("name"))
        assertTrue(payload.getBoolean("private"))
        assertEquals("https://github.com/otheruser/my-new-app", htmlUrl)
    }
}
