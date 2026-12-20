package com.teribono.ahsantcr.engine

import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.ButtonStyle
import com.teribono.ahsantcr.model.ContentDensity
import com.teribono.ahsantcr.model.CurrencySymbol
import com.teribono.ahsantcr.model.FontStyle
import com.teribono.ahsantcr.model.GestureSide
import com.teribono.ahsantcr.model.HeaderStyle
import com.teribono.ahsantcr.model.ListLayoutMode
import com.teribono.ahsantcr.model.ModeExtraKeys
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.PageTransition
import com.teribono.ahsantcr.model.ThemePreset
import com.teribono.ahsantcr.model.UiSkin

data class SmartCommandResult(
    val config: AppProjectConfig,
    val changes: List<String>
) {
    val summary: String
        get() = if (changes.isEmpty()) "No matching setting found"
        else "Applied: ${changes.joinToString(", ")}"
}

/**
 * Offline rule-based natural-language Smart Command Engine (English & Roman Urdu)
 * modifying AppProjectConfig and V5.0 modeExtras instantaneously with zero API calls.
 */
object SmartCommandParser {

    private val radiusRegex = Regex("""(?:radius|corner|corners|gol)\s*(\d{1,2})\s*(?:dp)?|(\d{1,2})\s*dp""")
    private val freeDeliveryRegex = Regex("""(?:free\s*delivery|muft\s*delivery)\s*(\d{2,6})""")
    private val monthlyBudgetRegex = Regex("""(?:budget\s*limit|monthly\s*budget|limit)\s*(\d{3,8})""")

