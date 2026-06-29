package co.bleck.bionotes

import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import co.bleck.bionotes.core.locale.withSpanishLocale
import co.bleck.bionotes.core.ui.theme.BionotesTheme
import co.bleck.bionotes.navigation.BionotesNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withSpanishLocale())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BionotesTheme {
                BionotesNavHost()
            }
        }
    }
}
