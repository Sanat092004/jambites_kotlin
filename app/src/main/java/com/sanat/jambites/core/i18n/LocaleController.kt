package com.sanat.jambites.core.i18n

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.LocaleList
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.sanat.jambites.data.preferences.UserPreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Reactive locale controller backed by DataStore.
 * Applies EN / HI via CompositionLocalProvider without calling Activity.recreate().
 */
interface LocaleController {
    val currentLanguage: StateFlow<AppLanguage>

    fun setLanguage(language: AppLanguage)

    fun toggleLanguage() = setLanguage(currentLanguage.value.next())

    fun syncFromSystem(): AppLanguage
}

class DataStoreLocaleController(
    private val preferencesStore: UserPreferencesStore,
    private val appScope: CoroutineScope,
) : LocaleController {

    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    override val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    init {
        appScope.launch {
            preferencesStore.preferencesFlow.collect { prefs ->
                _currentLanguage.value = prefs.language
            }
        }
    }

    override fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        appScope.launch {
            preferencesStore.setLanguage(language)
        }
    }

    override fun syncFromSystem(): AppLanguage = _currentLanguage.value
}

/**
 * Exposes the underlying Activity host Context so native view wrappers (like MapLibreMap)
 * stay bound to a stable Context across EN <-> HI toggles without recreating GL surfaces.
 */
val LocalHostContext = staticCompositionLocalOf<Context> {
    error("LocalHostContext not provided")
}

/**
 * Provides a Configuration-localized Context + Resources so stringResource(...) and
 * Material 3 dialogs / bottom sheets switch smoothly between English and Hindi
 * without Activity.recreate(), black flash, or scroll-position reset.
 */
@Composable
fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current

    val localizedConfiguration = remember(baseConfiguration, language) {
        Configuration(baseConfiguration).apply {
            val locale = Locale.forLanguageTag(language.bcp47Tag)
            setLocale(locale)
            setLocales(LocaleList(locale))
            setLayoutDirection(locale)
        }
    }

    val localizedContext: Context = remember(baseContext, localizedConfiguration) {
        baseContext.createConfigurationContext(localizedConfiguration)
    }

    // Preserve ActivityResultRegistryOwner & OnBackPressedDispatcherOwner across the
    // localized createConfigurationContext override so rememberLauncherForActivityResult
    // (Cart POST_NOTIFICATIONS, Rx OpenDocument) and predictive back always find the Activity.
    val registryOwner = LocalActivityResultRegistryOwner.current
        ?: baseContext.findOwner<ActivityResultRegistryOwner>()
    val backDispatcherOwner = LocalOnBackPressedDispatcherOwner.current
        ?: baseContext.findOwner<OnBackPressedDispatcherOwner>()

    val providedValues = remember(
        baseContext,
        localizedContext,
        localizedConfiguration,
        registryOwner,
        backDispatcherOwner,
    ) {
        buildList<ProvidedValue<*>> {
            add(LocalHostContext provides baseContext)
            add(LocalContext provides localizedContext)
            add(LocalConfiguration provides localizedConfiguration)
            add(LocalResources provides localizedContext.resources)
            registryOwner?.let { add(LocalActivityResultRegistryOwner provides it) }
            backDispatcherOwner?.let { add(LocalOnBackPressedDispatcherOwner provides it) }
        }.toTypedArray()
    }

    CompositionLocalProvider(
        values = providedValues,
        content = content,
    )
}

private inline fun <reified T> Context.findOwner(): T? {
    var current: Context? = this
    while (current != null) {
        if (current is T) return current
        current = (current as? ContextWrapper)?.baseContext
    }
    return null
}
