package br.com.smarttarget.android.airdeck.ui.components

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import br.com.smarttarget.android.airdeck.R
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest

object BrandAssets {
    const val ASSET_TARGET_SVG = "file:///android_asset/brand/target.svg"
    const val ASSET_TITLE1_SVG = "file:///android_asset/brand/title1.svg"
    const val ASSET_TITLE2_SVG = "file:///android_asset/brand/title2.svg"
    const val ASSET_AIRDECK_SVG = "file:///android_asset/brand/airdeck.svg"
    const val ASSET_FLAG_BR_SVG = "file:///android_asset/flags/BR.svg"
    const val ASSET_FLAG_US_SVG = "file:///android_asset/flags/US.svg"

    const val REMOTE_TARGET_URL = "https://assets.smarttarget.com.br/brand/target.svg"
    const val REMOTE_TITLE1_URL = "https://assets.smarttarget.com.br/brand/title1.svg"
    const val REMOTE_TITLE2_URL = "https://assets.smarttarget.com.br/brand/title2.svg"
    const val REMOTE_AIRDECK_URL = "https://assets.smarttarget.com.br/brand/airdeck.svg"
    const val REMOTE_FLAG_BR_URL = "https://assets.smarttarget.com.br/flags/BR.svg"
    const val REMOTE_FLAG_US_URL = "https://assets.smarttarget.com.br/flags/US.svg"

    fun resolveSvgModel(urlOrPath: String): String {
        val normalized = urlOrPath.trim().lowercase()
        return when {
            normalized.endsWith("/brand/target.svg") || normalized == ASSET_TARGET_SVG.lowercase() -> ASSET_TARGET_SVG
            normalized.endsWith("/brand/title1.svg") || normalized == ASSET_TITLE1_SVG.lowercase() -> ASSET_TITLE1_SVG
            normalized.endsWith("/brand/title2.svg") || normalized == ASSET_TITLE2_SVG.lowercase() -> ASSET_TITLE2_SVG
            normalized.endsWith("/brand/airdeck.svg") || normalized == ASSET_AIRDECK_SVG.lowercase() -> ASSET_AIRDECK_SVG
            normalized.endsWith("/flags/br.svg") || normalized == ASSET_FLAG_BR_SVG.lowercase() -> ASSET_FLAG_BR_SVG
            normalized.endsWith("/flags/us.svg") || normalized == ASSET_FLAG_US_SVG.lowercase() -> ASSET_FLAG_US_SVG
            else -> urlOrPath
        }
    }

    fun isTargetLogoModel(urlOrPath: String): Boolean {
        val normalized = urlOrPath.trim().lowercase()
        return normalized.endsWith("/brand/target.svg") || normalized == ASSET_TARGET_SVG.lowercase()
    }
}

@Composable
fun rememberSvgImageLoader(): ImageLoader {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        buildSvgImageLoader(context)
    }
}

private fun buildSvgImageLoader(context: Context): ImageLoader =
    ImageLoader.Builder(context)
        .components {
            add(SvgDecoder.Factory())
        }
        .crossfade(false)
        .build()

@Composable
fun BrandSvgImage(
    modelUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val imageLoader = rememberSvgImageLoader()
    val resolvedModel = remember(modelUrl) { BrandAssets.resolveSvgModel(modelUrl) }
    val targetFallbackPainter = if (BrandAssets.isTargetLogoModel(resolvedModel)) {
        painterResource(id = R.drawable.ic_brand_target)
    } else {
        null
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(resolvedModel)
                .build(),
            imageLoader = imageLoader,
            contentDescription = contentDescription,
            placeholder = targetFallbackPainter,
            error = targetFallbackPainter,
            fallback = targetFallbackPainter,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize()
        )
    }
}
