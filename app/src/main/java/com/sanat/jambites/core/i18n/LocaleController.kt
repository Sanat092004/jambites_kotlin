package com.sanat.jambites.core.i18n

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Abstraction over per-app locale switching so Phase 2 can back language persistence
 * with DataStore without coupling UI composables to Android locale APIs.
 */
interface LocaleController {
    val currentLanguage: StateFlow<AppLanguage>

    fun setLanguage(language: AppLanguage)

    fun toggleLanguage() = setLanguage(currentLanguage.value.next())

    fun syncFromSystem(): AppLanguage
}

class AndroidLocaleController(
    private val context: Context,
) : LocaleController {

    private val _currentLanguage = MutableStateFlow(readCurrentLanguage())
    override val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    override fun setLanguage(language: AppLanguage) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            localeManager?.applicationLocales = LocaleList.forLanguageTags(language.bcp47Tag)
        } else {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(language.bcp47Tag),
            )
        }
        _currentLanguage.value = language
    }

    override fun syncFromSystem(): AppLanguage {
        val resolved = readCurrentLanguage()
        _currentLanguage.value = resolved
        return resolved
    }

    private fun readCurrentLanguage(): AppLanguage {
        val activeTag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            val appLocales = localeManager?.applicationLocales
            if (appLocales != null && !appLocales.isEmpty) {
                appLocales.get(0)?.toLanguageTag()
            } else {
                context.resources.configuration.locales.get(0)?.toLanguageTag()
            }
        } else {
            val appLocales = AppCompatDelegate.getApplicationLocales()
            if (!appLocales.isEmpty) {
                appLocales.get(0)?.toLanguageTag()
            } else {
                context.resources.configuration.locales.get(0)?.toLanguageTag()
            }
        }
        return AppLanguage.fromTag(activeTag)
    }
}
