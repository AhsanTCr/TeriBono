package com.teribono.ahsantcr.data

import com.teribono.ahsantcr.model.AppMode
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.CurrencySymbol
import com.teribono.ahsantcr.model.FontStyle
import com.teribono.ahsantcr.model.GestureSide
import com.teribono.ahsantcr.model.HeaderStyle
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.UiSkin
import org.json.JSONObject

/**
 * Shared JSON serializer/deserializer for AppProjectConfig used by
 * EncryptedSharedPreferences auto-saved drafts, Saved Projects History,
 * and JSON Config Export/Import.
 */
object AppProjectConfigJson {

    fun toJson(config: AppProjectConfig): JSONObject = JSONObject().apply {
        // Identity & White-Label
        put("appName", config.appName)
        put("packageName", config.packageName)
        put("newRepoName", config.repoName)
        put("versionName", config.versionName)
        put("isPrivateRepo", config.isPrivateRepo)
        put("brandTagline", config.brandTagline)
        put("developerName", config.developerName)
        put("contactEmail", config.contactEmail)
        put("socialUrl", config.socialUrl)
        put("privacyUrl", config.privacyUrl)

        // Visual Skin, Typography & Icon
        put("uiSkin", config.uiSkin.name)
        put("headerStyle", config.headerStyle.name)
        put("fontStyle", config.fontStyle.name)
        put("primaryColorHex", config.primaryColorHex)
        put("accentColorHex", config.accentColorHex)
        put("iconBgHex", config.iconBgColorHex)
        put("iconForegroundColorHex", config.iconForegroundHex)
        put("iconType", config.iconType.name)
        put("iconMonogram", config.iconMonogram)
        put("iconSymbol", config.iconSymbol.name)
        put("iconSymbolIndex", config.iconSymbol.ordinal)
        put("navStyle", config.navigationStyle.name)
        put("customHomeTab", config.customHomeTab)
        put("customExtraTab", config.customExtraTab)
        put("customSettingsTab", config.customSettingsTab)

        // App Mode & Deep Customization
        put("appMode", config.appMode.name)
        put("appUrl", config.appUrl)
        put("appDataUrl", config.appDataUrl)
        put("whatsappNumber", config.whatsappNumber)
        put("initialItemsJson", config.initialItemsJson)
        put("brightnessGestureSide", config.brightnessGestureSide.name)
        put("volumeGestureSide", config.volumeGestureSide.name)
        put("doubleTapSeekSec", config.doubleTapSeekSec)
        put("enableSpeedControl", config.enableSpeedControl)
        put("enableAdBlocker", config.enableAdBlocker)
        put("enablePullRefresh", config.enablePullRefresh)
        put("showWebControls", config.showWebControls)
        put("gridColumns", config.gridColumns)
        put("cardCornerDp", config.cardCornerDp)
        put("showSearchBar", config.showSearchBar)
        put("allowUserAddItems", config.allowUserAddItems)
        put("quizTimerSeconds", config.quizTimerSeconds)
        put("enableHapticsSound", config.enableHapticsSound)
        put("currencySymbol", config.currencySymbol.symbol)

        // System & Ecosystem Modules
        put("enableOnboarding", config.enableOnboarding)
        put("enableUpdater", config.enableAutoUpdater)
        put("forceUpdate", config.enableForceUpdate)
        put("updateDialogTitle", config.updateDialogTitle)
        put("enableOfflineBanner", config.enableOfflineBanner)
        put("remoteConfigUrl", config.remoteConfigUrl)
    }

    fun fromJson(obj: JSONObject): AppProjectConfig {
        val symbolFromName = obj.optString("iconSymbol").takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { IconSymbol.valueOf(raw) }.getOrNull()
        }
        val symbolFromIndex = if (obj.has("iconSymbolIndex")) {
            IconSymbol.entries.getOrNull(obj.optInt("iconSymbolIndex", 0))
        } else null
        val iconSymbol = symbolFromName ?: symbolFromIndex ?: IconSymbol.BOLT

        val legacyEnableWebView = obj.optBoolean("enableWebView", false)
        val defaultMode = if (legacyEnableWebView) AppMode.WEBVIEW else AppMode.DASHBOARD
        val appMode = parseEnum(obj.optString("appMode"), defaultMode)

