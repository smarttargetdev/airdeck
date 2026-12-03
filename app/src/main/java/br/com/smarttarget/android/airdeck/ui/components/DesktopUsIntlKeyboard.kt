package br.com.smarttarget.android.airdeck.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.hid.HidConstants
import br.com.smarttarget.android.airdeck.ui.KeyboardModifier
import br.com.smarttarget.android.airdeck.ui.ModifierState
import br.com.smarttarget.android.airdeck.ui.appString

private sealed interface DesktopKeyKind {
    data class Standard(
        val keyCode: Int,
        val primary: String,
        val shifted: String? = null,
        val altGr: String? = null,
        val isLetter: Boolean = false,
        val icon: ImageVector? = null,
        val contentDescription: String = primary,
        val feedbackLabel: String = primary,
        val accentRole: KeyAccentRole = KeyAccentRole.ALPHA
    ) : DesktopKeyKind

    data class ModifierKey(
        val modifierType: KeyboardModifier,
        val label: String
    ) : DesktopKeyKind

    data object CapsLock : DesktopKeyKind
}

private enum class KeyAccentRole {
    ALPHA,
    FUNCTION,
    MODIFIER_SURFACE,
    ENTER_PRIMARY
}

private data class DesktopKeySpec(
    val weight: Float,
    val tag: String,
    val kind: DesktopKeyKind
)