    fun apply(command: String, current: AppProjectConfig): SmartCommandResult {
        val text = command.trim().lowercase()
        if (text.isBlank()) return SmartCommandResult(current, emptyList())

        var cfg = current
        val changes = mutableListOf<String>()

        fun mark(label: String) {
            if (label !in changes) changes.add(label)
        }

        fun applyPreset(preset: ThemePreset, label: String) {
            cfg = cfg.copy(
                themePreset = preset,
                primaryColorHex = preset.primaryHex,
                accentColorHex = preset.accentHex,
                iconBgColorHex = preset.iconBgHex,
                iconForegroundHex = preset.iconFgHex
            ).withExtra(ModeExtraKeys.THEME_PRESET, preset.name)
            mark(label)
        }

        // 1. V5.0 Theme Presets & Colors (English + Roman Urdu)
        when {
            containsAny(text, "midnight gold", "gold dark", "sunehra") ->
                applyPreset(ThemePreset.MIDNIGHT_GOLD, "Midnight Gold preset")
            containsAny(text, "emerald noor", "emerald", "sabz", "hara", "mint", "forest", "green") ->
                applyPreset(ThemePreset.EMERALD_NOOR, "Emerald theme")
            containsAny(text, "royal indigo", "indigo", "purple", "violet", "jamni") ->
                applyPreset(ThemePreset.ROYAL_INDIGO, "Royal Indigo theme")
            containsAny(text, "sunset coral", "sunset", "coral", "rose", "crimson", "red", "pink", "laal", "gulabi") ->
                applyPreset(ThemePreset.SUNSET_CORAL, "Sunset Coral theme")
            containsAny(text, "nordic slate", "nordic", "slate", "black", "charcoal", "kala", "siyah") ->
                applyPreset(ThemePreset.NORDIC_SLATE, "Nordic Slate theme")
            containsAny(text, "cyber neon", "cyber", "neon") ->
                applyPreset(ThemePreset.CYBER_NEON, "Cyber Neon preset")
            containsAny(text, "desert sand", "desert", "sand", "amber", "orange", "gold", "peela", "narangi") ->
                applyPreset(ThemePreset.DESERT_SAND, "Desert Sand theme")
            containsAny(text, "blue", "sky", "cyan", "ocean", "neela", "asmani") -> {
                cfg = cfg.copy(
                    themePreset = ThemePreset.CUSTOM,
                    primaryColorHex = "#0EA5E9",
                    accentColorHex = "#6366F1",
                    iconBgColorHex = "#E0F2FE",
                    iconForegroundHex = "#0EA5E9"
                ).withExtra(ModeExtraKeys.THEME_PRESET, ThemePreset.CUSTOM.name)
                mark("Sky Blue theme")
            }
        }

        // 2. UI Skins
        when {
            containsAny(text, "glass", "frost", "translucent", "sheesha") -> {
                cfg = cfg.copy(uiSkin = UiSkin.GLASS_MODERN)
                mark("Glass Modern skin")
            }
            containsAny(text, "bold border", "bold", "contrast", "brutal", "thick border", "mota border") -> {
                cfg = cfg.copy(uiSkin = UiSkin.BOLD_CONTRAST)
                mark("Bold Contrast skin")
            }
            containsAny(text, "flat", "clean flat", "wireframe", "sada") -> {
                cfg = cfg.copy(uiSkin = UiSkin.CLEAN_FLAT)
                mark("Clean Flat skin")
            }
            containsAny(text, "elevated", "soft elevated", "soft shadow", "soft skin") -> {
                cfg = cfg.copy(uiSkin = UiSkin.SOFT_ELEVATED)
                mark("Soft Elevated skin")
            }
        }

        // 3. Layout Modes (English + Roman Urdu)
        when {
            containsAny(text, "3 col", "3-col", "3 column", "three column", "teen column", "grid 3", "grid3") -> {
                cfg = cfg.copy(listLayoutMode = ListLayoutMode.GRID_3)
                mark("3-Column Grid")
            }
            containsAny(text, "2 col", "2-col", "2 column", "two column", "do column", "grid 2", "grid2", "grid") -> {
                cfg = cfg.copy(listLayoutMode = ListLayoutMode.GRID_2)
                mark("2-Column Grid")
            }
            containsAny(text, "carousel", "slider", "horizontal") -> {
                cfg = cfg.copy(listLayoutMode = ListLayoutMode.CAROUSEL)
                mark("Carousel layout")
            }
            containsAny(text, "1 col", "1-col", "single column", "list view", "list layout", "aik column", "list") -> {
                cfg = cfg.copy(listLayoutMode = ListLayoutMode.LIST)
                mark("List layout")
            }
        }

        // 4. Card Corner Radius, Buttons & Density
        val radiusMatch = radiusRegex.find(text)
        val explicitRadius = radiusMatch?.groupValues?.drop(1)?.firstOrNull { it.isNotBlank() }?.toIntOrNull()
        if (explicitRadius != null) {
            val clamped = explicitRadius.coerceIn(0, 32)
            cfg = cfg.copy(cardCornerDp = clamped)
            mark("Radius ${clamped}dp")
        } else when {
            containsAny(text, "sharp card", "square card", "boxy", "sharp corners", "no radius", "chokor") -> {
                cfg = cfg.copy(cardCornerDp = 4, cardElevationDp = 0)
                mark("Sharp cards")
            }
            containsAny(text, "round card", "rounded card", "pill card", "extra round", "curvy", "gol card") -> {
                cfg = cfg.copy(cardCornerDp = 24)
                mark("Rounded cards")
            }
        }

        when {
            containsAny(text, "pill button", "pill buttons", "gol button") -> {
                cfg = cfg.copy(buttonStyle = ButtonStyle.PILL)
                mark("Pill buttons")
            }
            containsAny(text, "sharp button", "square button", "sharp buttons", "sharp") -> {
                cfg = cfg.copy(buttonStyle = ButtonStyle.SHARP)
                mark("Sharp buttons")
            }
            containsAny(text, "rounded button", "rounded buttons") -> {
                cfg = cfg.copy(buttonStyle = ButtonStyle.ROUNDED)
                mark("Rounded buttons")
            }
        }

        when {
            containsAny(text, "compact density", "tight", "dense", "chhota") -> {
                cfg = cfg.copy(contentDensity = ContentDensity.COMPACT)
                mark("Compact density")
            }
            containsAny(text, "spacious", "airy", "roomy", "khula") -> {
                cfg = cfg.copy(contentDensity = ContentDensity.SPACIOUS)
                mark("Spacious density")
            }
            containsAny(text, "comfortable density", "normal density") -> {
                cfg = cfg.copy(contentDensity = ContentDensity.COMFORTABLE)
                mark("Comfortable density")
            }
        }

        // 5. Header & Font
        when {
            containsAny(text, "hero header", "greeting header", "big header", "bara header") -> {
                cfg = cfg.copy(headerStyle = HeaderStyle.HERO_GREETING)
                mark("Hero Greeting header")
            }
            containsAny(text, "center header", "centered header", "minimal header", "beech mein") -> {
                cfg = cfg.copy(headerStyle = HeaderStyle.CENTER_MINIMAL)
                mark("Center Minimal header")
            }
            containsAny(text, "compact header", "logo header") -> {
                cfg = cfg.copy(headerStyle = HeaderStyle.COMPACT_LOGO)
                mark("Compact Logo header")
            }
        }

        when {
            containsAny(text, "serif", "editorial") -> {
                cfg = cfg.copy(fontStyle = FontStyle.EDITORIAL_SERIF)
                mark("Editorial Serif font")
            }
            containsAny(text, "mono", "monospace", "tech font", "code font") -> {
                cfg = cfg.copy(fontStyle = FontStyle.TECH_MONO)
                mark("Tech Mono font")
            }
            containsAny(text, "sans", "modern font") -> {
                cfg = cfg.copy(fontStyle = FontStyle.MODERN_SANS)
                mark("Modern Sans font")
            }
        }

        // 6. Navigation, Transition & Language / RTL
        when {
            containsAny(text, "floating bar", "floating pill", "pill bar", "floating nav") -> {
                cfg = cfg.copy(navigationStyle = NavigationStyle.FLOATING_PILL)
                mark("Floating Pill nav")
            }
            containsAny(text, "side drawer", "drawer", "hamburger", "side menu") -> {
                cfg = cfg.copy(navigationStyle = NavigationStyle.SIDE_DRAWER)
                mark("Side Drawer nav")
            }
            containsAny(text, "single screen", "no nav", "no tabs", "hide nav", "hide tabs", "aik screen") -> {
                cfg = cfg.copy(navigationStyle = NavigationStyle.SINGLE_SCREEN)
                mark("Single Screen")
            }
            containsAny(text, "bottom bar", "tab bar", "bottom nav", "neechay bar") -> {
                cfg = cfg.copy(navigationStyle = NavigationStyle.BOTTOM_BAR)
                mark("Bottom Bar nav")
            }
        }

        when {
            containsAny(text, "slide transition", "slide animation") -> {
                cfg = cfg.copy(pageTransition = PageTransition.SLIDE_HORIZONTAL)
                mark("Slide transition")
            }
            containsAny(text, "instant transition", "no animation") -> {
                cfg = cfg.copy(pageTransition = PageTransition.INSTANT)
                mark("Instant transition")
            }
            containsAny(text, "fade transition", "fade scale") -> {
                cfg = cfg.copy(pageTransition = PageTransition.FADE_SCALE)
                mark("Fade Scale transition")
            }
        }

        when {
            containsAny(text, "urdu") -> {
                cfg = cfg.withExtra(ModeExtraKeys.APP_LANGUAGE, "UR")
                mark("Urdu (RTL)")
            }
            containsAny(text, "arabic", "arabi") -> {
                cfg = cfg.withExtra(ModeExtraKeys.APP_LANGUAGE, "AR")
                mark("Arabic (RTL)")
            }
            containsAny(text, "rtl") -> {
                cfg = cfg.withExtra(ModeExtraKeys.APP_LANGUAGE, "UR")
                mark("RTL layout (Urdu)")
            }
            containsAny(text, "hindi") -> {
                cfg = cfg.withExtra(ModeExtraKeys.APP_LANGUAGE, "HI")
                mark("Hindi language")
            }
            containsAny(text, "english", "angrezi", "ltr") -> {
                cfg = cfg.withExtra(ModeExtraKeys.APP_LANGUAGE, "EN")
                mark("English (LTR)")
            }
        }

        // 7. Video, Audio & WebView Controls
        when {
            containsAny(text, "no brightness", "disable brightness", "hide brightness") -> {
                cfg = cfg.copy(brightnessGestureSide = GestureSide.NONE)
                mark("Brightness swipe off")
            }
            containsAny(text, "left brightness", "left swipe brightness", "brightness left", "bayan brightness") -> {
                cfg = cfg.copy(brightnessGestureSide = GestureSide.LEFT)
                mark("Brightness: Left")
            }
            containsAny(text, "right brightness", "right swipe brightness", "brightness right", "dayan brightness") -> {
                cfg = cfg.copy(brightnessGestureSide = GestureSide.RIGHT)
                mark("Brightness: Right")
            }
        }

        when {
            containsAny(text, "no volume", "disable volume") -> {
                cfg = cfg.copy(volumeGestureSide = GestureSide.NONE)
                mark("Volume swipe off")
            }
            containsAny(text, "left volume", "volume left") -> {
                cfg = cfg.copy(volumeGestureSide = GestureSide.LEFT)
                mark("Volume: Left")
            }
            containsAny(text, "right volume", "right swipe volume", "volume right") -> {
                cfg = cfg.copy(volumeGestureSide = GestureSide.RIGHT)
                mark("Volume: Right")
            }
        }

        when {
            containsAny(text, "no speed", "hide speed", "disable speed", "off speed", "speed hatao") -> {
                cfg = cfg.copy(enableSpeedControl = false)
                mark("Speed button off")
            }
            containsAny(text, "show speed", "enable speed", "speed control") -> {
                cfg = cfg.copy(enableSpeedControl = true)
                mark("Speed button on")
            }
        }

        when {
            containsAny(text, "no seek", "disable seek") -> {
                cfg = cfg.copy(doubleTapSeekSec = 0)
                mark("Seek off")
            }
            containsAny(text, "15s", "15 sec", "seek 15") -> {
                cfg = cfg.copy(doubleTapSeekSec = 15)
                mark("Seek 15s")
            }
            containsAny(text, "5s", "5 sec", "seek 5") -> {
                cfg = cfg.copy(doubleTapSeekSec = 5)
                mark("Seek 5s")
            }
            containsAny(text, "10s", "10 sec", "seek 10") -> {
                cfg = cfg.copy(doubleTapSeekSec = 10)
                mark("Seek 10s")
            }
        }

        if (containsAny(text, "no autoplay", "disable autoplay")) {
            cfg = cfg.copy(autoPlayNext = false)
            mark("Autoplay off")
        } else if (containsAny(text, "autoplay")) {
            cfg = cfg.copy(autoPlayNext = true)
            mark("Autoplay on")
        }

        if (containsAny(text, "no loop", "disable loop")) {
            cfg = cfg.copy(loopPlayback = false)
            mark("Loop off")
        } else if (containsAny(text, "loop")) {
            cfg = cfg.copy(loopPlayback = true)
            mark("Loop on")
        }

        if (containsAny(text, "reels", "tiktok", "shorts")) {
            cfg = cfg.withExtra(ModeExtraKeys.VIDEO_LAYOUT, "REELS")
            mark("Reels video layout")
        } else if (containsAny(text, "video feed")) {
            cfg = cfg.withExtra(ModeExtraKeys.VIDEO_LAYOUT, "FEED")
            mark("Feed video layout")
        }

        if (containsAny(text, "vinyl")) {
            cfg = cfg.withExtra(ModeExtraKeys.AUDIO_VISUAL_STYLE, "VINYL")
            mark("Vinyl audio visualizer")
        } else if (containsAny(text, "waveform")) {
            cfg = cfg.withExtra(ModeExtraKeys.AUDIO_VISUAL_STYLE, "WAVEFORM")
            mark("Waveform visualizer")
        }

        if (containsAny(text, "pinch zoom")) {
            val enable = !containsAny(text, "no pinch", "disable pinch")
            cfg = cfg.withExtra(ModeExtraKeys.VIDEO_PINCH_ZOOM, enable.toString())
            mark(if (enable) "Pinch zoom on" else "Pinch zoom off")
        }

        // WebView
        if (containsAny(text, "no adblock", "no ad block", "disable ad")) {
            cfg = cfg.copy(enableAdBlocker = false)
            mark("Ad blocker off")
        } else if (containsAny(text, "adblock", "ad block")) {
            cfg = cfg.copy(enableAdBlocker = true)
            mark("Ad blocker on")
        }

        if (containsAny(text, "dark web", "web dark", "night web")) {
            val enable = !containsAny(text, "no dark web", "off dark web")
            cfg = cfg.withExtra(ModeExtraKeys.WEB_DARK_FILTER, enable.toString())
            mark(if (enable) "Dark web filter on" else "Dark web filter off")
        }

        if (containsAny(text, "desktop mode", "desktop site")) {
            val enable = !containsAny(text, "no desktop", "disable desktop")
            cfg = cfg.copy(enableDesktopMode = enable)
            mark(if (enable) "Desktop mode on" else "Desktop mode off")
        }

        // 8. V5.0 Store, Budget, Night Mode & Assistive FAB
        freeDeliveryRegex.find(text)?.let { match ->
            val threshold = match.groupValues[1]
            cfg = cfg.withExtra(ModeExtraKeys.FREE_DELIVERY_THRESHOLD, threshold)
            mark("Free delivery over $threshold")
        }

        monthlyBudgetRegex.find(text)?.let { match ->
            val limit = match.groupValues[1]
            cfg = cfg.withExtra(ModeExtraKeys.BUDGET_MONTHLY_LIMIT, limit)
            mark("Budget limit $limit")
        }

        if (containsAny(text, "auto night", "night mode", "raat mode")) {
            val enable = !containsAny(text, "no auto night", "off auto night", "disable night")
            cfg = cfg.withExtra(ModeExtraKeys.AUTO_NIGHT_MODE, enable.toString())
            mark(if (enable) "Auto night mode on" else "Auto night mode off")
        }

        if (containsAny(text, "assist button", "assist fab", "assistive", "floating assist")) {
            val enable = !containsAny(text, "hide assist", "no assist", "disable assist", "off assist")
            cfg = cfg.withExtra(ModeExtraKeys.ENABLE_ASSIST_FAB, enable.toString())
            mark(if (enable) "Assistive FAB on" else "Assistive FAB off")
        }

        if (containsAny(text, "keep awake", "stay awake", "screen on")) {
            val enable = !containsAny(text, "no keep awake", "off keep awake")
            cfg = cfg.withExtra(ModeExtraKeys.KEEP_SCREEN_AWAKE, enable.toString())
            mark(if (enable) "Keep screen awake on" else "Keep screen awake off")
        }

        // 9. Quiz, Currency & Lifestyle
        when {
            containsAny(text, "no timer", "timer off") -> {
                cfg = cfg.copy(quizTimerSeconds = 0)
                mark("Quiz timer off")
            }
            containsAny(text, "30s timer", "timer 30") -> {
                cfg = cfg.copy(quizTimerSeconds = 30)
                mark("Quiz timer 30s")
            }
            containsAny(text, "20s timer", "timer 20") -> {
                cfg = cfg.copy(quizTimerSeconds = 20)
                mark("Quiz timer 20s")
            }
            containsAny(text, "15s timer", "timer 15") -> {
                cfg = cfg.copy(quizTimerSeconds = 15)
                mark("Quiz timer 15s")
            }
        }

        if (containsAny(text, "no shuffle", "disable shuffle")) {
            cfg = cfg.copy(shuffleQuestions = false)
            mark("Shuffle off")
        } else if (containsAny(text, "shuffle")) {
            cfg = cfg.copy(shuffleQuestions = true)
            mark("Shuffle on")
        }

        when {
            Regex("""\b(pkr|rupees?|rs)\b""").containsMatchIn(text) -> {
                cfg = cfg.copy(currencySymbol = CurrencySymbol.RS)
                mark("Currency: Rs")
            }
            containsAny(text, "eur", "euro") -> {
                cfg = cfg.copy(currencySymbol = CurrencySymbol.EUR)
                mark("Currency: €")
            }
            containsAny(text, "sar", "riyal") -> {
                cfg = cfg.copy(currencySymbol = CurrencySymbol.SAR)
                mark("Currency: SAR")
            }
            containsAny(text, "aed", "dirham") -> {
                cfg = cfg.copy(currencySymbol = CurrencySymbol.AED)
                mark("Currency: AED")
            }
            containsAny(text, "usd", "dollar") -> {
                cfg = cfg.copy(currencySymbol = CurrencySymbol.USD)
                mark("Currency: $")
            }
        }

        // 10. Widget Visibility Toggles (English + Roman Urdu)
        toggleWidget(text, "search", "Search bar",
            onHide = { cfg = cfg.copy(showSearchBar = false) },
            onShow = { cfg = cfg.copy(showSearchBar = true) },
            mark = ::mark
        )
        toggleWidget(text, "banner", "Header banner",
            onHide = { cfg = cfg.copy(showHeaderBanner = false) },
            onShow = { cfg = cfg.copy(showHeaderBanner = true) },
            mark = ::mark
        )
        toggleWidget(text, "categor", "Categories",
            onHide = { cfg = cfg.copy(showCategoryChips = false) },
            onShow = { cfg = cfg.copy(showCategoryChips = true) },
            mark = ::mark
        )
        toggleWidget(text, "image", "Images",
            onHide = { cfg = cfg.copy(showItemImages = false) },
            onShow = { cfg = cfg.copy(showItemImages = true) },
            mark = ::mark
        )
        toggleWidget(text, "share", "Share button",
            onHide = { cfg = cfg.copy(showShareButton = false) },
            onShow = { cfg = cfg.copy(showShareButton = true) },
            mark = ::mark
        )
        toggleWidget(text, "copy", "Copy button",
            onHide = { cfg = cfg.copy(showCopyButton = false) },
            onShow = { cfg = cfg.copy(showCopyButton = true) },
            mark = ::mark
        )
        toggleWidget(text, "favorite", "Favorites",
            onHide = { cfg = cfg.copy(showFavoriteButton = false) },
            onShow = { cfg = cfg.copy(showFavoriteButton = true) },
            mark = ::mark
        )
        toggleWidget(text, "fab", "Add FAB",
            onHide = { cfg = cfg.copy(showFabAddButton = false) },
            onShow = { cfg = cfg.copy(showFabAddButton = true) },
            mark = ::mark
        )
        toggleWidget(text, "onboarding", "Onboarding",
            onHide = { cfg = cfg.copy(enableOnboarding = false) },
            onShow = { cfg = cfg.copy(enableOnboarding = true) },
            mark = ::mark
        )
        toggleWidget(text, "updater", "Auto-updater",
            onHide = { cfg = cfg.copy(enableAutoUpdater = false) },
            onShow = { cfg = cfg.copy(enableAutoUpdater = true) },
            mark = ::mark
        )

        return SmartCommandResult(cfg, changes)
    }

    private fun toggleWidget(
        text: String,
        keyword: String,
        label: String,
        onHide: () -> Unit,
        onShow: () -> Unit,
        mark: (String) -> Unit
    ) {
        val clauses = text.split(",", ";", " and ", " aur ").map { it.trim() }
        for (clause in clauses) {
            if (!clause.contains(keyword)) continue
            if (containsAny(clause, "hide", "no ", "off", "disable", "remove", "chupao", "hatao", "band")) {
                onHide()
                mark("$label hidden")
            } else if (containsAny(clause, "show", "enable", "add", "keep", "on ", "dikhao", "chalu")) {
                onShow()
                mark("$label shown")
            }
        }
    }

    private fun containsAny(text: String, vararg tokens: String): Boolean =
        tokens.any { text.contains(it) }
}
