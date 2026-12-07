package br.com.smarttarget.android.airdeck.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.domain.MouseButtonsPosition
import br.com.smarttarget.android.airdeck.hid.HidConstants
import br.com.smarttarget.android.airdeck.ui.TouchGestureEvent
import br.com.smarttarget.android.airdeck.ui.appString

@Composable
fun MouseSilhouetteBar(
    swapMouseButtons: Boolean,
    animationsEnabled: Boolean,
    isDragLocked: Boolean,
    isLeftPressed: Boolean,
    isMiddlePressed: Boolean,
    isRightPressed: Boolean,
    onTouchGesture: (TouchGestureEvent) -> Unit,
    modifier: Modifier = Modifier,
    position: MouseButtonsPosition = MouseButtonsPosition.TOP
) {
    val firstActive = if (swapMouseButtons) isRightPressed else (isLeftPressed || isDragLocked)
    val lastActive = if (swapMouseButtons) (isLeftPressed || isDragLocked) else isRightPressed
    val leftTooltip = if (swapMouseButtons) {
        appString(R.string.mouse_left_swapped_tooltip)
    } else {
        appString(R.string.mouse_left_tooltip)
    }
    val rightTooltip = if (swapMouseButtons) {
        appString(R.string.mouse_right_swapped_tooltip)
    } else {
        appString(R.string.mouse_right_tooltip)
    }
    val barShape = if (position == MouseButtonsPosition.TOP) {
        RoundedCornerShape(
            topStart = 22.dp,
            topEnd = 22.dp,
            bottomStart = 0.dp,
            bottomEnd = 0.dp
        )
    } else {
        RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 0.dp,
            bottomStart = 22.dp,
            bottomEnd = 22.dp
        )
    }
    val leftZoneShape = if (position == MouseButtonsPosition.TOP) {
        RoundedCornerShape(topStart = 21.dp)
    } else {
        RoundedCornerShape(bottomStart = 21.dp)
    }
    val rightZoneShape = if (position == MouseButtonsPosition.TOP) {
        RoundedCornerShape(topEnd = 21.dp)
    } else {
        RoundedCornerShape(bottomEnd = 21.dp)
    }
    val outlineColor = MaterialTheme.colorScheme.outline

    Surface(
        shape = barShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(barShape)
            .drawWithContent {
                drawContent()
                val strokePx = 1.dp.toPx()
                val half = strokePx / 2f
                val cornerRadius = (22.dp.toPx() - half).coerceAtLeast(0f)
                val borderPath = Path().apply {
                    if (position == MouseButtonsPosition.TOP) {
                        moveTo(half, size.height)
                        lineTo(half, half + cornerRadius)
                        arcTo(
                            rect = Rect(
                                left = half,
                                top = half,
                                right = half + 2f * cornerRadius,
                                bottom = half + 2f * cornerRadius
                            ),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false
                        )
                        lineTo(size.width - half - cornerRadius, half)
                        arcTo(
                            rect = Rect(
                                left = size.width - half - 2f * cornerRadius,
                                top = half,
                                right = size.width - half,
                                bottom = half + 2f * cornerRadius
                            ),
                            startAngleDegrees = 270f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false
                        )
                        lineTo(size.width - half, size.height)
                    } else {
                        moveTo(half, 0f)
                        lineTo(half, size.height - half - cornerRadius)
                        arcTo(
                            rect = Rect(
                                left = half,
                                top = size.height - half - 2f * cornerRadius,
                                right = half + 2f * cornerRadius,
                                bottom = size.height - half
                            ),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = -90f,
                            forceMoveTo = false
                        )
                        lineTo(size.width - half - cornerRadius, size.height - half)
                        arcTo(
                            rect = Rect(
                                left = size.width - half - 2f * cornerRadius,
                                top = size.height - half - 2f * cornerRadius,
                                right = size.width - half,
                                bottom = size.height - half
                            ),
                            startAngleDegrees = 90f,
                            sweepAngleDegrees = -90f,
                            forceMoveTo = false
                        )
                        lineTo(size.width - half, 0f)
                    }
                }
                drawPath(
                    path = borderPath,
                    color = outlineColor,
                    style = Stroke(width = strokePx)
                )
            }
            .testTag("mouse_silhouette_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(2.2f)
                    .fillMaxHeight()
            ) {
                MouseZoneButton(
                    drawableRes = R.drawable.ic_mouse_zone_left,
                    tooltipLabel = leftTooltip,
                    isActive = firstActive,
                    animationsEnabled = animationsEnabled,
                    iconWidth = 54.dp,
                    iconHeight = 34.dp,
                    zoneShape = leftZoneShape,
                    zoneTag = "mouse_left_button",
                    onPressChange = { pressed ->
                        onTouchGesture(
                            TouchGestureEvent.MouseButtonStateChanged(
                                HidConstants.MOUSE_LEFT,
                                pressed
                            )
                        )
                    }
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outline)
            )

            Box(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
            ) {
                MouseZoneButton(
                    drawableRes = R.drawable.ic_mouse_zone_middle,
                    tooltipLabel = appString(R.string.mouse_middle_tooltip),
                    isActive = isMiddlePressed,
                    animationsEnabled = animationsEnabled,
                    iconWidth = 26.dp,
                    iconHeight = 36.dp,
                    zoneShape = RoundedCornerShape(0.dp),
                    zoneTag = "mouse_middle_button",
                    onPressChange = { pressed ->
                        onTouchGesture(
                            TouchGestureEvent.MouseButtonStateChanged(
                                HidConstants.MOUSE_MIDDLE,
                                pressed
                            )
                        )
                    },
                    onTapFallback = { onTouchGesture(TouchGestureEvent.MiddleClick) }
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outline)
            )

            Box(
                modifier = Modifier
                    .weight(2.2f)
                    .fillMaxHeight()
            ) {
                MouseZoneButton(
                    drawableRes = R.drawable.ic_mouse_zone_right,
                    tooltipLabel = rightTooltip,
                    isActive = lastActive,
                    animationsEnabled = animationsEnabled,
                    iconWidth = 54.dp,
                    iconHeight = 34.dp,
                    zoneShape = rightZoneShape,
                    zoneTag = "mouse_right_button",
                    onPressChange = { pressed ->
                        onTouchGesture(
                            TouchGestureEvent.MouseButtonStateChanged(
                                HidConstants.MOUSE_RIGHT,
                                pressed
                            )
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MouseZoneButton(
    @DrawableRes drawableRes: Int,
    tooltipLabel: String,
    isActive: Boolean,
    animationsEnabled: Boolean,
    iconWidth: Dp,
    iconHeight: Dp,
    zoneShape: Shape,
    zoneTag: String,
    onPressChange: (Boolean) -> Unit,
    onTapFallback: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val tooltipState = rememberTooltipState()

    LaunchedEffect(isPressed) {
        onPressChange(isPressed)
    }

    val highlighted = isActive || isPressed
    val bgColor by animateColorAsState(
        targetValue = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            Color.Transparent
        },
        animationSpec = if (animationsEnabled) tween(140) else tween(0),
        label = "mouse_btn_bg"
    )

    val iconTint by animateColorAsState(
        targetValue = if (highlighted) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = if (animationsEnabled) tween(140) else tween(0),
        label = "mouse_btn_tint"
    )

    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Text(
                    text = tooltipLabel,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        },
        state = tooltipState,
        modifier = Modifier.fillMaxSize()
    ) {
        Surface(
            onClick = { onTapFallback?.invoke() },
            interactionSource = interactionSource,
            shape = zoneShape,
            color = bgColor,
            border = if (highlighted) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
            modifier = Modifier
                .fillMaxSize()
                .minimumInteractiveComponentSize()
                .testTag(zoneTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = drawableRes),
                    contentDescription = tooltipLabel,
                    tint = iconTint,
                    modifier = Modifier
                        .width(iconWidth)
                        .height(iconHeight)
                )
            }
        }
    }
}
