package br.com.smarttarget.android.airdeck.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.domain.AppLanguage
import br.com.smarttarget.android.airdeck.domain.ControlProfile
import br.com.smarttarget.android.airdeck.domain.MouseButtonsPosition
import br.com.smarttarget.android.airdeck.domain.localizedLabel
import br.com.smarttarget.android.airdeck.domain.localizedName
import br.com.smarttarget.android.airdeck.hid.KeyboardLayout
import br.com.smarttarget.android.airdeck.ui.appString
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    activeProfile: ControlProfile,
    powerSaverMode: Boolean,
    selectedLanguage: AppLanguage = AppLanguage.PT_BR,
    isAirMouseAvailable: Boolean = true,
    onDismiss: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit = {},
    onPowerSaverChange: (Boolean) -> Unit,
    onPointerSensitivityChange: (Float) -> Unit,
    onScrollSensitivityChange: (Float) -> Unit,
    onAirMouseSensitivityChange: (Float) -> Unit,
    onNaturalScrollChange: (Boolean) -> Unit,
    onTapToClickChange: (Boolean) -> Unit,
    onTwoFingerRightClickChange: (Boolean) -> Unit,
    onShowMouseButtonsChange: (Boolean) -> Unit,
    onMouseButtonsPositionChange: (MouseButtonsPosition) -> Unit = {},
    onSwapMouseButtonsChange: (Boolean) -> Unit,
    onHapticFeedbackChange: (Boolean) -> Unit,
    onKeyboardLayoutChange: (KeyboardLayout) -> Unit,
    onOpenGestureEditor: () -> Unit = {},
    onOpenAbout: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var languageMenuExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = appString(R.string.settings_title_format, activeProfile.localizedName(selectedLanguage)),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Language combo with incorporated BR.svg / US.svg flags
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_language_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = appString(R.string.settings_language_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = appString(R.string.settings_language_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { languageMenuExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("language_combo_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BrandSvgImage(
                                    modelUrl = selectedLanguage.flagAssetUrl,
                                    contentDescription = selectedLanguage.nativeName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(30.dp)
                                        .height(20.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .testTag("selected_language_flag")
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = selectedLanguage.nativeName,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = appString(R.string.settings_language_title),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = languageMenuExpanded,
                            onDismissRequest = { languageMenuExpanded = false }
                        ) {
                            AppLanguage.entries.forEach { language ->
                                val isCurrent = language == selectedLanguage
                                DropdownMenuItem(
                                    leadingIcon = {
                                        BrandSvgImage(
                                            modelUrl = language.flagAssetUrl,
                                            contentDescription = language.nativeName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .width(28.dp)
                                                .height(19.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .testTag("flag_${language.name.lowercase()}")
                                        )
                                    },
                                    text = {
                                        Text(
                                            text = language.nativeName,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                                            ),
                                            color = if (isCurrent) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    },
                                    trailingIcon = if (isCurrent) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onClick = {
                                        languageMenuExpanded = false
                                        onLanguageChange(language)
                                    },
                                    modifier = Modifier.testTag("language_option_${language.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = appString(R.string.settings_keyboard_layout_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    KeyboardLayoutCombo(
                        selectedLayout = activeProfile.keyboardLayout,
                        selectedLanguage = selectedLanguage,
                        onSelectLayout = onKeyboardLayoutChange
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (powerSaverMode) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                border = BorderStroke(
                    1.dp,
                    if (powerSaverMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatterySaver,
                            contentDescription = appString(R.string.settings_eco_cd),
                            tint = if (powerSaverMode) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = appString(R.string.settings_eco_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = appString(R.string.settings_eco_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = powerSaverMode,
                        onCheckedChange = onPowerSaverChange,
                        modifier = Modifier.testTag("switch_power_saver")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SliderSettingRow(
                        label = appString(R.string.settings_trackpad_sensitivity),
                        value = activeProfile.pointerSensitivity,
                        valueRange = 0.5f..3.0f,
                        onValueChange = onPointerSensitivityChange,
                        tag = "slider_pointer_sensitivity"
                    )
                    SliderSettingRow(
                        label = appString(R.string.settings_scroll_speed),
                        value = activeProfile.scrollSensitivity,
                        valueRange = 0.5f..3.0f,
                        onValueChange = onScrollSensitivityChange,
                        tag = "slider_scroll_sensitivity"
                    )
                    if (isAirMouseAvailable) {
                        SliderSettingRow(
                            label = appString(R.string.settings_air_sensitivity),
                            value = activeProfile.airMouseSensitivity,
                            valueRange = 0.5f..3.0f,
                            onValueChange = onAirMouseSensitivityChange,
                            tag = "slider_air_sensitivity"
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ToggleSettingRow(
                        title = appString(R.string.settings_tap_to_click_title),
                        subtitle = appString(R.string.settings_tap_to_click_subtitle),
                        checked = activeProfile.tapToClick,
                        onCheckedChange = onTapToClickChange,
                        tag = "switch_tap_to_click"
                    )
                    ToggleSettingRow(
                        title = appString(R.string.settings_two_finger_right_title),
                        subtitle = appString(R.string.settings_two_finger_right_subtitle),
                        checked = activeProfile.twoFingerRightClick,
                        onCheckedChange = onTwoFingerRightClickChange,
                        tag = "switch_two_finger_right"
                    )
                    ToggleSettingRow(
                        title = appString(R.string.settings_natural_scroll_title),
                        subtitle = appString(R.string.settings_natural_scroll_subtitle),
                        checked = activeProfile.naturalScroll,
                        onCheckedChange = onNaturalScrollChange,
                        tag = "switch_natural_scroll"
                    )
                    ToggleSettingRow(
                        title = appString(R.string.settings_virtual_mouse_title),
                        subtitle = appString(R.string.settings_virtual_mouse_subtitle),
                        checked = activeProfile.showMouseButtons,
                        onCheckedChange = onShowMouseButtonsChange,
                        tag = "switch_show_mouse_buttons"
                    )
                    if (activeProfile.showMouseButtons) {
                        MouseButtonsPositionSelector(
                            selectedPosition = activeProfile.mouseButtonsPosition,
                            onSelectPosition = onMouseButtonsPositionChange
                        )
                    }
                    ToggleSettingRow(
                        title = appString(R.string.settings_left_handed_title),
                        subtitle = appString(R.string.settings_left_handed_subtitle),
                        checked = activeProfile.swapMouseButtons,
                        onCheckedChange = onSwapMouseButtonsChange,
                        tag = "switch_swap_mouse_buttons"
                    )
                    ToggleSettingRow(
                        title = appString(R.string.settings_haptic_title),
                        subtitle = if (powerSaverMode) {
                            appString(R.string.settings_haptic_paused_eco)
                        } else {
                            appString(R.string.settings_haptic_subtitle)
                        },
                        checked = activeProfile.hapticFeedback,
                        onCheckedChange = onHapticFeedbackChange,
                        tag = "switch_haptic_feedback"
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gesture,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = appString(R.string.settings_gestures_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = appString(R.string.settings_gestures_count, activeProfile.swipeGestures.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onOpenGestureEditor,
                        modifier = Modifier.testTag("open_gesture_editor_button")
                    ) {
                        Text(appString(R.string.action_edit))
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BrandSvgImage(
                            modelUrl = BrandAssets.ASSET_TARGET_SVG,
                            contentDescription = appString(R.string.cd_brand_logo),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = appString(R.string.settings_about_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = appString(R.string.settings_about_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onOpenAbout,
                        modifier = Modifier.testTag("open_about_button")
                    ) {
                        Text(appString(R.string.action_about))
                    }
                }
            }
        }
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${((value * 10).roundToInt() / 10f)}x",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
fun KeyboardLayoutCombo(
    selectedLayout: KeyboardLayout,
    selectedLanguage: AppLanguage,
    onSelectLayout: (KeyboardLayout) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("keyboard_layout_combo_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandSvgImage(
                    modelUrl = selectedLayout.flagAssetUrl,
                    contentDescription = selectedLayout.localizedLabel(selectedLanguage),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(30.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .testTag("selected_keyboard_layout_flag")
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = selectedLayout.localizedLabel(selectedLanguage),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = appString(R.string.settings_keyboard_layout_title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            KeyboardLayout.entries.forEach { layout ->
                val isCurrent = layout == selectedLayout
                val label = layout.localizedLabel(selectedLanguage)
                DropdownMenuItem(
                    leadingIcon = {
                        BrandSvgImage(
                            modelUrl = layout.flagAssetUrl,
                            contentDescription = label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(28.dp)
                                .height(19.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .testTag("layout_flag_${layout.name.lowercase()}")
                        )
                    },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    },
                    trailingIcon = if (isCurrent) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelectLayout(layout)
                    },
                    modifier = Modifier.testTag("layout_${layout.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun MouseButtonsPositionSelector(
    selectedPosition: MouseButtonsPosition,
    onSelectPosition: (MouseButtonsPosition) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = appString(R.string.settings_mouse_buttons_position_title),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                MouseButtonsPosition.TOP to appString(R.string.mouse_buttons_position_top),
                MouseButtonsPosition.BOTTOM to appString(R.string.mouse_buttons_position_bottom)
            ).forEach { (position, label) ->
                val selected = selectedPosition == position
                Surface(
                    onClick = { onSelectPosition(position) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mouse_buttons_pos_${position.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
    }
}
