package com.teribono.ahsantcr.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.AppMode
import com.teribono.ahsantcr.model.ButtonStyle
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeTextField

internal val PrimarySwatches = listOf("#4F46E5", "#0EA5E9", "#10B981", "#F59E0B", "#E11D48", "#1E293B")
internal val AccentSwatches = listOf("#0EA5E9", "#6366F1", "#14B8A6", "#F97316", "#EC4899", "#8B5CF6")
internal val IconBgSwatches = listOf("#EEF2FF", "#E0F2FE", "#ECFDF5", "#FEF3C7", "#FFE4E6", "#F1F5F9")
internal val IconFgSwatches = listOf("#4F46E5", "#0EA5E9", "#10B981", "#E11D48", "#1A1C1E", "#FFFFFF")

internal val TabIconOptions = listOf(
    "home", "explore", "star", "bookmark", "search", "bolt", "store", "play", "quiz", "settings"
)

internal fun parseHexColor(hex: String, fallback: Color): Color {
    val cleaned = hex.trim().uppercase().removePrefix("#").removePrefix("0XFF")
    if (!cleaned.matches(Regex("^[0-9A-F]{6}$"))) return fallback
    return runCatching { Color(android.graphics.Color.parseColor("#$cleaned")) }.getOrElse { fallback }
}

internal fun ButtonStyle.cornerDp(heightDp: Int = 36): Dp = when (this) {
    ButtonStyle.PILL -> (heightDp / 2).dp
    ButtonStyle.ROUNDED -> 10.dp
    ButtonStyle.SHARP -> 2.dp
}

internal fun iconVectorByName(name: String): ImageVector = when (name.lowercase()) {
    "home" -> Icons.Rounded.Home
    "explore" -> Icons.Rounded.Explore
    "star" -> Icons.Rounded.Star
    "bookmark" -> Icons.Rounded.Bookmark
    "search" -> Icons.Rounded.Search
    "bolt" -> Icons.Rounded.Bolt
    "store" -> Icons.Rounded.Storefront
    "play" -> Icons.Rounded.PlayCircle
    "quiz" -> Icons.Rounded.Quiz
    "settings" -> Icons.Rounded.Settings
    "heart" -> Icons.Rounded.Favorite
    "share" -> Icons.Rounded.Share
    "chat", "whatsapp" -> Icons.Rounded.Chat
    "web", "globe" -> Icons.Rounded.Language
    "phone" -> Icons.Rounded.Call
    "mail" -> Icons.Rounded.Email
    else -> Icons.Rounded.Link
}

internal fun IconSymbol.toImageVector(): ImageVector = when (this) {
    IconSymbol.BOLT -> Icons.Rounded.Bolt
    IconSymbol.STAR -> Icons.Rounded.Star
    IconSymbol.HEART -> Icons.Rounded.Favorite
    IconSymbol.WALLET -> Icons.Rounded.AccountBalanceWallet
    IconSymbol.COMPASS -> Icons.Rounded.Explore
    IconSymbol.NOTES -> Icons.Rounded.Description
    IconSymbol.SHIELD -> Icons.Rounded.Shield
    IconSymbol.CODE -> Icons.Rounded.Code
    IconSymbol.ROCKET -> Icons.Rounded.RocketLaunch
    IconSymbol.FLAME -> Icons.Rounded.LocalFireDepartment
}

internal fun AppMode.toRoundedIcon(): ImageVector = when (this) {
    AppMode.WEBVIEW -> Icons.Rounded.Language
    AppMode.NEWS_BLOG -> Icons.Rounded.Article
    AppMode.PDF_READER -> Icons.Rounded.PictureAsPdf
    AppMode.DOCUMENT_SCANNER -> Icons.Rounded.DocumentScanner
    AppMode.VIDEO_PLAYER -> Icons.Rounded.PlayCircle
    AppMode.AUDIO_PLAYER -> Icons.Rounded.GraphicEq
    AppMode.GALLERY -> Icons.Rounded.Collections
    AppMode.QUOTES -> Icons.Rounded.FormatQuote
    AppMode.QUIZ -> Icons.Rounded.Quiz
    AppMode.FLASHCARDS_STUDY -> Icons.Rounded.Style
    AppMode.EXPENSE_TRACKER -> Icons.Rounded.AccountBalanceWallet
    AppMode.QR_SCANNER -> Icons.Rounded.QrCodeScanner
    AppMode.CALCULATOR_SUITE -> Icons.Rounded.Calculate
    AppMode.PASSWORD_VAULT -> Icons.Rounded.Lock
    AppMode.ISLAMIC_TOOLKIT -> Icons.Rounded.Mosque
    AppMode.RECIPE_BOOK -> Icons.Rounded.Restaurant
    AppMode.HABIT_FITNESS -> Icons.Rounded.FitnessCenter
    AppMode.EVENT_COUNTDOWN -> Icons.Rounded.Event
    AppMode.CATALOG_STORE -> Icons.Rounded.Storefront
    AppMode.DASHBOARD -> Icons.Rounded.Dashboard
}

@Composable
internal fun SwitchRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
internal fun IntOptionRow(
    options: List<Int>,
    selected: Int,
    labelFor: (Int) -> String,
    testTagPrefix: String,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { value ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = { Text(labelFor(value), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("${testTagPrefix}_$value")
            )
        }
    }
}

@Composable
internal fun ColorPickerSection(
    title: String,
    hexValue: String,
    swatches: List<String>,
    testTagPrefix: String,
    onColorSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabelWithInfo(label = title)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            swatches.forEach { hex ->
                val swatchColor = parseHexColor(hex, Color.Gray)
                val selected = hexValue.equals(hex, ignoreCase = true)
                val checkTint = if (swatchColor.luminance() > 0.5f) Color(0xFF1A1C1E) else Color.White

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(hex) }
                        .testTag("${testTagPrefix}_swatch_${hex.removePrefix("#")}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected $hex",
                            tint = checkTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        ForgeTextField(
            value = hexValue,
            onValueChange = { input -> onColorSelected(input.uppercase().take(7)) },
            placeholder = "#4F46E5",
            testTag = "${testTagPrefix}_hex_input",
            isMonospace = true
        )
    }
}
