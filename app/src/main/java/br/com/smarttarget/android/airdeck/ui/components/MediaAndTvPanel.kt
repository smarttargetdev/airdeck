package br.com.smarttarget.android.airdeck.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.hid.HidConstants
import br.com.smarttarget.android.airdeck.ui.appString

@Composable
fun MediaAndTvPanel(
    @Suppress("UNUSED_PARAMETER") hapticEnabled: Boolean,
    onSendKey: (keyCode: Int, label: String) -> Unit,
    onSendConsumer: (mask: Int, label: String) -> Unit,
    modifier: Modifier = Modifier
) {
    fun triggerHaptic() = Unit

    val backLabel = appString(R.string.media_back)
    val homeLabel = appString(R.string.media_home)
    val searchLabel = appString(R.string.media_search)
    val upLabel = appString(R.string.media_up)
    val downLabel = appString(R.string.media_down)
    val leftLabel = appString(R.string.media_left)
    val rightLabel = appString(R.string.media_right)
    val prevLabel = appString(R.string.media_prev)
    val playPauseCd = appString(R.string.media_play_pause_cd)
    val stopCd = appString(R.string.media_stop_cd)
    val nextLabel = appString(R.string.media_next)
    val volDownLabel = appString(R.string.media_vol_down)
    val muteLabel = appString(R.string.media_mute)
    val volUpLabel = appString(R.string.media_vol_up)
    val volDownFeedback = appString(R.string.media_vol_down_feedback)
    val volUpFeedback = appString(R.string.media_vol_up_feedback)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxSize()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .testTag("media_and_tv_panel")
        ) {
            val compact = maxHeight < 360.dp
            val dpadBtnSize = if (compact) 48.dp else 56.dp
            val okSize = if (compact) 56.dp else 72.dp
            val minPanelHeight = maxHeight
            val minSectionGap = if (compact) 10.dp else 16.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = minPanelHeight)
                    .padding(if (compact) 12.dp else 16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        MediaPillButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            label = backLabel,
                            onClick = {
                                triggerHaptic()
                                onSendConsumer(HidConstants.CONSUMER_AC_BACK, backLabel)
                            },
                            buttonTag = "media_back_button"
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        MediaPillButton(
                            icon = Icons.Rounded.Home,
                            label = homeLabel,
                            onClick = {
                                triggerHaptic()
                                onSendConsumer(HidConstants.CONSUMER_AC_HOME, homeLabel)
                            },
                            buttonTag = "media_home_button"
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        MediaPillButton(
                            icon = Icons.Rounded.Search,
                            label = searchLabel,
                            onClick = {
                                triggerHaptic()
                                onSendConsumer(HidConstants.CONSUMER_AC_SEARCH, searchLabel)
                            },
                            buttonTag = "media_search_button"
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(vertical = minSectionGap),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
                ) {
                    DPadButton(
                        icon = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = upLabel,
                        size = dpadBtnSize,
                        onClick = {
                            triggerHaptic()
                            onSendKey(HidConstants.KEY_UP, upLabel)
                        },
                        modifier = Modifier.testTag("dpad_up")
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DPadButton(
                            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = leftLabel,
                            size = dpadBtnSize,
                            onClick = {
                                triggerHaptic()
                                onSendKey(HidConstants.KEY_LEFT, leftLabel)
                            },
                            modifier = Modifier.testTag("dpad_left")
                        )
                        Surface(
                            onClick = {
                                triggerHaptic()
                                onSendKey(HidConstants.KEY_ENTER, "OK")
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .size(okSize)
                                .testTag("dpad_ok")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "OK",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        DPadButton(
                            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = rightLabel,
                            size = dpadBtnSize,
                            onClick = {
                                triggerHaptic()
                                onSendKey(HidConstants.KEY_RIGHT, rightLabel)
                            },
                            modifier = Modifier.testTag("dpad_right")
                        )
                    }
                    DPadButton(
                        icon = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = downLabel,
                        size = dpadBtnSize,
                        onClick = {
                            triggerHaptic()
                            onSendKey(HidConstants.KEY_DOWN, downLabel)
                        },
                        modifier = Modifier.testTag("dpad_down")
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MediaIconButton(
                            icon = Icons.Rounded.SkipPrevious,
                            contentDescription = prevLabel,
                            onClick = {
                                triggerHaptic()
                                onSendConsumer(HidConstants.CONSUMER_PREV, prevLabel)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("media_prev_button")
                        )
                        MediaIconButton(
                            icon = Icons.Rounded.PlayArrow,
                            contentDescription = playPauseCd,
                            highlighted = true,
                            onClick = {
                                triggerHaptic()
                                onSendConsumer(HidConstants.CONSUMER_PLAY_PAUSE, "Play/Pause")
                            },
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("media_play_pause_button")
                        )
                        MediaIconButton(
                            icon = Icons.Rounded.Stop,
                            contentDescription = stopCd,
                            onClick = {
                                triggerHaptic()
                                onSendConsumer(HidConstants.CONSUMER_STOP, "Stop")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("media_stop_button")
                        )
                        MediaIconButton(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = nextLabel,
                            onClick = {
                                triggerHaptic()
                                onSendConsumer(HidConstants.CONSUMER_NEXT, nextLabel)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("media_next_button")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            MediaPillButton(
                                icon = Icons.AutoMirrored.Rounded.VolumeDown,
                                label = volDownLabel,
                                onClick = {
                                    triggerHaptic()
                                    onSendConsumer(HidConstants.CONSUMER_VOL_DOWN, volDownFeedback)
                                },
                                buttonTag = "media_vol_down"
                            )
                        }
                        Box(modifier = Modifier.weight(0.9f)) {
                            MediaPillButton(
                                icon = Icons.AutoMirrored.Rounded.VolumeOff,
                                label = muteLabel,
                                onClick = {
                                    triggerHaptic()
                                    onSendConsumer(HidConstants.CONSUMER_MUTE, muteLabel)
                                },
                                buttonTag = "media_mute"
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            MediaPillButton(
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                label = volUpLabel,
                                onClick = {
                                    triggerHaptic()
                                    onSendConsumer(HidConstants.CONSUMER_VOL_UP, volUpFeedback)
                                },
                                buttonTag = "media_vol_up"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DPadButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .size(size)
            .minimumInteractiveComponentSize()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun MediaIconButton(
    icon: ImageVector,
    contentDescription: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (highlighted) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MediaPillButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    buttonTag: String,
    modifier: Modifier = Modifier
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        },
        state = rememberTooltipState(),
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .minimumInteractiveComponentSize()
                .testTag(buttonTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
