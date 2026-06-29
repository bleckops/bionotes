package co.bleck.bionotes.core.locale

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

private val SPANISH_LOCALE: Locale = Locale.forLanguageTag("es")

fun Context.withSpanishLocale(): Context {
    Locale.setDefault(SPANISH_LOCALE)
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(SPANISH_LOCALE)
    configuration.setLayoutDirection(SPANISH_LOCALE)
    return createConfigurationContext(configuration)
}
