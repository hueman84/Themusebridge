package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.KeyboardVoice
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TriggerMode

@Composable
fun TriggerModeSection(
    selectedMode: TriggerMode,
    onSelectMode: (TriggerMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    CollapsibleSectionCard(
        title = stringResource(R.string.section_trigger_mode),
        badge = selectedMode.shortBadge,
        icon = Icons.Rounded.TouchApp,
        expanded = expanded,
        onToggle = { expanded = !expanded },
        headerTestTag = "section_trigger_mode_header",
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TriggerModeOptionCard(
                mode = TriggerMode.DOUBLE_TAP,
                title = stringResource(R.string.mode_b_title),
                gesture = stringResource(R.string.mode_b_gesture),
                keycode = stringResource(R.string.mode_b_keycode),
                description = stringResource(R.string.mode_b_desc),
                icon = Icons.Rounded.FastForward,
                selected = selectedMode == TriggerMode.DOUBLE_TAP,
                onClick = { onSelectMode(TriggerMode.DOUBLE_TAP) },
                testTag = "trigger_mode_b"
            )

            TriggerModeOptionCard(
                mode = TriggerMode.TRIPLE_TAP,
                title = stringResource(R.string.mode_c_title),
                gesture = stringResource(R.string.mode_c_gesture),
                keycode = stringResource(R.string.mode_c_keycode),
                description = stringResource(R.string.mode_c_desc),
                icon = Icons.Rounded.FastRewind,
                selected = selectedMode == TriggerMode.TRIPLE_TAP,
                onClick = { onSelectMode(TriggerMode.TRIPLE_TAP) },
                testTag = "trigger_mode_c"
            )

            TriggerModeOptionCard(
                mode = TriggerMode.LONG_PRESS_ASSIST,
                title = stringResource(R.string.mode_d_title),
                gesture = stringResource(R.string.mode_d_gesture),
                keycode = stringResource(R.string.mode_d_keycode),
                description = stringResource(R.string.mode_d_desc),
                icon = Icons.Rounded.KeyboardVoice,
                selected = selectedMode == TriggerMode.LONG_PRESS_ASSIST,
                onClick = { onSelectMode(TriggerMode.LONG_PRESS_ASSIST) },
                testTag = "trigger_mode_d"
            )
        }
    }
}

@Composable
private fun TriggerModeOptionCard(
    mode: TriggerMode,
    title: String,
    gesture: String,
    keycode: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme
    val borderColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else colorScheme.outlineVariant,
        label = "mode_border_${mode.id}"
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) colorScheme.surfaceContainerHigh else colorScheme.surface,
        label = "mode_bg_${mode.id}"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag(testTag),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (selected) {
                            colorScheme.primary.copy(alpha = 0.16f)
                        } else {
                            colorScheme.surfaceContainer
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = gesture,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = keycode,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }

            RadioButton(
                selected = selected,
                onClick = onClick,
                modifier = Modifier.minimumInteractiveComponentSize(),
                colors = RadioButtonDefaults.colors(
                    selectedColor = colorScheme.primary,
                    unselectedColor = colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

/**
 * Unified collapsible container where the header bar and expanded options live seamlessly
 * inside a single bordered card so the header stays visually attached to its settings.
 */
@Composable
fun CollapsibleSectionCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    headerTestTag: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    badgeColor: Color? = null,
    badgeContainerColor: Color? = null,
    icon: ImageVector? = null,
    accentBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "section_chevron_$headerTestTag"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            expanded -> colorScheme.primary.copy(alpha = 0.6f)
            accentBorder -> colorScheme.primary.copy(alpha = 0.45f)
            else -> colorScheme.outline
        },
        label = "section_border_$headerTestTag"
    )
    val headerBgColor by animateColorAsState(
        targetValue = if (expanded) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainer,
        label = "section_header_bg_$headerTestTag"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surfaceContainer,
        border = BorderStroke(if (expanded || accentBorder) 1.25.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBgColor)
                    .clickable(role = Role.Button, onClick = onToggle)
                    .heightIn(min = 54.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag(headerTestTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (expanded) colorScheme.primary else colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                if (badge != null) {
                    Surface(
                        color = badgeContainerColor ?: colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor ?: colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = stringResource(
                        if (expanded) R.string.cd_collapse_section else R.string.cd_expand_section
                    ),
                    tint = colorScheme.primary,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = colorScheme.outline)
                    content()
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    badge: String? = null,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onSurface
        )
        if (badge != null) {
            Surface(
                color = colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