        return AppProjectConfig(
            appName = obj.optString("appName", "PulseNotes"),
            packageName = obj.optString("packageName", "com.app.pulsenotes"),
            repoName = obj.optString("newRepoName").ifBlank {
                obj.optString("repoName", "pulsenotes-android")
            },
            versionName = obj.optString("versionName", "1.0.0").ifBlank { "1.0.0" },
            isPrivateRepo = obj.optBoolean("isPrivateRepo", false),
            brandTagline = obj.optString("brandTagline"),
            developerName = obj.optString("developerName"),
            contactEmail = obj.optString("contactEmail"),
            socialUrl = obj.optString("socialUrl"),
            privacyUrl = obj.optString("privacyUrl"),
            uiSkin = parseEnum(obj.optString("uiSkin"), UiSkin.SOFT_ELEVATED),
            headerStyle = parseEnum(obj.optString("headerStyle"), HeaderStyle.COMPACT_LOGO),
            fontStyle = parseEnum(obj.optString("fontStyle"), FontStyle.MODERN_SANS),
            primaryColorHex = obj.optString("primaryColorHex", "#4F46E5").ifBlank { "#4F46E5" },
            accentColorHex = obj.optString("accentColorHex", "#0EA5E9").ifBlank { "#0EA5E9" },
            iconBgColorHex = obj.optString("iconBgHex").ifBlank {
                obj.optString("iconBgColorHex", "#EEF2FF").ifBlank { "#EEF2FF" }
            },
            iconForegroundHex = obj.optString("iconForegroundColorHex").ifBlank {
                obj.optString("iconForegroundHex", "#4F46E5").ifBlank { "#4F46E5" }
            },
            iconType = parseEnum(obj.optString("iconType"), IconType.MONOGRAM),
            iconMonogram = obj.optString("iconMonogram", "PN").ifBlank { "PN" },
            iconSymbol = iconSymbol,
            navigationStyle = parseEnum(obj.optString("navStyle"), NavigationStyle.BOTTOM_BAR),
            customHomeTab = obj.optString("customHomeTab", "Home").ifBlank { "Home" },
            customExtraTab = obj.optString("customExtraTab", "Explore").ifBlank { "Explore" },
            customSettingsTab = obj.optString("customSettingsTab", "Settings").ifBlank { "Settings" },
            appMode = appMode,
            appUrl = obj.optString("appUrl"),
            appDataUrl = obj.optString("appDataUrl"),
            whatsappNumber = obj.optString("whatsappNumber"),
            initialItemsJson = obj.optString("initialItemsJson"),
            brightnessGestureSide = parseEnum(obj.optString("brightnessGestureSide"), GestureSide.LEFT),
            volumeGestureSide = parseEnum(obj.optString("volumeGestureSide"), GestureSide.RIGHT),
            doubleTapSeekSec = obj.optInt("doubleTapSeekSec", 10).takeIf { it in listOf(0, 5, 10, 15) } ?: 10,
            enableSpeedControl = obj.optBoolean("enableSpeedControl", true),
            enableAdBlocker = obj.optBoolean("enableAdBlocker", true),
            enablePullRefresh = obj.optBoolean("enablePullRefresh", true),
            showWebControls = obj.optBoolean("showWebControls", true),
            gridColumns = obj.optInt("gridColumns", 2).coerceIn(1, 3),
            cardCornerDp = obj.optInt("cardCornerDp", 16).takeIf { it in listOf(8, 16, 24) } ?: 16,
            showSearchBar = obj.optBoolean("showSearchBar", true),
            allowUserAddItems = obj.optBoolean("allowUserAddItems", true),
            quizTimerSeconds = obj.optInt("quizTimerSeconds", 20).takeIf { it in listOf(0, 15, 20, 30) } ?: 20,
            enableHapticsSound = obj.optBoolean("enableHapticsSound", true),
            currencySymbol = CurrencySymbol.fromStored(obj.optString("currencySymbol", "$")),
            enableOnboarding = obj.optBoolean("enableOnboarding", true),
            enableAutoUpdater = if (obj.has("enableUpdater")) {
                obj.optBoolean("enableUpdater", true)
            } else {
                obj.optBoolean("enableAutoUpdater", true)
            },
            enableForceUpdate = if (obj.has("forceUpdate")) {
                obj.optBoolean("forceUpdate", false)
            } else {
                obj.optBoolean("enableForceUpdate", false)
            },
            updateDialogTitle = obj.optString("updateDialogTitle", "Update Available")
                .ifBlank { "Update Available" },
            enableOfflineBanner = obj.optBoolean("enableOfflineBanner", true),
            remoteConfigUrl = obj.optString("remoteConfigUrl")
        )
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String, fallback: T): T =
        if (raw.isBlank()) fallback else runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
}
