package co.bleck.bionotes

import android.app.Application
import android.content.Context
import co.bleck.bionotes.core.locale.withSpanishLocale
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BionotesApplication : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base.withSpanishLocale())
    }
}
