package com.teribono.ahsantcr.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.*
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint
import kotlin.math.roundToInt

@Composable
internal fun StudioModeStudioTab(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    val mode = config.appMode

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ForgeCard(containerColor = SurfaceSoftTint) {
            Text(
                text = "${mode.label} Studio",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            when (mode) {
                AppMode.WEBVIEW -> WebViewModeControls(config, onConfigChange, onInfoClick)
                AppMode.VIDEO_PLAYER -> VideoPlayerModeControls(config, onConfigChange, onInfoClick)
                AppMode.AUDIO_PLAYER -> AudioPlayerModeControls(config, onConfigChange)
                AppMode.GALLERY -> GalleryModeControls(config, onConfigChange)
                AppMode.NEWS_BLOG -> NewsBlogModeControls(config, onConfigChange)
                AppMode.PDF_READER, AppMode.DOCUMENT_SCANNER -> DocsScannerModeControls(mode, config, onConfigChange)
                else -> SecondaryModeStudioControls(mode, config, onConfigChange, onInfoClick)
            }

            if (mode.supportsRemoteData) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FieldLabelWithInfo("Remote JSON/RSS", InfoTopic.REMOTE_DATA_URL, onInfoClick)
                ForgeTextField(
                    value = config.appDataUrl,
                    onValueChange = { v -> onConfigChange { it.copy(appDataUrl = v.trim()) } },
                    placeholder = "https://example.com/feed.json",
                    testTag = "app_data_url_input",
                    isMonospace = true
                )
            }
        }
    }
}

@Composable
private fun WebViewModeControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    FieldLabelWithInfo("Website URL", InfoTopic.APP_URL, onInfoClick)
    ForgeTextField(
        value = config.appUrl,
        onValueChange = { v -> onConfigChange { it.copy(appUrl = v.trim()) } },
        placeholder = "https://example.com",
        testTag = "app_url_input",
        isMonospace = true
    )

    FieldLabelWithInfo("Chrome Style")
    ModePairOptionRow(
        options = listOf("MINIMAL" to "App Mode", "BROWSER" to "Mini Browser"),
        selected = config.extra(ModeExtraKeys.WEB_CHROME_STYLE, "MINIMAL"),
        testTagPrefix = "web_chrome_style"
    ) { style -> onConfigChange { it.withExtra(ModeExtraKeys.WEB_CHROME_STYLE, style) } }

    FieldLabelWithInfo("Progress Style")
    ModePairOptionRow(
        options = listOf("LINE" to "Top Line", "SPINNER" to "Spinner", "NONE" to "None"),
        selected = config.extra(ModeExtraKeys.WEB_PROGRESS_STYLE, "LINE"),
        testTagPrefix = "web_progress_style"
    ) { style -> onConfigChange { it.withExtra(ModeExtraKeys.WEB_PROGRESS_STYLE, style) } }

    SwitchRow("Ad Blocker", config.enableAdBlocker, "ad_blocker_switch") { v ->
        onConfigChange { it.copy(enableAdBlocker = v) }
    }
    SwitchRow("Dark Web Filter", config.extraBool(ModeExtraKeys.WEB_DARK_FILTER), "web_dark_filter_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.WEB_DARK_FILTER, v.toString()) }
    }
    SwitchRow("Pull Refresh", config.enablePullRefresh, "pull_refresh_switch") { v ->
        onConfigChange { it.copy(enablePullRefresh = v) }
    }
    SwitchRow("Web Controls", config.showWebControls, "web_controls_switch") { v ->
        onConfigChange { it.copy(showWebControls = v) }
    }
    SwitchRow("Desktop Mode", config.enableDesktopMode, "desktop_mode_switch") { v ->
        onConfigChange { it.copy(enableDesktopMode = v) }
    }
    SwitchRow("Pinch Zoom", config.extraBool(ModeExtraKeys.WEB_ENABLE_ZOOM, true), "web_zoom_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.WEB_ENABLE_ZOOM, v.toString()) }
    }

    FieldLabelWithInfo("Custom JS Injection")
    ForgeTextField(
        value = config.extra(ModeExtraKeys.WEB_CUSTOM_JS),
        onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.WEB_CUSTOM_JS, v.take(300)) } },
        placeholder = "document.body.style.padding='8px';",
        testTag = "web_custom_js_input",
        isMonospace = true,
        singleLine = false
    )
}

