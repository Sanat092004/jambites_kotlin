package com.sanat.jambites.core.i18n

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
 * Provides a Configuration-localized Context so stringResource(...) switches smoothly
 * between English and Hindi without black flash or scroll-position reset.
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

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfiguration,
        content = content,
    )
}
