package com.teribono.ahsantcr.data

import com.teribono.ahsantcr.model.AppMode
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.ButtonStyle
import com.teribono.ahsantcr.model.ContentDensity
import com.teribono.ahsantcr.model.CurrencySymbol
import com.teribono.ahsantcr.model.FontStyle
import com.teribono.ahsantcr.model.GestureSide
import com.teribono.ahsantcr.model.HeaderStyle
import com.teribono.ahsantcr.model.HomeBlockType
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.ListLayoutMode
import com.teribono.ahsantcr.model.ModeExtraKeys
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.PageTransition
import com.teribono.ahsantcr.model.QuickActionItem
import com.teribono.ahsantcr.model.ScreenTabConfig
import com.teribono.ahsantcr.model.ThemePreset
import com.teribono.ahsantcr.model.UiSkin
import com.teribono.ahsantcr.model.UniversalItemConfig
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Pure-Kotlin JSON encoders for template placeholders so plain JVM tests
 * never touch unmocked org.json stubs.
 */
object StudioPayloadJson {
    fun escapeJson(raw: String): String = buildString(raw.length + 8) {
        for (ch in raw) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> {
                    if (ch.code < 0x20) append("\\u%04x".format(ch.code))
                    else append(ch)
                }
            }
        }
    }

    private fun q(raw: String): String = "\"${escapeJson(raw)}\""

    fun encodeQuickActions(items: List<QuickActionItem>): String {
        if (items.isEmpty()) return "[]"
        return items.joinToString(prefix = "[", postfix = "]", separator = ",") { item ->
            """{"label":${q(item.label)},"iconName":${q(item.iconName)},"url":${q(item.url)}}"""
        }
    }

    fun encodeScreens(screens: List<ScreenTabConfig>): String {
        val list = if (screens.isEmpty()) AppProjectConfig.defaultScreens() else screens
        return list.joinToString(prefix = "[", postfix = "]", separator = ",") { tab ->
            """{"title":${q(tab.title)},"iconName":${q(tab.iconName)},"mode":${q(tab.mode.name)},"url":${q(tab.url)},"dataUrl":${q(tab.dataUrl)}}"""
        }
    }

    fun encodeUniversalItems(items: List<UniversalItemConfig>): String {
        if (items.isEmpty()) return "[]"
        return items.joinToString(prefix = "[", postfix = "]", separator = ",") { item ->
            val opts = item.options.joinToString(prefix = "[", postfix = "]", separator = ",") { q(it) }
            """{"id":${q(item.id)},"title":${q(item.title)},"subtitle":${q(item.subtitle)},"category":${q(item.category)},"body":${q(item.body)},"imageUrl":${q(item.imageUrl)},"badge":${q(item.badge)},"price":${q(item.price)},"options":$opts,"correctIndex":${item.correctIndex},"explanation":${q(item.explanation)}}"""
        }
    }

    fun encodeModeExtras(extras: Map<String, String>): String {
        if (extras.isEmpty()) return "{}"
        return extras.entries
            .sortedBy { it.key }
            .joinToString(prefix = "{", postfix = "}", separator = ",") { (k, v) ->
                "${q(k)}:${q(v)}"
            }
    }
}