@Composable
private fun VideoPlayerModeControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    FieldLabelWithInfo("Player Layout")
    ModePairOptionRow(
        options = listOf("FULL" to "Cinema Full", "FEED" to "Card Player", "REELS" to "Reels Vertical"),
        selected = config.extra(ModeExtraKeys.VIDEO_LAYOUT, "FEED"),
        testTagPrefix = "video_layout"
    ) { layout -> onConfigChange { it.withExtra(ModeExtraKeys.VIDEO_LAYOUT, layout) } }

    FieldLabelWithInfo("Brightness Side", InfoTopic.VIDEO_GESTURES, onInfoClick)
    GestureSideOptionRow(config.brightnessGestureSide, "brightness_side") { side ->
        onConfigChange { it.copy(brightnessGestureSide = side) }
    }
    FieldLabelWithInfo("Volume Side")
    GestureSideOptionRow(config.volumeGestureSide, "volume_side") { side ->
        onConfigChange { it.copy(volumeGestureSide = side) }
    }
    FieldLabelWithInfo("Double-Tap Seek")
    IntOptionRow(
        options = listOf(0, 5, 10, 15),
        selected = config.doubleTapSeekSec,
        labelFor = { if (it == 0) "Off" else "${it}s" },
        testTagPrefix = "double_tap_seek",
        onSelect = { sec -> onConfigChange { it.copy(doubleTapSeekSec = sec) } }
    )

    SwitchRow("Swipe Seek", config.extraBool(ModeExtraKeys.VIDEO_SWIPE_SEEK, true), "video_swipe_seek_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.VIDEO_SWIPE_SEEK, v.toString()) }
    }
    SwitchRow("Pinch Zoom", config.extraBool(ModeExtraKeys.VIDEO_PINCH_ZOOM, true), "video_pinch_zoom_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.VIDEO_PINCH_ZOOM, v.toString()) }
    }
    SwitchRow("Speed Control", config.enableSpeedControl, "speed_control_switch") { v ->
        onConfigChange { it.copy(enableSpeedControl = v) }
    }
    SwitchRow("Screen Lock Button", config.extraBool(ModeExtraKeys.VIDEO_LOCK_BUTTON, true), "video_lock_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.VIDEO_LOCK_BUTTON, v.toString()) }
    }
    SwitchRow("Auto-Play Next", config.autoPlayNext, "autoplay_next_switch") { v ->
        onConfigChange { it.copy(autoPlayNext = v) }
    }
    SwitchRow("Loop", config.loopPlayback, "loop_playback_switch") { v ->
        onConfigChange { it.copy(loopPlayback = v) }
    }
    SwitchRow("Allow Local Videos", config.extraBool(ModeExtraKeys.VIDEO_ALLOW_LOCAL, true), "video_allow_local_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.VIDEO_ALLOW_LOCAL, v.toString()) }
    }
}

@Composable
private fun AudioPlayerModeControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    FieldLabelWithInfo("Visual Style")
    ModePairOptionRow(
        options = listOf("VINYL" to "Vinyl Disc", "WAVEFORM" to "Modern Wave", "MINIMAL" to "Minimal"),
        selected = config.extra(ModeExtraKeys.AUDIO_VISUAL_STYLE, "WAVEFORM"),
        testTagPrefix = "audio_visual"
    ) { style -> onConfigChange { it.withExtra(ModeExtraKeys.AUDIO_VISUAL_STYLE, style) } }

    FieldLabelWithInfo("Repeat Mode")
    ModePairOptionRow(
        options = listOf("NONE" to "None", "ONE" to "One", "ALL" to "All"),
        selected = config.extra(ModeExtraKeys.AUDIO_REPEAT_MODE, "ALL"),
        testTagPrefix = "audio_repeat"
    ) { rep -> onConfigChange { it.withExtra(ModeExtraKeys.AUDIO_REPEAT_MODE, rep) } }

    FieldLabelWithInfo("Sleep Timer")
    IntOptionRow(
        options = listOf(0, 15, 30, 60),
        selected = config.extraInt(ModeExtraKeys.AUDIO_SLEEP_TIMER_MIN, 0),
        labelFor = { if (it == 0) "Off" else "${it}m" },
        testTagPrefix = "audio_sleep_timer",
        onSelect = { min -> onConfigChange { it.withExtra(ModeExtraKeys.AUDIO_SLEEP_TIMER_MIN, min.toString()) } }
    )

    SwitchRow("Shuffle", config.extraBool(ModeExtraKeys.AUDIO_SHUFFLE_ENABLED, true), "audio_shuffle_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.AUDIO_SHUFFLE_ENABLED, v.toString()) }
    }
    SwitchRow("Speed Control", config.enableSpeedControl, "speed_control_switch") { v ->
        onConfigChange { it.copy(enableSpeedControl = v) }
    }
    SwitchRow("Allow Local Audio", config.extraBool(ModeExtraKeys.AUDIO_ALLOW_LOCAL, true), "audio_allow_local_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.AUDIO_ALLOW_LOCAL, v.toString()) }
    }
}