@Composable
fun DesktopUsIntlKeyboard(
    modifiers: ModifierState,
    capsLockEnabled: Boolean,
    lastKeyFeedback: String,
    animationsEnabled: Boolean,
    onToggleModifier: (KeyboardModifier) -> Unit,
    onToggleCapsLock: () -> Unit,
    onToggleStickyLock: () -> Unit,
    onSendKey: (keyCode: Int, label: String) -> Unit,
    onAndroidBack: () -> Unit = {},
    onAndroidHome: () -> Unit = {},
    onAndroidAppSwitch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val spaceLabel = appString(R.string.kb_space_label)
    val spaceFeedback = appString(R.string.kb_space_feedback)
    val upArrowCd = appString(R.string.kb_arrow_up_cd)
    val leftArrowCd = appString(R.string.kb_arrow_left_cd)
    val downArrowCd = appString(R.string.kb_arrow_down_cd)
    val rightArrowCd = appString(R.string.kb_arrow_right_cd)
    val androidBackLabel = appString(R.string.kb_android_back_label)
    val androidBackCd = appString(R.string.kb_android_back_cd)
    val androidHomeLabel = appString(R.string.kb_android_home_label)
    val androidHomeCd = appString(R.string.kb_android_home_cd)
    val androidRecentsLabel = appString(R.string.kb_android_recents_label)
    val androidRecentsCd = appString(R.string.kb_android_recents_cd)
    val rows = remember(spaceLabel, spaceFeedback, upArrowCd, leftArrowCd, downArrowCd, rightArrowCd) {
        buildUsIntlDesktopRows(
            spaceLabel = spaceLabel,
            spaceFeedback = spaceFeedback,
            upArrowCd = upArrowCd,
            leftArrowCd = leftArrowCd,
            downArrowCd = downArrowCd,
            rightArrowCd = rightArrowCd
        )
    }
    val uppercaseLetters = modifiers.shift xor capsLockEnabled

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.testTag("desktop_keyboard_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Compact chassis header strip with Android navigation controls and modifier LEDs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    AndroidNavControlButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        label = androidBackLabel,
                        contentDescription = androidBackCd,
                        onClick = onAndroidBack,
                        modifier = Modifier.testTag("android_nav_back")
                    )
                    AndroidNavControlButton(
                        icon = Icons.Rounded.Home,
                        label = androidHomeLabel,
                        contentDescription = androidHomeCd,
                        onClick = onAndroidHome,
                        modifier = Modifier.testTag("android_nav_home")
                    )
                    AndroidNavControlButton(
                        icon = Icons.Rounded.ViewCarousel,
                        label = androidRecentsLabel,
                        contentDescription = androidRecentsCd,
                        onClick = onAndroidAppSwitch,
                        modifier = Modifier.testTag("android_nav_recents")
                    )
                    if (capsLockEnabled) {
                        LedPill(label = "CAPS", color = MaterialTheme.colorScheme.tertiary)
                    }
                    if (modifiers.shift) {
                        LedPill(label = "SHIFT", color = MaterialTheme.colorScheme.primary)
                    }
                    if (modifiers.rightAlt) {
                        LedPill(label = "ALTGR", color = MaterialTheme.colorScheme.secondary)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (lastKeyFeedback.isNotBlank()) {
                        Text(
                            text = lastKeyFeedback,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        onClick = onToggleStickyLock,
                        shape = RoundedCornerShape(6.dp),
                        color = if (modifiers.stickyLock) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            1.dp,
                            if (modifiers.stickyLock) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier.testTag("desktop_key_sticky_lock")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (modifiers.stickyLock) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = appString(R.string.kb_sticky_lock_cd),
                                tint = if (modifiers.stickyLock) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = appString(R.string.kb_sticky_lock_label),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = if (modifiers.stickyLock) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            // 6-row Desktop ANSI US International Key Matrix
            rows.forEachIndexed { rowIndex, rowKeys ->
                val rowWeight = if (rowIndex == 0) 0.78f else 1f
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(rowWeight),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rowKeys.forEach { spec ->
                        DesktopKeyCap(
                            spec = spec,
                            modifiers = modifiers,
                            capsLockEnabled = capsLockEnabled,
                            uppercaseLetters = uppercaseLetters,
                            animationsEnabled = animationsEnabled,
                            onToggleModifier = onToggleModifier,
                            onToggleCapsLock = onToggleCapsLock,
                            onSendKey = onSendKey,
                            modifier = Modifier
                                .weight(spec.weight)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopKeyCap(
    spec: DesktopKeySpec,
    modifiers: ModifierState,
    capsLockEnabled: Boolean,
    uppercaseLetters: Boolean,
    animationsEnabled: Boolean,
    onToggleModifier: (KeyboardModifier) -> Unit,
    onToggleCapsLock: () -> Unit,
    onSendKey: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = when (val k = spec.kind) {
        is DesktopKeyKind.ModifierKey -> when (k.modifierType) {
            KeyboardModifier.CTRL -> modifiers.ctrl
            KeyboardModifier.SHIFT -> modifiers.shift
            KeyboardModifier.ALT -> modifiers.alt
            KeyboardModifier.RIGHT_ALT -> modifiers.rightAlt
            KeyboardModifier.GUI -> modifiers.gui
        }
        DesktopKeyKind.CapsLock -> capsLockEnabled
        is DesktopKeyKind.Standard -> false
    }

    val isEnterPrimary = (spec.kind as? DesktopKeyKind.Standard)?.accentRole == KeyAccentRole.ENTER_PRIMARY
    val isModifierOrFunc = spec.kind !is DesktopKeyKind.Standard ||
        spec.kind.accentRole == KeyAccentRole.FUNCTION ||
        spec.kind.accentRole == KeyAccentRole.MODIFIER_SURFACE

    val targetContainer = when {
        isActive -> MaterialTheme.colorScheme.primary
        isEnterPrimary -> MaterialTheme.colorScheme.primaryContainer
        isModifierOrFunc -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val targetBorder = when {
        isActive || isEnterPrimary -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }

    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = if (animationsEnabled) tween(90) else tween(0),
        label = "key_bg"
    )
    val contentColor = when {
        isActive -> MaterialTheme.colorScheme.onPrimary
        isEnterPrimary -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = {
            when (val k = spec.kind) {
                is DesktopKeyKind.ModifierKey -> onToggleModifier(k.modifierType)
                DesktopKeyKind.CapsLock -> onToggleCapsLock()
                is DesktopKeyKind.Standard -> onSendKey(k.keyCode, k.feedbackLabel)
            }
        },
        shape = RoundedCornerShape(7.dp),
        color = containerColor,
        border = BorderStroke(1.dp, targetBorder),
        modifier = modifier.testTag(spec.tag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp, vertical = 2.dp)
        ) {
            when (val k = spec.kind) {
                is DesktopKeyKind.ModifierKey -> {
                    Text(
                        text = k.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                DesktopKeyKind.CapsLock -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                if (capsLockEnabled) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                    Text(
                        text = "Caps",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = contentColor,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is DesktopKeyKind.Standard -> {
                    if (k.icon != null) {
                        Icon(
                            imageVector = k.icon,
                            contentDescription = k.contentDescription,
                            tint = contentColor,
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.Center)
                        )
                    } else if (k.shifted != null) {
                        // Top-left Shift symbol + bottom-left/center primary + optional bottom-right AltGr legend
                        Text(
                            text = k.shifted,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp,
                                lineHeight = 10.sp,
                                fontWeight = if (modifiers.shift) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (modifiers.shift) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                            },
                            maxLines = 1,
                            modifier = Modifier.align(Alignment.TopStart)
                        )
                        Text(
                            text = k.primary,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (modifiers.shift) {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            } else {
                                contentColor
                            },
                            maxLines = 1,
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                        if (k.altGr != null) {
                            Text(
                                text = k.altGr,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.5.sp,
                                    fontWeight = if (modifiers.rightAlt) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (modifiers.rightAlt) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.68f)
                                },
                                maxLines = 1,
                                modifier = Modifier.align(Alignment.BottomEnd)
                            )
                        }
                    } else if (k.isLetter) {
                        val letterText = if (uppercaseLetters) k.primary.uppercase() else k.primary.lowercase()
                        Text(
                            text = letterText,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = contentColor,
                            maxLines = 1,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        if (k.altGr != null) {
                            Text(
                                text = k.altGr,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp
                                ),
                                color = if (modifiers.rightAlt) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                },
                                maxLines = 1,
                                modifier = Modifier.align(Alignment.BottomEnd)
                            )
                        }
                    } else {
                        Text(
                            text = k.primary,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AndroidNavControlButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LedPill(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = color,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}

private fun letterKey(
    keyCode: Int,
    letter: String,
    altGr: String? = null
): DesktopKeySpec = DesktopKeySpec(
    weight = 1f,
    tag = "desktop_key_${letter.lowercase()}",
    kind = DesktopKeyKind.Standard(
        keyCode = keyCode,
        primary = letter,
        altGr = altGr,
        isLetter = true,
        feedbackLabel = letter.uppercase()
    )
)

private fun buildUsIntlDesktopRows(
    spaceLabel: String,
    spaceFeedback: String,
    upArrowCd: String,
    leftArrowCd: String,
    downArrowCd: String,
    rightArrowCd: String
): List<List<DesktopKeySpec>> = listOf(
    // Row 1: Function Row (Esc, F1..F12, PrtSc, Del)
    listOf(
        DesktopKeySpec(
            weight = 1.1f,
            tag = "desktop_key_esc",
            kind = DesktopKeyKind.Standard(
                HidConstants.KEY_ESCAPE,
                primary = "Esc",
                feedbackLabel = "Esc",
                accentRole = KeyAccentRole.FUNCTION
            )
        ),
        DesktopKeySpec(1f, "desktop_key_f1", DesktopKeyKind.Standard(HidConstants.KEY_F1, "F1", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f2", DesktopKeyKind.Standard(HidConstants.KEY_F2, "F2", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f3", DesktopKeyKind.Standard(HidConstants.KEY_F3, "F3", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f4", DesktopKeyKind.Standard(HidConstants.KEY_F4, "F4", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f5", DesktopKeyKind.Standard(HidConstants.KEY_F5, "F5", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f6", DesktopKeyKind.Standard(HidConstants.KEY_F6, "F6", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f7", DesktopKeyKind.Standard(HidConstants.KEY_F7, "F7", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f8", DesktopKeyKind.Standard(HidConstants.KEY_F8, "F8", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f9", DesktopKeyKind.Standard(HidConstants.KEY_F9, "F9", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f10", DesktopKeyKind.Standard(HidConstants.KEY_F10, "F10", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f11", DesktopKeyKind.Standard(HidConstants.KEY_F11, "F11", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_f12", DesktopKeyKind.Standard(HidConstants.KEY_F12, "F12", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1f, "desktop_key_prtsc", DesktopKeyKind.Standard(HidConstants.KEY_PRINT_SCREEN, "Prt", feedbackLabel = "PrtSc", accentRole = KeyAccentRole.FUNCTION)),
        DesktopKeySpec(1.2f, "desktop_key_del", DesktopKeyKind.Standard(HidConstants.KEY_DELETE, "Del", accentRole = KeyAccentRole.FUNCTION))
    ),
    // Row 2: Number Row (US International)
    listOf(
        DesktopKeySpec(1f, "desktop_key_grave", DesktopKeyKind.Standard(HidConstants.KEY_GRAVE, "`", shifted = "~", feedbackLabel = "`")),
        DesktopKeySpec(1f, "desktop_key_1", DesktopKeyKind.Standard(HidConstants.KEY_1, "1", shifted = "!", altGr = "¡")),
        DesktopKeySpec(1f, "desktop_key_2", DesktopKeyKind.Standard(HidConstants.KEY_2, "2", shifted = "@", altGr = "²")),
        DesktopKeySpec(1f, "desktop_key_3", DesktopKeyKind.Standard(HidConstants.KEY_3, "3", shifted = "#", altGr = "³")),
        DesktopKeySpec(1f, "desktop_key_4", DesktopKeyKind.Standard(HidConstants.KEY_4, "4", shifted = "$", altGr = "¤")),
        DesktopKeySpec(1f, "desktop_key_5", DesktopKeyKind.Standard(HidConstants.KEY_5, "5", shifted = "%", altGr = "€")),
        DesktopKeySpec(1f, "desktop_key_6", DesktopKeyKind.Standard(HidConstants.KEY_6, "6", shifted = "^")),
        DesktopKeySpec(1f, "desktop_key_7", DesktopKeyKind.Standard(HidConstants.KEY_7, "7", shifted = "&")),
        DesktopKeySpec(1f, "desktop_key_8", DesktopKeyKind.Standard(HidConstants.KEY_8, "8", shifted = "*")),
        DesktopKeySpec(1f, "desktop_key_9", DesktopKeyKind.Standard(HidConstants.KEY_9, "9", shifted = "(")),
        DesktopKeySpec(1f, "desktop_key_0", DesktopKeyKind.Standard(HidConstants.KEY_0, "0", shifted = ")")),
        DesktopKeySpec(1f, "desktop_key_minus", DesktopKeyKind.Standard(HidConstants.KEY_MINUS, "-", shifted = "_")),
        DesktopKeySpec(1f, "desktop_key_equal", DesktopKeyKind.Standard(HidConstants.KEY_EQUAL, "=", shifted = "+")),
        DesktopKeySpec(
            weight = 2.0f,
            tag = "desktop_key_backspace",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_BACKSPACE,
                primary = "Bksp",
                icon = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                feedbackLabel = "Backspace",
                accentRole = KeyAccentRole.MODIFIER_SURFACE
            )
        )
    ),
    // Row 3: QWERTY Top Row
    listOf(
        DesktopKeySpec(
            weight = 1.5f,
            tag = "desktop_key_tab",
            kind = DesktopKeyKind.Standard(HidConstants.KEY_TAB, "Tab", accentRole = KeyAccentRole.MODIFIER_SURFACE)
        ),
        letterKey(HidConstants.KEY_Q, "Q"),
        letterKey(HidConstants.KEY_W, "W"),
        letterKey(HidConstants.KEY_E, "E", altGr = "é"),
        letterKey(HidConstants.KEY_R, "R"),
        letterKey(HidConstants.KEY_T, "T"),
        letterKey(HidConstants.KEY_Y, "Y"),
        letterKey(HidConstants.KEY_U, "U", altGr = "ú"),
        letterKey(HidConstants.KEY_I, "I", altGr = "í"),
        letterKey(HidConstants.KEY_O, "O", altGr = "ó"),
        letterKey(HidConstants.KEY_P, "P"),
        DesktopKeySpec(1f, "desktop_key_lbracket", DesktopKeyKind.Standard(HidConstants.KEY_LEFT_BRACKET, "[", shifted = "{")),
        DesktopKeySpec(1f, "desktop_key_rbracket", DesktopKeyKind.Standard(HidConstants.KEY_RIGHT_BRACKET, "]", shifted = "}")),
        DesktopKeySpec(1.5f, "desktop_key_backslash", DesktopKeyKind.Standard(HidConstants.KEY_BACKSLASH, "\\", shifted = "|"))
    ),
    // Row 4: ASDF Home Row
    listOf(
        DesktopKeySpec(1.75f, "desktop_key_caps", DesktopKeyKind.CapsLock),
        letterKey(HidConstants.KEY_A, "A", altGr = "á"),
        letterKey(HidConstants.KEY_S, "S"),
        letterKey(HidConstants.KEY_D, "D"),
        letterKey(HidConstants.KEY_F, "F"),
        letterKey(HidConstants.KEY_G, "G"),
        letterKey(HidConstants.KEY_H, "H"),
        letterKey(HidConstants.KEY_J, "J"),
        letterKey(HidConstants.KEY_K, "K"),
        letterKey(HidConstants.KEY_L, "L"),
        DesktopKeySpec(1f, "desktop_key_semicolon", DesktopKeyKind.Standard(HidConstants.KEY_SEMICOLON, ";", shifted = ":")),
        DesktopKeySpec(1f, "desktop_key_apostrophe", DesktopKeyKind.Standard(HidConstants.KEY_APOSTROPHE, "'", shifted = "\"", altGr = "´")),
        DesktopKeySpec(
            weight = 2.25f,
            tag = "desktop_key_enter",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_ENTER,
                primary = "Enter",
                icon = Icons.AutoMirrored.Rounded.KeyboardReturn,
                contentDescription = "Enter",
                feedbackLabel = "Enter",
                accentRole = KeyAccentRole.ENTER_PRIMARY
            )
        )
    ),
    // Row 5: ZXCV Row + Up Arrow
    listOf(
        DesktopKeySpec(2.25f, "desktop_key_shift_left", DesktopKeyKind.ModifierKey(KeyboardModifier.SHIFT, "⇧ Shift")),
        letterKey(HidConstants.KEY_Z, "Z"),
        letterKey(HidConstants.KEY_X, "X"),
        letterKey(HidConstants.KEY_C, "C"),
        letterKey(HidConstants.KEY_V, "V"),
        letterKey(HidConstants.KEY_B, "B"),
        letterKey(HidConstants.KEY_N, "N", altGr = "ñ"),
        letterKey(HidConstants.KEY_M, "M"),
        DesktopKeySpec(1f, "desktop_key_comma", DesktopKeyKind.Standard(HidConstants.KEY_COMMA, ",", shifted = "<", altGr = "ç")),
        DesktopKeySpec(1f, "desktop_key_period", DesktopKeyKind.Standard(HidConstants.KEY_PERIOD, ".", shifted = ">")),
        DesktopKeySpec(1f, "desktop_key_slash", DesktopKeyKind.Standard(HidConstants.KEY_SLASH, "/", shifted = "?", altGr = "¿")),
        DesktopKeySpec(
            weight = 1f,
            tag = "desktop_key_up",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_UP,
                primary = "↑",
                icon = Icons.Rounded.KeyboardArrowUp,
                contentDescription = upArrowCd,
                feedbackLabel = "↑",
                accentRole = KeyAccentRole.MODIFIER_SURFACE
            )
        ),
        DesktopKeySpec(1.75f, "desktop_key_shift_right", DesktopKeyKind.ModifierKey(KeyboardModifier.SHIFT, "Shift ⇧"))
    ),
    // Row 6: Bottom Modifiers + Space + AltGr + Arrow Cluster
    listOf(
        DesktopKeySpec(1.25f, "desktop_key_ctrl_left", DesktopKeyKind.ModifierKey(KeyboardModifier.CTRL, "Ctrl")),
        DesktopKeySpec(1.1f, "desktop_key_win", DesktopKeyKind.ModifierKey(KeyboardModifier.GUI, "Win")),
        DesktopKeySpec(1.1f, "desktop_key_alt_left", DesktopKeyKind.ModifierKey(KeyboardModifier.ALT, "Alt")),
        DesktopKeySpec(
            weight = 6.15f,
            tag = "desktop_key_space",
            kind = DesktopKeyKind.Standard(HidConstants.KEY_SPACE, spaceLabel, feedbackLabel = spaceFeedback)
        ),
        DesktopKeySpec(1.25f, "desktop_key_alt_gr", DesktopKeyKind.ModifierKey(KeyboardModifier.RIGHT_ALT, "AltGr")),
        DesktopKeySpec(1.15f, "desktop_key_ctrl_right", DesktopKeyKind.ModifierKey(KeyboardModifier.CTRL, "Ctrl")),
        DesktopKeySpec(
            weight = 1f,
            tag = "desktop_key_left",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_LEFT,
                primary = "←",
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = leftArrowCd,
                feedbackLabel = "←",
                accentRole = KeyAccentRole.MODIFIER_SURFACE
            )
        ),
        DesktopKeySpec(
            weight = 1f,
            tag = "desktop_key_down",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_DOWN,
                primary = "↓",
                icon = Icons.Rounded.KeyboardArrowDown,
                contentDescription = downArrowCd,
                feedbackLabel = "↓",
                accentRole = KeyAccentRole.MODIFIER_SURFACE
            )
        ),
        DesktopKeySpec(
            weight = 1f,
            tag = "desktop_key_right",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_RIGHT,
                primary = "→",
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = rightArrowCd,
                feedbackLabel = "→",
                accentRole = KeyAccentRole.MODIFIER_SURFACE
            )
        )
    )
)
