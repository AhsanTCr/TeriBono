package com.teribono.ahsantcr.ui.preview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teribono.ahsantcr.model.*
import com.teribono.ahsantcr.ui.screens.iconVectorByName
import com.teribono.ahsantcr.ui.screens.parseHexColor
import com.teribono.ahsantcr.ui.screens.toImageVector
import com.teribono.ahsantcr.ui.screens.toRoundedIcon
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@Composable
fun LiveMiniPhoneSimulator(
    config: AppProjectConfig,
    modifier: Modifier = Modifier
) {
    val primaryColor by animateColorAsState(
        targetValue = parseHexColor(config.primaryColorHex, Color(0xFF4F46E5)),
        label = "studio_primary"
    )
    val accentColor by animateColorAsState(
        targetValue = parseHexColor(config.accentColorHex, Color(0xFF0EA5E9)),
        label = "studio_accent"
    )
    val iconBgColor by animateColorAsState(
        targetValue = parseHexColor(config.iconBgColorHex, Color(0xFFEEF2FF)),
        label = "studio_icon_bg"
    )
    val iconFgColor by animateColorAsState(
        targetValue = parseHexColor(config.iconForegroundHex, primaryColor),
        label = "studio_icon_fg"
    )

    val tabs = remember(
        config.customScreens,
        config.appMode,
        config.customHomeTab,
        config.customExtraTab,
        config.customSettingsTab
    ) {
        if (config.customScreens.isNotEmpty()) {
            config.customScreens.take(5)
        } else {
            listOf(
                ScreenTabConfig(config.customHomeTab.ifBlank { "Home" }, "home", config.appMode),
                ScreenTabConfig(config.customExtraTab.ifBlank { "Explore" }, "explore", config.appMode),
                ScreenTabConfig(config.customSettingsTab.ifBlank { "Settings" }, "settings", AppMode.DASHBOARD)
            )
        }
    }
    var selectedTab by remember(tabs.size) { mutableIntStateOf(0) }
    var drawerOpen by remember { mutableStateOf(false) }
    var votedPollIdx by remember { mutableIntStateOf(-1) }

    val activeTab = tabs.getOrElse(selectedTab) { tabs.first() }
    val activeMode = if (selectedTab == 0) config.appMode else activeTab.mode
    val isRtl = config.appLanguage.isRtl
    val isAutoNight = config.extraBool(ModeExtraKeys.AUTO_NIGHT_MODE) ||
        (activeMode == AppMode.WEBVIEW && config.extraBool(ModeExtraKeys.WEB_DARK_FILTER))

    val onPrimary = if (primaryColor.luminance() > 0.5f) Color(0xFF1A1C1E) else Color.White
    val onAccent = if (accentColor.luminance() > 0.5f) Color(0xFF1A1C1E) else Color.White
    val previewFont = when (config.fontStyle) {
        FontStyle.MODERN_SANS -> FontFamily.SansSerif
        FontStyle.EDITORIAL_SERIF -> FontFamily.Serif
        FontStyle.TECH_MONO -> FontFamily.Monospace
    }
    val cardRadius = (config.cardCornerDp * 0.65f).coerceIn(0f, 20f).dp
    val btnRadius = when (config.buttonStyle) {
        ButtonStyle.PILL -> 16.dp
        ButtonStyle.ROUNDED -> 8.dp
        ButtonStyle.SHARP -> 2.dp
    }
    val blockGap = when (config.contentDensity) {
        ContentDensity.COMPACT -> 5.dp
        ContentDensity.COMFORTABLE -> 8.dp
        ContentDensity.SPACIOUS -> 11.dp
    }
    val cardPad = when (config.contentDensity) {
        ContentDensity.COMPACT -> 6.dp
        ContentDensity.COMFORTABLE -> 8.dp
        ContentDensity.SPACIOUS -> 11.dp
    }
    val cardColor = when {
        isAutoNight -> Color(0xFF1E222B)
        config.uiSkin == UiSkin.SOFT_ELEVATED -> Color.White
        config.uiSkin == UiSkin.CLEAN_FLAT -> Color(0xFFFDFDFF)
        config.uiSkin == UiSkin.GLASS_MODERN -> primaryColor.copy(alpha = 0.08f)
        else -> Color.White
    }
    val cardBorder = when {
        isAutoNight -> BorderStroke(1.dp, Color(0xFF2D3340))
        config.uiSkin == UiSkin.SOFT_ELEVATED -> BorderStroke(1.dp, Color(0xFFEAECEF))
        config.uiSkin == UiSkin.CLEAN_FLAT -> BorderStroke(1.dp, Color(0xFFDDE2E8))
        config.uiSkin == UiSkin.GLASS_MODERN -> BorderStroke(1.dp, primaryColor.copy(alpha = 0.28f))
        else -> BorderStroke(1.5.dp, Color(0xFF1A1C1E))
    }
    val cardElevation = if (config.uiSkin == UiSkin.SOFT_ELEVATED && !isAutoNight) {
        (config.cardElevationDp * 0.6f).coerceIn(0f, 8f).dp
    } else 0.dp

    val canvasInk = if (isAutoNight) Color(0xFFF3F4F6) else Color(0xFF1A1C1E)
    val canvasMuted = if (isAutoNight) Color(0xFF9CA3AF) else Color(0xFF6B7280)

    val canvasBrush = when {
        isAutoNight -> Brush.verticalGradient(listOf(Color(0xFF111318), Color(0xFF161922)))
        config.uiSkin == UiSkin.GLASS_MODERN ->
            Brush.verticalGradient(listOf(primaryColor.copy(alpha = 0.12f), Color(0xFFFAFAFC), accentColor.copy(alpha = 0.09f)))
        else -> Brush.verticalGradient(listOf(Color(0xFFFAFAFC), Color(0xFFFAFAFC)))
    }

    val previewItems = remember(config.starterItems, activeMode, config.currencySymbol) {
        if (config.starterItems.isNotEmpty()) config.starterItems.take(6)
        else sampleItemsForMode(activeMode, config.currencySymbol.symbol)
    }

    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .testTag("mini_phone_preview"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 296.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF1A1C1E),
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .padding(6.dp)
                        .height(324.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(canvasBrush)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Realistic Status Bar (time + signal + wifi + battery)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(primaryColor)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "9:41",
                                fontSize = 9.sp,
                                fontFamily = previewFont,
                                fontWeight = FontWeight.SemiBold,
                                color = onPrimary,
                                modifier = Modifier.align(Alignment.CenterStart)
                            )
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1A1C1E))
                                    .align(Alignment.Center)
                            )
                            Row(
                                modifier = Modifier.align(Alignment.CenterEnd),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isRtl) {
                                    Text(
                                        text = config.appLanguage.code,
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onPrimary
                                    )
                                }
                                Icon(Icons.Outlined.SignalCellularAlt, null, tint = onPrimary, modifier = Modifier.size(10.dp))
                                Icon(Icons.Outlined.Wifi, null, tint = onPrimary, modifier = Modifier.size(10.dp))
                                Icon(Icons.Outlined.BatteryFull, null, tint = onPrimary, modifier = Modifier.size(11.dp))
                            }
                        }

                        // Dynamic Header
                        MiniPhoneHeader(
                            config = config,
                            primaryColor = primaryColor,
                            onPrimary = onPrimary,
                            iconBgColor = iconBgColor,
                            iconFgColor = iconFgColor,
                            previewFont = previewFont,
                            showMenuButton = config.navigationStyle == NavigationStyle.SIDE_DRAWER,
                            onMenuClick = { drawerOpen = !drawerOpen }
                        )

                        // Scrollable Body: switches cleanly between Home/Extra & Settings tabs
                        val isSettingsTab = activeTab.iconName.equals("settings", ignoreCase = true) ||
                            activeTab.title.equals("Settings", ignoreCase = true)

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(blockGap)
                        ) {
                            if (isSettingsTab) {
                                MiniSettingsScreenPreview(
                                    config = config,
                                    cardRadius = cardRadius,
                                    cardColor = cardColor,
                                    cardBorder = cardBorder,
                                    ink = canvasInk,
                                    muted = canvasMuted,
                                    primaryColor = primaryColor,
                                    previewFont = previewFont
                                )
                            } else {
                                // Pinned Mini-Widget Strip
                                val pinnedWidget = config.extra(ModeExtraKeys.PINNED_MINI_WIDGET, "NONE")
                                if (pinnedWidget.isNotBlank() && !pinnedWidget.equals("NONE", ignoreCase = true)) {
                                    val pinnedLabel = when (pinnedWidget.uppercase()) {
                                        "CLOCK_HIJRI" -> "9:41 AM • 15 Ramadan"
                                        "QUICK_NOTE" -> "Scratchpad: Tap to jot"
                                        "WATER_MINI" -> "Water: 4 / 8 glasses"
                                        "AFFIRMATION" -> "Stay focused & build"
                                        "DAILY_STREAK" -> "Streak: 7 days active"
                                        "TASBEEH_MINI" -> "Tasbeeh: 33 / ${config.defaultTasbeehTarget}"
                                        else -> pinnedWidget.replace('_', ' ')
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(btnRadius),
                                        color = accentColor.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(Icons.Rounded.PushPin, null, tint = accentColor, modifier = Modifier.size(10.dp))
                                            Text(
                                                text = pinnedLabel,
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = previewFont,
                                                color = canvasInk,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                // Live 7 Modular Home Blocks
                                config.activeHomeBlocks.forEach { block ->
                                    when (block) {
                                        HomeBlockType.BANNER -> {
                                            if (config.showHeaderBanner) {
                                                Surface(
                                                    shape = RoundedCornerShape(cardRadius),
                                                    color = primaryColor.copy(alpha = if (isAutoNight) 0.22f else 0.12f),
                                                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.24f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = activeMode.label,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                fontFamily = previewFont,
                                                                color = if (isAutoNight) Color.White else primaryColor,
                                                                maxLines = 1
                                                            )
                                                            Text(
                                                                text = config.brandTagline.ifBlank { "${config.uiSkin.label} • ${config.listLayoutMode.label}" },
                                                                fontSize = 8.sp,
                                                                fontFamily = previewFont,
                                                                color = canvasMuted,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                        Surface(shape = RoundedCornerShape(btnRadius), color = primaryColor) {
                                                            Text(
                                                                text = config.primaryActionText.ifBlank { "Open" }.take(10),
                                                                fontSize = 7.5.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontFamily = previewFont,
                                                                color = onPrimary,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        HomeBlockType.QUICK_ACTIONS -> {
                                            val actions = if (config.quickActions.isNotEmpty()) {
                                                config.quickActions.take(4)
                                            } else {
                                                listOf(
                                                    QuickActionItem("New", "bolt"),
                                                    QuickActionItem("Saved", "star"),
                                                    QuickActionItem("Share", "share")
                                                )
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                actions.forEach { action ->
                                                    Surface(
                                                        shape = RoundedCornerShape(btnRadius),
                                                        color = cardColor,
                                                        border = cardBorder
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = iconVectorByName(action.iconName),
                                                                contentDescription = null,
                                                                tint = primaryColor,
                                                                modifier = Modifier.size(10.dp)
                                                            )
                                                            Text(
                                                                text = action.label.take(10),
                                                                fontSize = 7.5.sp,
                                                                fontFamily = previewFont,
                                                                color = canvasInk,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        HomeBlockType.SEARCH -> {
                                            if (config.showSearchBar) {
                                                Surface(
                                                    shape = RoundedCornerShape(btnRadius),
                                                    color = cardColor,
                                                    border = cardBorder,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.Search, null, tint = canvasMuted, modifier = Modifier.size(11.dp))
                                                        Text(
                                                            text = if (isRtl) "تلاش کریں..." else "Search ${activeMode.label.lowercase()}...",
                                                            fontSize = 8.sp,
                                                            fontFamily = previewFont,
                                                            color = canvasMuted
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        HomeBlockType.CATEGORIES -> {
                                            if (config.showCategoryChips) {
                                                val cats = previewItems.mapNotNull { it.category.takeIf(String::isNotBlank) }.distinct()
                                                    .ifEmpty { listOf("All", "Top", "New") }
                                                Row(
                                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    cats.take(4).forEachIndexed { i, cat ->
                                                        Surface(
                                                            shape = RoundedCornerShape(btnRadius),
                                                            color = if (i == 0) primaryColor else if (isAutoNight) Color(0xFF252A34) else SurfaceSoftTint
                                                        ) {
                                                            Text(
                                                                text = cat,
                                                                fontSize = 7.5.sp,
                                                                fontFamily = previewFont,
                                                                fontWeight = FontWeight.Medium,
                                                                color = if (i == 0) onPrimary else canvasMuted,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        HomeBlockType.FEATURED_CAROUSEL -> {
                                            if (previewItems.isNotEmpty()) {
                                                val feat = previewItems.first()
                                                Surface(
                                                    shape = RoundedCornerShape(cardRadius),
                                                    color = accentColor.copy(alpha = 0.14f),
                                                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.AutoAwesome, null, tint = accentColor, modifier = Modifier.size(12.dp))
                                                        Text(
                                                            text = "Featured: ${feat.title}",
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontFamily = previewFont,
                                                            color = canvasInk,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        HomeBlockType.MAIN_CONTENT -> {
                                            val pollQuestion = config.extra(ModeExtraKeys.POLL_QUESTION).trim()
                                            if (pollQuestion.isNotBlank()) {
                                                val opts = config.extra(ModeExtraKeys.POLL_OPTIONS_CSV)
                                                    .split(",").map { it.trim() }.filter { it.isNotBlank() }
                                                    .ifEmpty { listOf("Yes", "No") }
                                                Surface(
                                                    shape = RoundedCornerShape(cardRadius),
                                                    color = cardColor,
                                                    border = cardBorder,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(7.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = pollQuestion,
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontFamily = previewFont,
                                                            color = canvasInk,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            opts.take(3).forEachIndexed { optIdx, optLabel ->
                                                                val voted = votedPollIdx == optIdx
                                                                Surface(
                                                                    shape = RoundedCornerShape(btnRadius),
                                                                    color = if (voted) primaryColor else primaryColor.copy(alpha = 0.1f),
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .clickable { votedPollIdx = optIdx }
                                                                ) {
                                                                    Text(
                                                                        text = optLabel,
                                                                        fontSize = 7.sp,
                                                                        fontFamily = previewFont,
                                                                        color = if (voted) onPrimary else canvasInk,
                                                                        maxLines = 1,
                                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            PreviewItemsLayout(
                                                items = previewItems,
                                                layoutMode = config.listLayoutMode,
                                                cardRadius = cardRadius,
                                                cardColor = cardColor,
                                                cardBorder = cardBorder,
                                                cardElevation = cardElevation,
                                                cardPad = cardPad,
                                                primaryColor = primaryColor,
                                                accentColor = accentColor,
                                                ink = canvasInk,
                                                muted = canvasMuted,
                                                previewFont = previewFont,
                                                showImages = config.showItemImages,
                                                showShare = config.showShareButton,
                                                showCopy = config.showCopyButton,
                                                showFavorite = config.showFavoriteButton
                                            )
                                        }

                                        HomeBlockType.PROMO_BANNER -> {
                                            if (config.promoBannerImage.isNotBlank() || config.promoBannerLink.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(cardRadius),
                                                    color = Color(0xFFFEF3C7),
                                                    border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "Promo Banner",
                                                        fontSize = 7.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontFamily = previewFont,
                                                        color = Color(0xFF92400E),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(if (config.navigationStyle == NavigationStyle.FLOATING_PILL) 34.dp else 4.dp))
                        }

                        // Standard Bottom Bar
                        if (config.navigationStyle == NavigationStyle.BOTTOM_BAR) {
                            Surface(
                                color = if (isAutoNight) Color(0xFF181B23) else Color.White,
                                border = BorderStroke(
                                    if (config.uiSkin == UiSkin.BOLD_CONTRAST) 1.5.dp else 1.dp,
                                    if (config.uiSkin == UiSkin.BOLD_CONTRAST) Color(0xFF1A1C1E) else Color(0xFFE4E7EC)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("preview_bottom_bar")
                            ) {
                                MiniTabRow(tabs, selectedTab, primaryColor, canvasMuted, previewFont) { selectedTab = it }
                            }
                        }
                    }

                    // Floating Pill Nav Overlay
                    if (config.navigationStyle == NavigationStyle.FLOATING_PILL) {
                        Surface(
                            shape = CircleShape,
                            color = if (isAutoNight) Color(0xFF1E222B) else Color.White,
                            shadowElevation = 6.dp,
                            border = BorderStroke(1.dp, if (isAutoNight) Color(0xFF2D3340) else Color(0xFFE4E7EC)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .fillMaxWidth()
                                .testTag("preview_floating_pill_nav")
                        ) {
                            MiniTabRow(tabs, selectedTab, primaryColor, canvasMuted, previewFont) { selectedTab = it }
                        }
                    }

                    // Assistive FAB (left) & Add FAB (right)
                    val fabBottomPad = when (config.navigationStyle) {
                        NavigationStyle.FLOATING_PILL -> 50.dp
                        NavigationStyle.BOTTOM_BAR -> 44.dp
                        else -> 10.dp
                    }
                    if (config.extraBool(ModeExtraKeys.ENABLE_ASSIST_FAB)) {
                        Surface(
                            shape = CircleShape,
                            color = primaryColor,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 10.dp, bottom = fabBottomPad)
                                .size(24.dp)
                                .testTag("preview_assist_fab")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.TouchApp, null, tint = onPrimary, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                    if (config.showFabAddButton) {
                        Surface(
                            shape = RoundedCornerShape(btnRadius),
                            color = accentColor,
                            shadowElevation = 3.dp,
                            border = if (config.uiSkin == UiSkin.BOLD_CONTRAST) BorderStroke(1.5.dp, Color(0xFF1A1C1E)) else null,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 10.dp, bottom = fabBottomPad)
                                .size(28.dp)
                                .testTag("preview_fab")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = onAccent, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    // Side Drawer Overlay
                    AnimatedVisibility(
                        visible = drawerOpen && config.navigationStyle == NavigationStyle.SIDE_DRAWER,
                        enter = slideInHorizontally { -it } + fadeIn(),
                        exit = slideOutHorizontally { -it } + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.25f))
                                .clickable { drawerOpen = false }
                        ) {
                            Surface(
                                color = cardColor,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(150.dp)
                                    .clickable(enabled = false) {}
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = config.appName.ifBlank { "MyApp" },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = previewFont,
                                        color = primaryColor
                                    )
                                    tabs.forEachIndexed { idx, tab ->
                                        val selected = selectedTab == idx
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selected) primaryColor.copy(alpha = 0.12f) else Color.Transparent,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedTab = idx
                                                    drawerOpen = false
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    iconVectorByName(tab.iconName),
                                                    null,
                                                    tint = if (selected) primaryColor else canvasMuted,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = tab.title,
                                                    fontSize = 9.sp,
                                                    fontFamily = previewFont,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (selected) primaryColor else canvasInk,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniSettingsScreenPreview(
    config: AppProjectConfig,
    cardRadius: Dp,
    cardColor: Color,
    cardBorder: BorderStroke,
    ink: Color,
    muted: Color,
    primaryColor: Color,
    previewFont: FontFamily
) {
    val rows = listOf(
        "Version" to "v${config.versionName.ifBlank { "1.0.0" }}",
        "Language" to config.appLanguage.label,
        "Owner Studio" to "PIN ${config.ownerAdminPin.ifBlank { "1234" }}",
        "Auto-Updater" to if (config.enableAutoUpdater) "On" else "Off"
    )
    rows.forEach { (k, v) ->
        Surface(
            shape = RoundedCornerShape(cardRadius),
            color = cardColor,
            border = cardBorder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(k, fontSize = 8.5.sp, fontFamily = previewFont, color = ink, fontWeight = FontWeight.Medium)
                Text(v, fontSize = 8.sp, fontFamily = previewFont, color = primaryColor.takeIf { v == "On" } ?: muted)
            }
        }
    }
}

@Composable
private fun MiniPhoneHeader(
    config: AppProjectConfig,
    primaryColor: Color,
    onPrimary: Color,
    iconBgColor: Color,
    iconFgColor: Color,
    previewFont: FontFamily,
    showMenuButton: Boolean,
    onMenuClick: () -> Unit
) {
    val appName = config.appName.ifBlank { "MyApp" }
    val monogram = config.iconMonogram.ifBlank { "TB" }
    when (config.headerStyle) {
        HeaderStyle.COMPACT_LOGO -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(primaryColor)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                if (showMenuButton) {
                    Icon(
                        Icons.Rounded.Menu,
                        contentDescription = "Drawer",
                        tint = onPrimary,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable(onClick = onMenuClick)
                    )
                }
                PreviewLauncherBadge(iconBgColor, iconFgColor, config.iconType, monogram, config.iconSymbol, 22)
                Text(
                    text = appName,
                    color = onPrimary,
                    fontFamily = previewFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("preview_app_name")
                )
            }
        }
        HeaderStyle.HERO_GREETING -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(primaryColor)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (showMenuButton) {
                        Icon(
                            Icons.Rounded.Menu,
                            contentDescription = "Drawer",
                            tint = onPrimary,
                            modifier = Modifier
                                .size(15.dp)
                                .clickable(onClick = onMenuClick)
                        )
                    }
                    PreviewLauncherBadge(iconBgColor, iconFgColor, config.iconType, monogram, config.iconSymbol, 20)
                    Text("Welcome", color = onPrimary.copy(alpha = 0.8f), fontFamily = previewFont, fontSize = 8.sp)
                }
                Text(
                    text = appName,
                    color = onPrimary,
                    fontFamily = previewFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("preview_app_name")
                )
            }
        }
        HeaderStyle.CENTER_MINIMAL -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(primaryColor)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                if (showMenuButton) {
                    Icon(
                        Icons.Rounded.Menu,
                        contentDescription = "Drawer",
                        tint = onPrimary,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.CenterStart)
                            .clickable(onClick = onMenuClick)
                    )
                }
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    PreviewLauncherBadge(iconBgColor, iconFgColor, config.iconType, monogram, config.iconSymbol, 18)
                    Text(
                        text = appName,
                        color = onPrimary,
                        fontFamily = previewFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        modifier = Modifier.testTag("preview_app_name")
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewItemsLayout(
    items: List<UniversalItemConfig>,
    layoutMode: ListLayoutMode,
    cardRadius: Dp,
    cardColor: Color,
    cardBorder: BorderStroke,
    cardElevation: Dp,
    cardPad: Dp,
    primaryColor: Color,
    accentColor: Color,
    ink: Color,
    muted: Color,
    previewFont: FontFamily,
    showImages: Boolean,
    showShare: Boolean,
    showCopy: Boolean,
    showFavorite: Boolean
) {
    when (layoutMode) {
        ListLayoutMode.LIST -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items.take(3).forEach { item ->
                    MiniItemCard(item, cardRadius, cardColor, cardBorder, cardElevation, cardPad, primaryColor, accentColor, ink, muted, previewFont, showImages, showShare, showCopy, showFavorite, compact = false)
                }
            }
        }
        ListLayoutMode.GRID_2, ListLayoutMode.GRID_3 -> {
            val cols = layoutMode.columns
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                items.take(cols * 2).chunked(cols).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { item ->
                            Box(modifier = Modifier.weight(1f)) {
                                MiniItemCard(item, cardRadius, cardColor, cardBorder, cardElevation, cardPad, primaryColor, accentColor, ink, muted, previewFont, showImages, showShare = false, showCopy = false, showFavorite = showFavorite, compact = true)
                            }
                        }
                        repeat(cols - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
        ListLayoutMode.CAROUSEL -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.take(4).forEach { item ->
                    Box(modifier = Modifier.width(126.dp)) {
                        MiniItemCard(item, cardRadius, cardColor, cardBorder, cardElevation, cardPad, primaryColor, accentColor, ink, muted, previewFont, showImages, showShare, showCopy, showFavorite, compact = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniItemCard(
    item: UniversalItemConfig,
    cardRadius: Dp,
    cardColor: Color,
    cardBorder: BorderStroke,
    cardElevation: Dp,
    cardPad: Dp,
    primaryColor: Color,
    accentColor: Color,
    ink: Color,
    muted: Color,
    previewFont: FontFamily,
    showImages: Boolean,
    showShare: Boolean,
    showCopy: Boolean,
    showFavorite: Boolean,
    compact: Boolean
) {
    Surface(
        shape = RoundedCornerShape(cardRadius),
        color = cardColor,
        border = cardBorder,
        shadowElevation = cardElevation,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (compact) {
            Column(modifier = Modifier.padding(cardPad), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (showImages) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape((cardRadius * 0.6f).coerceAtLeast(2.dp)))
                            .background(Brush.linearGradient(listOf(primaryColor.copy(0.22f), accentColor.copy(0.22f))))
                    )
                }
                Text(
                    text = item.title,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = previewFont,
                    color = ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sub = item.price.ifBlank { item.subtitle }
                if (sub.isNotBlank()) {
                    Text(
                        text = sub,
                        fontSize = 7.sp,
                        fontFamily = previewFont,
                        color = muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.padding(cardPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                if (showImages) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape((cardRadius * 0.6f).coerceAtLeast(2.dp)))
                            .background(primaryColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.title.take(1).uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = item.title,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = previewFont,
                        color = ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.price.ifBlank { item.subtitle.ifBlank { item.category.ifBlank { "Item" } } },
                        fontSize = 7.5.sp,
                        fontFamily = previewFont,
                        color = muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (showFavorite) Icon(Icons.Rounded.FavoriteBorder, null, tint = accentColor, modifier = Modifier.size(11.dp))
                    if (showCopy) Icon(Icons.Rounded.ContentCopy, null, tint = muted, modifier = Modifier.size(10.dp))
                    if (showShare) Icon(Icons.Rounded.Share, null, tint = muted, modifier = Modifier.size(10.dp))
                }
            }
        }
    }
}

@Composable
private fun MiniTabRow(
    tabs: List<ScreenTabConfig>,
    selectedTab: Int,
    primaryColor: Color,
    muted: Color,
    previewFont: FontFamily,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        tabs.forEachIndexed { idx, tab ->
            val selected = selectedTab == idx
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(idx) }
                    .padding(vertical = 2.dp)
            ) {
                Icon(
                    imageVector = iconVectorByName(tab.iconName),
                    contentDescription = tab.title,
                    tint = if (selected) primaryColor else muted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = tab.title.take(10),
                    fontSize = 7.sp,
                    fontFamily = previewFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) primaryColor else muted
                )
            }
        }
    }
}

@Composable
private fun PreviewLauncherBadge(
    bgColor: Color,
    fgColor: Color,
    iconType: IconType,
    monogram: String,
    symbol: IconSymbol,
    sizeDp: Int
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        if (iconType == IconType.MONOGRAM) {
            Text(
                text = monogram.take(2).uppercase(),
                fontSize = (sizeDp * 0.42).sp,
                fontWeight = FontWeight.Bold,
                color = fgColor,
                modifier = Modifier.testTag("preview_icon_monogram")
            )
        } else {
            Icon(
                imageVector = symbol.toImageVector(),
                contentDescription = symbol.label,
                tint = fgColor,
                modifier = Modifier
                    .size((sizeDp * 0.6).dp)
                    .testTag("preview_icon_symbol")
            )
        }
    }
}

private fun sampleItemsForMode(mode: AppMode, currency: String): List<UniversalItemConfig> = when (mode) {
    AppMode.CATALOG_STORE -> listOf(
        UniversalItemConfig("s1", "Minimal Mug", "Ceramic", "Home", price = "$currency 18"),
        UniversalItemConfig("s2", "Desk Lamp", "Warm LED", "Office", price = "$currency 42"),
        UniversalItemConfig("s3", "Tote Bag", "Canvas", "Daily", price = "$currency 25")
    )
    AppMode.QUIZ -> listOf(
        UniversalItemConfig("s1", "Capital of Japan?", "4 options", "Geography", badge = "Easy"),
        UniversalItemConfig("s2", "Largest ocean?", "4 options", "Nature", badge = "Easy"),
        UniversalItemConfig("s3", "H2O chemical name?", "4 options", "Science", badge = "Medium")
    )
    AppMode.QUOTES -> listOf(
        UniversalItemConfig("s1", "Stay curious", "Daily wisdom", "Focus"),
        UniversalItemConfig("s2", "Build simply", "Design", "Craft"),
        UniversalItemConfig("s3", "Small steps win", "Growth", "Mindset")
    )
    AppMode.VIDEO_PLAYER -> listOf(
        UniversalItemConfig("s1", "Intro Walkthrough", "04:12", "Tutorial"),
        UniversalItemConfig("s2", "Design Tips", "08:45", "Design"),
        UniversalItemConfig("s3", "Release Guide", "06:20", "Deploy")
    )
    else -> listOf(
        UniversalItemConfig("s1", "Welcome Card", "Live preview", "General"),
        UniversalItemConfig("s2", "Quick Summary", "Updated today", "Top"),
        UniversalItemConfig("s3", "Next Action", "Tap to explore", "Daily")
    )
}