@Composable
private fun GalleryModeControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    FieldLabelWithInfo("Gallery Layout")
    ModePairOptionRow(
        options = listOf("GRID" to "Standard Grid", "MASONRY" to "Masonry", "STORY" to "Story Cards"),
        selected = config.extra(ModeExtraKeys.GALLERY_LAYOUT, "MASONRY"),
        testTagPrefix = "gallery_layout"
    ) { layout -> onConfigChange { it.withExtra(ModeExtraKeys.GALLERY_LAYOUT, layout) } }

    SwitchRow("Set Wallpaper", config.extraBool(ModeExtraKeys.GALLERY_ALLOW_WALLPAPER, true), "gallery_wallpaper_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.GALLERY_ALLOW_WALLPAPER, v.toString()) }
    }
    SwitchRow("Download", config.extraBool(ModeExtraKeys.GALLERY_ALLOW_DOWNLOAD, true), "gallery_download_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.GALLERY_ALLOW_DOWNLOAD, v.toString()) }
    }
    SwitchRow("Pinch Zoom", config.extraBool(ModeExtraKeys.GALLERY_PINCH_ZOOM, true), "gallery_pinch_zoom_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.GALLERY_PINCH_ZOOM, v.toString()) }
    }

    FieldLabelWithInfo("Watermark Text")
    ForgeTextField(
        value = config.extra(ModeExtraKeys.GALLERY_WATERMARK_TEXT),
        onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.GALLERY_WATERMARK_TEXT, v.take(32)) } },
        placeholder = "Watermark text (optional)",
        testTag = "gallery_watermark_input"
    )
}

@Composable
private fun NewsBlogModeControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    val fontSizeSp = config.extraInt(ModeExtraKeys.NEWS_FONT_SIZE_SP, 16).coerceIn(12, 24)
    FieldLabelWithInfo("Feed Layout")
    ModePairOptionRow(
        options = listOf("MAGAZINE" to "Magazine Hero", "LIST" to "Compact List", "CARDS" to "Card Stream"),
        selected = config.extra(ModeExtraKeys.NEWS_LAYOUT, "MAGAZINE"),
        testTagPrefix = "news_layout"
    ) { layout -> onConfigChange { it.withExtra(ModeExtraKeys.NEWS_LAYOUT, layout) } }

    SwitchRow("Text-to-Speech Reader", config.extraBool(ModeExtraKeys.NEWS_TTS_ENABLED, true), "mode_tts_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.NEWS_TTS_ENABLED, v.toString()) }
    }
    SwitchRow("Read Time Badge", config.extraBool(ModeExtraKeys.NEWS_READ_TIME_BADGE, true), "news_read_time_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.NEWS_READ_TIME_BADGE, v.toString()) }
    }

    Text("Article Font Size (${fontSizeSp}sp)", style = MaterialTheme.typography.titleSmall)
    Slider(
        value = fontSizeSp.toFloat(),
        onValueChange = { v ->
            onConfigChange { it.withExtra(ModeExtraKeys.NEWS_FONT_SIZE_SP, v.roundToInt().coerceIn(12, 24).toString()) }
        },
        valueRange = 12f..24f,
        modifier = Modifier.testTag("news_font_size_slider")
    )
}

@Composable
private fun DocsScannerModeControls(
    mode: AppMode,
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    FieldLabelWithInfo("Scroll Mode")
    ModePairOptionRow(
        options = listOf("VERTICAL" to "Vertical", "HORIZONTAL" to "Horizontal"),
        selected = config.extra(ModeExtraKeys.PDF_SCROLL_MODE, "VERTICAL"),
        testTagPrefix = "pdf_scroll_mode"
    ) { scroll -> onConfigChange { it.withExtra(ModeExtraKeys.PDF_SCROLL_MODE, scroll) } }

    SwitchRow("Night Mode", config.extraBool(ModeExtraKeys.PDF_NIGHT_MODE, false), "pdf_night_mode_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.PDF_NIGHT_MODE, v.toString()) }
    }

    if (mode == AppMode.DOCUMENT_SCANNER || mode == AppMode.PDF_READER) {
        FieldLabelWithInfo("Default Scan Filter")
        ModePairOptionRow(
            options = listOf("ORIGINAL" to "Original", "MAGIC" to "Magic Color", "BW" to "B&W"),
            selected = config.extra(ModeExtraKeys.SCANNER_DEFAULT_FILTER, "MAGIC"),
            testTagPrefix = "scanner_filter"
        ) { filter -> onConfigChange { it.withExtra(ModeExtraKeys.SCANNER_DEFAULT_FILTER, filter) } }

        FieldLabelWithInfo("PDF Footer Text")
        ForgeTextField(
            value = config.extra(ModeExtraKeys.PDF_FOOTER_TEXT),
            onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.PDF_FOOTER_TEXT, v.take(64)) } },
            placeholder = "Scanned with ${config.appName}",
            testTag = "pdf_footer_text_input"
        )
    }
}

@Composable
internal fun GestureSideOptionRow(
    selected: GestureSide,
    testTagPrefix: String,
    onSelect: (GestureSide) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GestureSide.entries.forEach { side ->
            FilterChip(
                selected = selected == side,
                onClick = { onSelect(side) },
                label = { Text(side.label, maxLines = 1) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("${testTagPrefix}_${side.name.lowercase()}")
            )
        }
    }
}

@Composable
internal fun ModePairOptionRow(
    options: List<Pair<String, String>>,
    selected: String,
    testTagPrefix: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { (key, label) ->
            FilterChip(
                selected = selected.equals(key, ignoreCase = true),
                onClick = { onSelect(key) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("${testTagPrefix}_${key.lowercase()}")
            )
        }
    }
}