/**
 * Shared JSON serializer/deserializer for AppProjectConfig used by
 * EncryptedSharedPreferences auto-saved drafts, Saved Projects History,
 * and JSON Config Export/Import (compatible with Owner Studio exports).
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

        // Visual Skin, Theme Preset, Geometry & Typography
        put("themePreset", config.themePreset.name)
        put("uiSkin", config.uiSkin.name)
        put("headerStyle", config.headerStyle.name)
        put("fontStyle", config.fontStyle.name)
        put("listLayoutMode", config.listLayoutMode.name)
        put("buttonStyle", config.buttonStyle.name)
        put("cardCornerDp", config.cardCornerDp)
        put("cardElevationDp", config.cardElevationDp)
        put("contentDensity", config.contentDensity.name)
        put("primaryColorHex", config.primaryColorHex)
        put("accentColorHex", config.accentColorHex)

        // Launcher Icon
        put("iconBgHex", config.iconBgColorHex)
        put("iconForegroundColorHex", config.iconForegroundHex)
        put("iconType", config.iconType.name)
        put("iconMonogram", config.iconMonogram)
        put("iconSymbol", config.iconSymbol.name)
        put("iconSymbolIndex", config.iconSymbol.ordinal)

        // Navigation, Blocks & Custom Tabs
        put("navStyle", config.navigationStyle.name)
        put("pageTransition", config.pageTransition.name)
        put("customHomeTab", config.customHomeTab)
        put("customExtraTab", config.customExtraTab)
        put("customSettingsTab", config.customSettingsTab)
        put("homeBlocksOrder", config.activeHomeBlocks.joinToString(",") { it.name })
        put("homeBlocksFullOrder", config.homeBlocksOrder.joinToString(",") { it.name })
        put("disabledHomeBlocks", config.disabledHomeBlocks.joinToString(",") { it.name })
        put("quickActionsJson", StudioPayloadJson.encodeQuickActions(config.quickActions))
        put("screensConfigJson", StudioPayloadJson.encodeScreens(config.customScreens))

        // Widget Visibility Matrix
        put("showHeaderBanner", config.showHeaderBanner)
        put("showCategoryChips", config.showCategoryChips)
        put("showSearchBar", config.showSearchBar)
        put("showItemImages", config.showItemImages)
        put("showShareButton", config.showShareButton)
        put("showCopyButton", config.showCopyButton)
        put("showFavoriteButton", config.showFavoriteButton)
        put("showFabAddButton", config.showFabAddButton)
        put("allowUserAddItems", config.showFabAddButton)
        put("gridColumns", config.gridColumns)

        // App Mode, Real Content & Behavioral Controls
        put("appMode", config.appMode.name)
        put("appUrl", config.appUrl)
        put("appDataUrl", config.appDataUrl)
        put("whatsappNumber", config.whatsappNumber)
        val encodedItems = if (config.starterItems.isNotEmpty()) {
            StudioPayloadJson.encodeUniversalItems(config.starterItems)
        } else {
            config.legacyInitialItemsJson
        }
        put("initialItemsJson", encodedItems)
        put("emptyStateTitle", config.emptyStateTitle)
        put("emptyStateSubtitle", config.emptyStateSubtitle)
        put("primaryActionText", config.primaryActionText)
        put("brightnessGestureSide", config.brightnessGestureSide.name)
        put("volumeGestureSide", config.volumeGestureSide.name)
        put("doubleTapSeekSec", config.doubleTapSeekSec)
        put("enableSpeedControl", config.enableSpeedControl)
        put("autoPlayNext", config.autoPlayNext)
        put("loopPlayback", config.loopPlayback)
        put("enableAdBlocker", config.enableAdBlocker)
        put("enablePullRefresh", config.enablePullRefresh)
        put("showWebControls", config.showWebControls)
        put("enableDesktopMode", config.enableDesktopMode)
        put("quizTimerSeconds", config.quizTimerSeconds)
        put("shuffleQuestions", config.shuffleQuestions)
        put("showExplanationAfterAnswer", config.showExplanationAfterAnswer)
        put("enableHapticsSound", config.enableHapticsSound)
        put("currencySymbol", config.currencySymbol.symbol)
        put("orderMessageTemplate", config.orderMessageTemplate)
        put("defaultTasbeehTarget", config.defaultTasbeehTarget)
        put("dailyWaterGoalMl", config.dailyWaterGoalMl)
        put("modeExtrasJson", StudioPayloadJson.encodeModeExtras(config.mergedModeExtras()))

        // Ecosystem, Security & Monetization
        put("enableOnboarding", config.enableOnboarding)
        put("enableUpdater", config.enableAutoUpdater)
        put("forceUpdate", config.enableForceUpdate)
        put("updateDialogTitle", config.updateDialogTitle)
        put("enableOfflineBanner", config.enableOfflineBanner)
        put("appLockPin", config.appLockPin)
        put("ownerAdminPin", config.ownerAdminPin)
        put("promoBannerImage", config.promoBannerImage)
        put("promoBannerLink", config.promoBannerLink)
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

        val legacyGridCols = obj.optInt("gridColumns", 2)
        val fallbackLayout = when (legacyGridCols) {
            3 -> ListLayoutMode.GRID_3
            2 -> if (obj.has("gridColumns")) ListLayoutMode.GRID_2 else ListLayoutMode.LIST
            else -> ListLayoutMode.LIST
        }
        val listLayoutMode = parseEnum(obj.optString("listLayoutMode"), fallbackLayout)

        val (blocksOrder, disabledBlocks) = parseHomeBlocks(obj)
        val quickActions = parseQuickActions(obj.optString("quickActionsJson"))
        val customScreens = parseScreens(obj.optString("screensConfigJson"))
        val rawItemsJson = obj.optString("initialItemsJson")
        val parsedStarterItems = parseStarterItems(rawItemsJson)
        val legacyRawItems = if (parsedStarterItems.isEmpty() && rawItemsJson.isNotBlank()) rawItemsJson else ""
        val parsedThemePreset = parseEnum(obj.optString("themePreset"), ThemePreset.CUSTOM)
        val parsedExtras = parseModeExtras(obj, parsedThemePreset)
        val resolvedThemePreset = parseEnum(
            parsedExtras[ModeExtraKeys.THEME_PRESET].orEmpty(),
            parsedThemePreset
        )

        val showFab = when {
            obj.has("showFabAddButton") -> obj.optBoolean("showFabAddButton", true)
            obj.has("allowUserAddItems") -> obj.optBoolean("allowUserAddItems", true)
            else -> true
        }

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
            themePreset = resolvedThemePreset,
            uiSkin = parseEnum(obj.optString("uiSkin"), UiSkin.SOFT_ELEVATED),
            headerStyle = parseEnum(obj.optString("headerStyle"), HeaderStyle.COMPACT_LOGO),
            fontStyle = parseEnum(obj.optString("fontStyle"), FontStyle.MODERN_SANS),
            listLayoutMode = listLayoutMode,
            buttonStyle = parseEnum(obj.optString("buttonStyle"), ButtonStyle.ROUNDED),
            cardCornerDp = obj.optInt("cardCornerDp", 18).coerceIn(0, 32),
            cardElevationDp = obj.optInt("cardElevationDp", 2).coerceIn(0, 12),
            contentDensity = parseEnum(obj.optString("contentDensity"), ContentDensity.COMFORTABLE),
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
            navigationStyle = parseEnum(obj.optString("navStyle"), NavigationStyle.FLOATING_PILL),
            pageTransition = parseEnum(obj.optString("pageTransition"), PageTransition.FADE_SCALE),
            customHomeTab = obj.optString("customHomeTab", "Home").ifBlank { "Home" },
            customExtraTab = obj.optString("customExtraTab", "Explore").ifBlank { "Explore" },
            customSettingsTab = obj.optString("customSettingsTab", "Settings").ifBlank { "Settings" },
            homeBlocksOrder = blocksOrder,
            disabledHomeBlocks = disabledBlocks,
            quickActions = quickActions,
            customScreens = customScreens,
            showHeaderBanner = obj.optBoolean("showHeaderBanner", true),
            showCategoryChips = obj.optBoolean("showCategoryChips", true),
            showSearchBar = obj.optBoolean("showSearchBar", true),
            showItemImages = obj.optBoolean("showItemImages", true),
            showShareButton = obj.optBoolean("showShareButton", true),
            showCopyButton = obj.optBoolean("showCopyButton", true),
            showFavoriteButton = obj.optBoolean("showFavoriteButton", true),
            showFabAddButton = showFab,
            appMode = appMode,
            appUrl = obj.optString("appUrl"),
            appDataUrl = obj.optString("appDataUrl"),
            whatsappNumber = obj.optString("whatsappNumber"),
            starterItems = parsedStarterItems,
            legacyInitialItemsJson = legacyRawItems,
            emptyStateTitle = obj.optString("emptyStateTitle", "Nothing Here Yet").ifBlank { "Nothing Here Yet" },
            emptyStateSubtitle = obj.optString("emptyStateSubtitle", "Tap + to add your first item")
                .ifBlank { "Tap + to add your first item" },
            primaryActionText = obj.optString("primaryActionText", "Open").ifBlank { "Open" },
            brightnessGestureSide = parseEnum(obj.optString("brightnessGestureSide"), GestureSide.LEFT),
            volumeGestureSide = parseEnum(obj.optString("volumeGestureSide"), GestureSide.RIGHT),
            doubleTapSeekSec = obj.optInt("doubleTapSeekSec", 10).takeIf { it in listOf(0, 5, 10, 15) } ?: 10,
            enableSpeedControl = obj.optBoolean("enableSpeedControl", true),
            autoPlayNext = obj.optBoolean("autoPlayNext", true),
            loopPlayback = obj.optBoolean("loopPlayback", false),
            enableAdBlocker = obj.optBoolean("enableAdBlocker", true),
            enablePullRefresh = obj.optBoolean("enablePullRefresh", true),
            showWebControls = obj.optBoolean("showWebControls", true),
            enableDesktopMode = obj.optBoolean("enableDesktopMode", false),
            quizTimerSeconds = obj.optInt("quizTimerSeconds", 20).takeIf { it in listOf(0, 15, 20, 30) } ?: 20,
            shuffleQuestions = obj.optBoolean("shuffleQuestions", true),
            showExplanationAfterAnswer = obj.optBoolean("showExplanationAfterAnswer", true),
            enableHapticsSound = obj.optBoolean("enableHapticsSound", true),
            currencySymbol = CurrencySymbol.fromStored(obj.optString("currencySymbol", "Rs")),
            orderMessageTemplate = obj.optString(
                "orderMessageTemplate",
                "Hello! I would like to order:"
            ).ifBlank { "Hello! I would like to order:" },
            defaultTasbeehTarget = obj.optInt("defaultTasbeehTarget", 33)
                .takeIf { it in listOf(33, 99, 100, 1000) } ?: 33,
            dailyWaterGoalMl = obj.optInt("dailyWaterGoalMl", 2500)
                .takeIf { it in listOf(2000, 2500, 3000) } ?: 2500,
            modeExtras = parsedExtras,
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
            enableOfflineBanner = obj.optBoolean("enableOfflineBanner", false),
            appLockPin = obj.optString("appLockPin").filter { it.isDigit() }.take(4),
            ownerAdminPin = obj.optString("ownerAdminPin", "1234").filter { it.isDigit() }.take(4)
                .ifBlank { "1234" },
            promoBannerImage = obj.optString("promoBannerImage"),
            promoBannerLink = obj.optString("promoBannerLink"),
            remoteConfigUrl = obj.optString("remoteConfigUrl")
        )
    }

    private fun parseModeExtras(obj: JSONObject, themePreset: ThemePreset): Map<String, String> {
        val merged = ModeExtraKeys.defaultExtras(themePreset).toMutableMap()
        val rawStr = obj.optString("modeExtrasJson")
        val extrasObj = when {
            obj.optJSONObject("modeExtras") != null -> obj.optJSONObject("modeExtras")
            rawStr.isNotBlank() -> runCatching { JSONObject(rawStr) }.getOrNull()
            else -> null
        }
        if (extrasObj != null) {
            val keys = extrasObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val rawVal = extrasObj.opt(key)
                if (rawVal != null && rawVal != JSONObject.NULL) {
                    merged[key] = rawVal.toString()
                }
            }
        }
        return merged
    }

    private fun parseHomeBlocks(obj: JSONObject): Pair<List<HomeBlockType>, Set<HomeBlockType>> {
        val fullRaw = obj.optString("homeBlocksFullOrder")
        val activeRaw = obj.optString("homeBlocksOrder")
        val disabledRaw = obj.optString("disabledHomeBlocks")

        val parsedFull = parseBlockList(fullRaw)
        val parsedActive = parseBlockList(activeRaw)
        val parsedDisabled = parseBlockList(disabledRaw).toSet()

        if (parsedFull.isNotEmpty()) {
            val complete = parsedFull + HomeBlockType.DEFAULT_ORDER.filterNot { it in parsedFull }
            return complete to parsedDisabled
        }
        if (parsedActive.isNotEmpty()) {
            val complete = parsedActive + HomeBlockType.DEFAULT_ORDER.filterNot { it in parsedActive }
            val inferredDisabled = HomeBlockType.DEFAULT_ORDER.filterNot { it in parsedActive }.toSet()
            return complete to inferredDisabled
        }
        return HomeBlockType.DEFAULT_ORDER to emptySet()
    }

    private fun parseBlockList(raw: String): List<HomeBlockType> {
        if (raw.isBlank()) return emptyList()
        return raw.split(",")
            .mapNotNull { token ->
                val cleaned = token.trim().uppercase()
                runCatching { HomeBlockType.valueOf(cleaned) }.getOrNull()
            }
            .distinct()
    }

    private fun parseQuickActions(raw: String): List<QuickActionItem> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val label = item.optString("label").trim()
                    if (label.isBlank()) continue
                    add(
                        QuickActionItem(
                            label = label,
                            iconName = item.optString("iconName", "link").ifBlank { "link" },
                            url = item.optString("url")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseScreens(raw: String): List<ScreenTabConfig> {
        if (raw.isBlank()) return AppProjectConfig.defaultScreens()
        val parsed = runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    if (size >= 5) break
                    val item = arr.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    if (title.isBlank()) continue
                    add(
                        ScreenTabConfig(
                            title = title,
                            iconName = item.optString("iconName", "explore").ifBlank { "explore" },
                            mode = parseEnum(item.optString("mode"), AppMode.DASHBOARD),
                            url = item.optString("url"),
                            dataUrl = item.optString("dataUrl")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
        return if (parsed.isEmpty()) AppProjectConfig.defaultScreens() else parsed
    }

    private fun parseStarterItems(raw: String): List<UniversalItemConfig> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val title = item.optString("title").ifBlank { item.optString("name") }.trim()
                    if (title.isBlank()) continue
                    val optsArr = item.optJSONArray("options")
                    val options = buildList {
                        if (optsArr != null) {
                            for (j in 0 until optsArr.length()) {
                                val opt = optsArr.optString(j).trim()
                                if (opt.isNotBlank()) add(opt)
                            }
                        }
                    }
                    add(
                        UniversalItemConfig(
                            id = item.optString("id").ifBlank { UUID.randomUUID().toString() },
                            title = title,
                            subtitle = item.optString("subtitle"),
                            category = item.optString("category"),
                            body = item.optString("body"),
                            imageUrl = item.optString("imageUrl"),
                            badge = item.optString("badge"),
                            price = item.optString("price"),
                            options = options,
                            correctIndex = item.optInt("correctIndex", 0).coerceAtLeast(0),
                            explanation = item.optString("explanation")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String, fallback: T): T =
        if (raw.isBlank()) fallback else runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
}
