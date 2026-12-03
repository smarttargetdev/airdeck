package br.com.smarttarget.android.airdeck.ui

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import br.com.smarttarget.android.airdeck.domain.AppLanguage
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PT_BR }
val LocalAppResources = staticCompositionLocalOf<Resources?> { null }

object LocaleHelper {
    fun toLocale(language: AppLanguage): Locale = when (language) {
        AppLanguage.PT_BR -> Locale("pt", "BR")
        AppLanguage.EN_US -> Locale("en", "US")
    }

    fun localizedResources(context: Context, language: AppLanguage): Resources {
        val locale = toLocale(language)
        val config = Configuration(context.resources.configuration)
        config.setLocales(LocaleList(locale))
        return context.createConfigurationContext(config).resources
    }
}

@Composable
@ReadOnlyComposable
fun appString(@StringRes id: Int): String {
    val resources = LocalAppResources.current ?: LocalContext.current.resources
    return resources.getString(id)
}

@Composable
@ReadOnlyComposable
fun appString(@StringRes id: Int, vararg formatArgs: Any): String {
    val resources = LocalAppResources.current ?: LocalContext.current.resources
    return resources.getString(id, *formatArgs)
}
