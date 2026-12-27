package com.sanat.jambites

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.sanat.jambites.core.designsystem.preview.DesignSystemShowcase
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.LocaleController
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {

    private val localeController: LocaleController by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        localeController.syncFromSystem()

        setContent {
            var themeMode by rememberSaveable { mutableStateOf(ThemeMode.DAYLIGHT_HIGH_GLARE) }
            val language by localeController.currentLanguage.collectAsState()

            JambitesTheme(themeMode = themeMode) {
                DesignSystemShowcase(
                    versionName = BuildConfig.VERSION_NAME,
                    language = language,
                    themeMode = themeMode,
                    onToggleLanguage = { localeController.toggleLanguage() },
                    onCycleTheme = { themeMode = themeMode.next() },
                )
            }
        }
    }
}
