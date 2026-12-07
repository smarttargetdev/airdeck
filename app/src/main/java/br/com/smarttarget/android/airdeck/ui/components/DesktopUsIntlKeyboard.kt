package br.com.smarttarget.android.airdeck.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.hid.HidConstants
import br.com.smarttarget.android.airdeck.hid.KeyboardLayout
import br.com.smarttarget.android.airdeck.ui.KeyboardModifier
import br.com.smarttarget.android.airdeck.ui.ModifierState
import br.com.smarttarget.android.airdeck.ui.appString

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
    DesktopKeyboard(
        keyboardLayout = KeyboardLayout.US_INTL,
        modifiers = modifiers,
        capsLockEnabled = capsLockEnabled,
        lastKeyFeedback = lastKeyFeedback,
        animationsEnabled = animationsEnabled,
        onSelectKeyboardLayout = {},
        onToggleModifier = onToggleModifier,
        onToggleCapsLock = onToggleCapsLock,
        onToggleStickyLock = onToggleStickyLock,
        onSendKey = onSendKey,
        onAndroidBack = onAndroidBack,
        onAndroidHome = onAndroidHome,
        onAndroidAppSwitch = onAndroidAppSwitch,
        modifier = modifier
    )
}

@Composable
fun DesktopKeyboard(
    keyboardLayout: KeyboardLayout,
    modifiers: ModifierState,
    capsLockEnabled: Boolean,
    lastKeyFeedback: String,
    animationsEnabled: Boolean,
    onSelectKeyboardLayout: (KeyboardLayout) -> Unit,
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
    val layoutAbnt2Short = appString(R.string.kb_layout_abnt2_short)
    val layoutUsShort = appString(R.string.kb_layout_us_short)
    val layoutToggleCd = appString(R.string.kb_layout_toggle_cd)

    val usIntlRows = remember(spaceLabel, spaceFeedback, upArrowCd, leftArrowCd, downArrowCd, rightArrowCd) {
        buildUsIntlDesktopRows(
            spaceLabel = spaceLabel,
            spaceFeedback = spaceFeedback,
            upArrowCd = upArrowCd,
            leftArrowCd = leftArrowCd,
            downArrowCd = downArrowCd,
            rightArrowCd = rightArrowCd
        )
    }
    val abnt2Matrix = remember(spaceLabel, spaceFeedback, upArrowCd, leftArrowCd, downArrowCd, rightArrowCd) {
        buildAbnt2DesktopMatrix(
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
            // Compact chassis header strip with Android navigation controls, modifier LEDs, layout switcher, and sticky lock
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
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 120.dp)
                        )
                    }
                    DesktopLayoutTogglePill(
                        layout = keyboardLayout,
                        abnt2Label = layoutAbnt2Short,
                        usLabel = layoutUsShort,
                        contentDescription = layoutToggleCd,
                        onToggle = {
                            val next = if (keyboardLayout == KeyboardLayout.ABNT2) {
                                KeyboardLayout.US_INTL
                            } else {
                                KeyboardLayout.ABNT2
                            }
                            onSelectKeyboardLayout(next)
                        }
                    )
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

            if (keyboardLayout == KeyboardLayout.ABNT2) {
                Abnt2DesktopKeyMatrix(
                    matrix = abnt2Matrix,
                    modifiers = modifiers,
                    capsLockEnabled = capsLockEnabled,
                    uppercaseLetters = uppercaseLetters,
                    animationsEnabled = animationsEnabled,
                    onToggleModifier = onToggleModifier,
                    onToggleCapsLock = onToggleCapsLock,
                    onSendKey = onSendKey,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    usIntlRows.forEachIndexed { rowIndex, rowKeys ->
                        val rowWeight = if (rowIndex == 0) 0.78f else 1f
                        DesktopKeyRow(
                            keys = rowKeys,
                            modifiers = modifiers,
                            capsLockEnabled = capsLockEnabled,
                            uppercaseLetters = uppercaseLetters,
                            animationsEnabled = animationsEnabled,
                            onToggleModifier = onToggleModifier,
                            onToggleCapsLock = onToggleCapsLock,
                            onSendKey = onSendKey,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(rowWeight)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Abnt2DesktopKeyMatrix(
    matrix: Abnt2DesktopMatrix,
    modifiers: ModifierState,
    capsLockEnabled: Boolean,
    uppercaseLetters: Boolean,
    animationsEnabled: Boolean,
    onToggleModifier: (KeyboardModifier) -> Unit,
    onToggleCapsLock: () -> Unit,
    onSendKey: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 4.dp
    Column(
        modifier = modifier.testTag("desktop_abnt2_matrix"),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        DesktopKeyRow(
            keys = matrix.functionRow,
            modifiers = modifiers,
            capsLockEnabled = capsLockEnabled,
            uppercaseLetters = uppercaseLetters,
            animationsEnabled = animationsEnabled,
            onToggleModifier = onToggleModifier,
            onToggleCapsLock = onToggleCapsLock,
            onSendKey = onSendKey,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.78f)
        )
        DesktopKeyRow(
            keys = matrix.numberRow,
            modifiers = modifiers,
            capsLockEnabled = capsLockEnabled,
            uppercaseLetters = uppercaseLetters,
            animationsEnabled = animationsEnabled,
            onToggleModifier = onToggleModifier,
            onToggleCapsLock = onToggleCapsLock,
            onSendKey = onSendKey,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        // Rows 3 + 4 share the authentic ISO/ABNT2 L-shaped Enter key on the right edge
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f)
        ) {
            val density = LocalDensity.current
            val gapPx = with(density) { gap.toPx() }
            val w = constraints.maxWidth.toFloat()
            val h = constraints.maxHeight.toFloat()
            val unitW = ((w - 13f * gapPx) / 15.0f).coerceAtLeast(1f)
            val topW = (1.5f * unitW).coerceAtLeast(1f)
            val botW = (1.25f * unitW).coerceAtLeast(1f)
            val rowH = ((h - gapPx) / 2f).coerceAtLeast(1f)
            val stepX = (topW - botW).coerceAtLeast(0f)

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    matrix.qwertyRowKeysBeforeEnter.forEach { spec ->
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
                    Spacer(modifier = Modifier.weight(1.5f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    matrix.homeRowKeysBeforeEnter.forEach { spec ->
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
                    Spacer(modifier = Modifier.weight(1.25f))
                }
            }

            if (w > 0f && h > 0f) {
                val cornerPx = with(density) { 7.dp.toPx() }.coerceAtMost(minOf(botW * 0.35f, rowH * 0.35f))
                val innerCornerPx = with(density) { 4.dp.toPx() }.coerceAtMost(minOf(stepX * 0.45f, rowH * 0.3f))
                val enterShape = remember(topW, h, stepX, rowH, cornerPx, innerCornerPx) {
                    GenericShape { _, _ ->
                        moveTo(cornerPx, 0f)
                        lineTo(topW - cornerPx, 0f)
                        quadraticTo(topW, 0f, topW, cornerPx)
                        lineTo(topW, h - cornerPx)
                        quadraticTo(topW, h, topW - cornerPx, h)
                        lineTo(stepX + cornerPx, h)
                        quadraticTo(stepX, h, stepX, h - cornerPx)
                        lineTo(stepX, rowH + innerCornerPx)
                        quadraticTo(stepX, rowH, (stepX - innerCornerPx).coerceAtLeast(cornerPx), rowH)
                        lineTo(cornerPx, rowH)
                        quadraticTo(0f, rowH, 0f, rowH - cornerPx)
                        lineTo(0f, cornerPx)
                        quadraticTo(0f, 0f, cornerPx, 0f)
                        close()
                    }
                }
                Surface(
                    onClick = { onSendKey(HidConstants.KEY_ENTER, "Enter") },
                    shape = enterShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(with(density) { topW.toDp() })
                        .fillMaxHeight()
                        .testTag("desktop_key_enter")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = with(density) { stepX.toDp() })
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                            contentDescription = "Enter",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .size(18.dp)
                                .align(Alignment.Center)
                        )
                    }
                }
            }
        }

        DesktopKeyRow(
            keys = matrix.zxcvRow,
            modifiers = modifiers,
            capsLockEnabled = capsLockEnabled,
            uppercaseLetters = uppercaseLetters,
            animationsEnabled = animationsEnabled,
            onToggleModifier = onToggleModifier,
            onToggleCapsLock = onToggleCapsLock,
            onSendKey = onSendKey,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        DesktopKeyRow(
            keys = matrix.bottomRow,
            modifiers = modifiers,
            capsLockEnabled = capsLockEnabled,
            uppercaseLetters = uppercaseLetters,
            animationsEnabled = animationsEnabled,
            onToggleModifier = onToggleModifier,
            onToggleCapsLock = onToggleCapsLock,
            onSendKey = onSendKey,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun DesktopKeyRow(
    keys: List<DesktopKeySpec>,
    modifiers: ModifierState,
    capsLockEnabled: Boolean,
    uppercaseLetters: Boolean,
    animationsEnabled: Boolean,
    onToggleModifier: (KeyboardModifier) -> Unit,
    onToggleCapsLock: () -> Unit,
    onSendKey: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        keys.forEach { spec ->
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

@Composable
private fun DesktopLayoutTogglePill(
    layout: KeyboardLayout,
    abnt2Label: String,
    usLabel: String,
    contentDescription: String,
    onToggle: () -> Unit
) {
    val isAbnt2 = layout == KeyboardLayout.ABNT2
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(6.dp),
        color = if (isAbnt2) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            1.dp,
            if (isAbnt2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .semantics { this.contentDescription = contentDescription }
            .testTag("desktop_keyboard_layout_toggle")
    ) {
        Text(
            text = if (isAbnt2) abnt2Label else usLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            ),
            color = if (isAbnt2) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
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
