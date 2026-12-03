package br.com.smarttarget.android.airdeck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.ui.appString
import kotlinx.coroutines.delay

@Composable
fun AirDeckSplashScreen(
    animationsEnabled: Boolean = true,
    durationMs: Long = 1400L,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visibleStarted by remember { mutableStateOf(!animationsEnabled) }

    LaunchedEffect(durationMs) {
        visibleStarted = true
        delay(durationMs)
        onFinished()
    }

    val logoAlpha by animateFloatAsState(
        targetValue = if (visibleStarted) 1f else 0f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 420 else 0),
        label = "splash_alpha"
    )
    val logoScale by animateFloatAsState(
        targetValue = if (visibleStarted) 1f else 0.9f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 460 else 0),
        label = "splash_scale"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        color = Color(0xFFF8FAFC),
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onFinished
            )
            .testTag("splash_screen")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFF8FAFC),
                            Color(0xFFEAF0F6)
                        )
                    )
                )
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val compactLandscape = maxWidth > maxHeight && maxHeight < 480.dp
            val targetSize = if (compactLandscape) 124.dp else 176.dp
            val titleWidth = if (compactLandscape) 196.dp else 248.dp
            val titleHeight = if (compactLandscape) 92.dp else 116.dp

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .alpha(logoAlpha)
                    .scale(logoScale)
            ) {
                BrandSvgImage(
                    modelUrl = BrandAssets.ASSET_TARGET_SVG,
                    contentDescription = appString(R.string.cd_brand_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(targetSize)
                        .testTag("splash_target_logo")
                )

                Spacer(modifier = Modifier.height(if (compactLandscape) 12.dp else 20.dp))

                BrandSvgImage(
                    modelUrl = BrandAssets.ASSET_TITLE2_SVG,
                    contentDescription = appString(R.string.about_wordmark_portrait_cd),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .width(titleWidth)
                        .height(titleHeight)
                        .testTag("splash_title_image")
                )

                Spacer(modifier = Modifier.height(if (compactLandscape) 10.dp else 18.dp))

                Text(
                    text = "${appString(R.string.app_name)} • ${appString(R.string.splash_tagline)}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color(0xFF475569)
                )
            }
        }
    }
}
