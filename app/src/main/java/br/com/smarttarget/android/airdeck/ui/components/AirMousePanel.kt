package br.com.smarttarget.android.airdeck.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.SensorsOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.domain.MouseButtonsPosition
import br.com.smarttarget.android.airdeck.ui.TouchGestureEvent
import br.com.smarttarget.android.airdeck.ui.appString

@Composable
fun AirMousePanel(
    isAvailable: Boolean,
    isStreaming: Boolean,
    yawRate: Float,
    pitchRate: Float,
    swapMouseButtons: Boolean,
    hapticEnabled: Boolean,
    animationsEnabled: Boolean,
    isDragLocked: Boolean,
    isLeftPressed: Boolean,
    isMiddlePressed: Boolean,
    isRightPressed: Boolean,
    onToggleStreaming: () -> Unit,
    onSetHeld: (Boolean) -> Unit,
    onRecenter: () -> Unit,
    onTouchGesture: (TouchGestureEvent) -> Unit,
    modifier: Modifier = Modifier,
    mouseButtonsPosition: MouseButtonsPosition = MouseButtonsPosition.TOP
) {
    val view = LocalView.current
    val activeColor by animateColorAsState(
        targetValue = if (isStreaming) {
            MaterialTheme.colorScheme.secondary
        } else {
            MaterialTheme.colorScheme.outline
        },
        animationSpec = if (animationsEnabled) tween(200) else tween(0),
        label = "air_mouse_color"
    )
    val surfaceShape = if (mouseButtonsPosition == MouseButtonsPosition.TOP) {
        RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 0.dp,
            bottomStart = 22.dp,
            bottomEnd = 22.dp
        )
    } else {
        RoundedCornerShape(
            topStart = 22.dp,
            topEnd = 22.dp,
            bottomStart = 0.dp,
            bottomEnd = 0.dp
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (mouseButtonsPosition == MouseButtonsPosition.TOP) {
            MouseSilhouetteBar(
                swapMouseButtons = swapMouseButtons,
                animationsEnabled = animationsEnabled,
                isDragLocked = isDragLocked,
                isLeftPressed = isLeftPressed,
                isMiddlePressed = isMiddlePressed,
                isRightPressed = isRightPressed,
                onTouchGesture = onTouchGesture,
                position = MouseButtonsPosition.TOP
            )
        }

        Surface(
            shape = surfaceShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(if (isStreaming) 1.5.dp else 1.dp, activeColor),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("air_mouse_surface")
        ) {
            if (!isAvailable) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SensorsOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = appString(R.string.air_gyro_unavailable),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = appString(R.string.air_gyro_unavailable_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = appString(R.string.air_mouse_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isStreaming) {
                                    appString(R.string.air_status_active)
                                } else {
                                    appString(R.string.air_status_paused)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isStreaming) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (hapticEnabled) {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                }
                                onRecenter()
                            },
                            modifier = Modifier.testTag("air_mouse_recenter")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CenterFocusStrong,
                                contentDescription = appString(R.string.air_recenter_cd),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(appString(R.string.air_zero), style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    val primaryColor = MaterialTheme.colorScheme.secondary
                    val trackColor = MaterialTheme.colorScheme.outline
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .pointerInput(isAvailable) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    onSetHeld(true)
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        if (event.changes.none { it.pressed }) break
                                    }
                                    onSetHeld(false)
                                }
                            }
                            .testTag("air_mouse_hold_pad"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.minDimension / 2f - 6.dp.toPx()
                            drawCircle(
                                color = trackColor,
                                radius = radius,
                                center = center,
                                style = Stroke(width = 2.dp.toPx())
                            )
                            drawCircle(
                                color = trackColor.copy(alpha = 0.5f),
                                radius = radius * 0.5f,
                                center = center,
                                style = Stroke(width = 1.dp.toPx())
                            )
                            val offsetX = (-yawRate * 18f).coerceIn(-radius * 0.65f, radius * 0.65f)
                            val offsetY = (-pitchRate * 18f).coerceIn(-radius * 0.65f, radius * 0.65f)
                            drawCircle(
                                color = if (isStreaming) primaryColor else primaryColor.copy(alpha = 0.45f),
                                radius = 14.dp.toPx(),
                                center = Offset(center.x + offsetX, center.y + offsetY)
                            )
                        }
                        Text(
                            text = if (isStreaming) appString(R.string.air_moving) else appString(R.string.air_hold),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = {
                            if (hapticEnabled) {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            }
                            onToggleStreaming()
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isStreaming) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            contentColor = if (isStreaming) {
                                MaterialTheme.colorScheme.onSecondary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        ),
                        border = BorderStroke(1.dp, activeColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("air_mouse_lock_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sensors,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isStreaming) appString(R.string.air_lock_on) else appString(R.string.air_lock_off),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        if (mouseButtonsPosition == MouseButtonsPosition.BOTTOM) {
            MouseSilhouetteBar(
                swapMouseButtons = swapMouseButtons,
                animationsEnabled = animationsEnabled,
                isDragLocked = isDragLocked,
                isLeftPressed = isLeftPressed,
                isMiddlePressed = isMiddlePressed,
                isRightPressed = isRightPressed,
                onTouchGesture = onTouchGesture,
                position = MouseButtonsPosition.BOTTOM
            )
        }
    }
}
