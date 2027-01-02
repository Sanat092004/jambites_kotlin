package com.sanat.jambites

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.i18n.LocaleController
import com.sanat.jambites.core.i18n.ProvideAppLocale
import com.sanat.jambites.core.notifications.NotificationHelper
import com.sanat.jambites.domain.model.UserPreferences
import com.sanat.jambites.domain.repository.PreferencesRepository
import com.sanat.jambites.navigation.AppShellViewModel
import com.sanat.jambites.navigation.JambitesAppShell
import com.sanat.jambites.navigation.JambitesRoute
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AppCompatActivity() {

    private val localeController: LocaleController by inject()
    private val preferencesRepository: PreferencesRepository by inject()
    private val appShellViewModel: AppShellViewModel by viewModel()
    private val pendingDeepLinkOrderId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingDeepLinkOrderId.value = intent?.getStringExtra(NotificationHelper.EXTRA_ORDER_ID)

        setContent {
            val prefsOrNull by preferencesRepository.preferences.collectAsState(initial = null)
            val language by localeController.currentLanguage.collectAsState()
            val cachedVendors by appShellViewModel.cachedVendors.collectAsState()
            val cachedProducts by appShellViewModel.cachedProducts.collectAsState()
            val activeCorridorId by appShellViewModel.activeCorridorId.collectAsState()
            val deepLinkOrderId by pendingDeepLinkOrderId
            val prefs = prefsOrNull ?: UserPreferences()

            // Lock the initial route after DataStore emits once so SafetyGate never flashes
            // on repeat launches and never resets when preferences change later.
            val startDestinationState = remember { mutableStateOf<JambitesRoute?>(null) }
            if (startDestinationState.value == null && prefsOrNull != null) {
                startDestinationState.value = if (prefs.safetyAcknowledged) {
                    JambitesRoute.CorridorHome
                } else {
                    JambitesRoute.SafetyGate
                }
            }

            JambitesTheme(themeMode = prefs.themeMode) {
                ProvideAppLocale(language = language) {
                    startDestinationState.value?.let { startRoute ->
                        JambitesAppShell(
                            startDestination = startRoute,
                            cartCountFlow = appShellViewModel.totalCartCount,
                            activeCorridorId = activeCorridorId,
                            cachedVendors = cachedVendors,
                            cachedProducts = cachedProducts,
                            language = language,
                            themeMode = prefs.themeMode,
                            deepLinkOrderId = deepLinkOrderId,
                            onDeepLinkConsumed = { pendingDeepLinkOrderId.value = null },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val orderId = intent.getStringExtra(NotificationHelper.EXTRA_ORDER_ID)
        if (!orderId.isNullOrBlank()) {
            pendingDeepLinkOrderId.value = orderId
        }
    }
}
