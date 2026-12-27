package com.sanat.jambites

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.sanat.jambites.core.designsystem.preview.DesignSystemShowcase
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.i18n.LocaleController
import com.sanat.jambites.core.i18n.ProvideAppLocale
import com.sanat.jambites.domain.model.UserPreferences
import com.sanat.jambites.domain.repository.PreferencesRepository
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {

    private val localeController: LocaleController by inject()
    private val preferencesRepository: PreferencesRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefs by preferencesRepository.preferences.collectAsState(initial = UserPreferences())
            val language by localeController.currentLanguage.collectAsState()
            val scope = rememberCoroutineScope()

            JambitesTheme(themeMode = prefs.themeMode) {
                ProvideAppLocale(language = language) {
                    DesignSystemShowcase(
                        versionName = BuildConfig.VERSION_NAME,
                        language = language,
                        themeMode = prefs.themeMode,
                        onToggleLanguage = { localeController.toggleLanguage() },
                        onCycleTheme = {
                            val nextTheme = prefs.themeMode.next()
                            scope.launch {
                                preferencesRepository.setThemeMode(nextTheme)
                            }
                        },
                    )
                }
            }
        }
    }
}
