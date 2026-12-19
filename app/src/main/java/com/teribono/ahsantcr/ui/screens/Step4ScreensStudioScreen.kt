package com.teribono.ahsantcr.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.CustomScreenConfig
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.model.ScreenIcon
import com.teribono.ahsantcr.model.ScreenType
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@Composable
fun Step4ScreensStudioScreen(
    screens: List<CustomScreenConfig>,
    onAddScreen: () -> Unit,
    onRemoveScreen: (String) -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onUpdateScreen: (String, (CustomScreenConfig) -> CustomScreenConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    var iconPickerTargetId by remember { mutableStateOf<String?>(null) }

    iconPickerTargetId?.let { targetId ->
        val currentIcon = screens.firstOrNull { it.id == targetId }?.icon ?: ScreenIcon.HOME
        ScreenIconPickerDialog(
            selected = currentIcon,
            onSelect = { chosen ->
                onUpdateScreen(targetId) { it.copy(icon = chosen) }
                iconPickerTargetId = null
            },
            onDismiss = { iconPickerTargetId = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Screens",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = { onInfoClick(InfoTopic.SCREENS_STUDIO) },
                    modifier = Modifier.testTag("info_screens_studio")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Screens info",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceSoftTint
                ) {
                    Text(
                        text = "${screens.size}/${CustomScreenConfig.MAX_SCREENS}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            FilledTonalButton(
                onClick = onAddScreen,
                enabled = screens.size < CustomScreenConfig.MAX_SCREENS,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("add_screen_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Screen")
            }
        }

        screens.forEachIndexed { index, screen ->
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { iconPickerTargetId = screen.id }
                            .testTag("screen_icon_button_$index")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = screen.icon.toRoundedVector(),
                                contentDescription = "Pick icon",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    ForgeTextField(
                        value = screen.name,
                        onValueChange = { value ->
                            onUpdateScreen(screen.id) { it.copy(name = value.take(20)) }
                        },
                        placeholder = "Screen Name",
                        testTag = "screen_name_input_$index",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScreenType.entries.forEach { type ->
                        FilterChip(
                            selected = screen.type == type,
                            onClick = { onUpdateScreen(screen.id) { it.copy(type = type) } },
                            label = { Text(type.label) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("screen_type_${index}_${type.name.lowercase()}")
                        )
                    }
                }

                AnimatedVisibility(
                    visible = screen.type == ScreenType.WEBVIEW,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    ForgeTextField(
                        value = screen.webUrl,
                        onValueChange = { url ->
                            onUpdateScreen(screen.id) { it.copy(webUrl = url.trim()) }
                        },
                        placeholder = "https://example.com",
                        testTag = "screen_url_input_$index",
                        isMonospace = true
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = screen.icon.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onMoveUp(screen.id) },
                            enabled = index > 0,
                            modifier = Modifier.testTag("screen_move_up_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "Move Up",
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = { onMoveDown(screen.id) },
                            enabled = index < screens.lastIndex,
                            modifier = Modifier.testTag("screen_move_down_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = "Move Down",
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = { onRemoveScreen(screen.id) },
                            enabled = screens.size > 1,
                            modifier = Modifier.testTag("screen_delete_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove Screen",
                                tint = if (screens.size > 1) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                },
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ScreenIconPickerDialog(
    selected: ScreenIcon,
    onSelect: (ScreenIcon) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Screen Icon",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp)
            ) {
                items(ScreenIcon.entries) { icon ->
                    val isSelected = icon == selected
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else SurfaceSoftTint,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .heightIn(min = 60.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(icon) }
                            .testTag("pick_screen_icon_${icon.name.lowercase()}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Icon(
                                imageVector = icon.toRoundedVector(),
                                contentDescription = icon.label,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = icon.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

fun ScreenIcon.toRoundedVector(): ImageVector = when (this) {
    ScreenIcon.HOME -> Icons.Rounded.Home
    ScreenIcon.EXPLORE -> Icons.Rounded.Explore
    ScreenIcon.WEB -> Icons.Rounded.Language
    ScreenIcon.VIDEO -> Icons.Rounded.PlayCircle
    ScreenIcon.NOTES -> Icons.Rounded.Description
    ScreenIcon.STAR -> Icons.Rounded.Star
    ScreenIcon.FAVORITE -> Icons.Rounded.Favorite
    ScreenIcon.SHOPPING_BAG -> Icons.Rounded.ShoppingBag
    ScreenIcon.PERSON -> Icons.Rounded.Person
    ScreenIcon.INFO -> Icons.Rounded.Info
    ScreenIcon.DASHBOARD -> Icons.Rounded.Dashboard
    ScreenIcon.SETTINGS -> Icons.Rounded.Settings
}
