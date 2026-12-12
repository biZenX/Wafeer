package com.wafeer.app.presentation.ui.theme

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.wafeer.app.domain.model.UserSettings
import com.wafeer.app.presentation.appColorScheme
import com.wafeer.app.presentation.appContrast
import com.wafeer.app.presentation.appTheme
import com.wafeer.app.presentation.appTypography
import com.wafeer.app.presentation.isRoundedFontEnabled
import com.wafeer.app.presentation.isAmoledEnabled
import com.wafeer.app.presentation.dynamicColorEnabled
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeManager @Inject constructor() {

    fun applyUserSettings(context: Context, settings: UserSettings) {
        context.appTheme = settings.themeMode
        context.appTypography = settings.typographyMode
        context.isRoundedFontEnabled = settings.isRoundedFontEnabled
        context.isAmoledEnabled = settings.isAmoledEnabled
        context.appColorScheme = settings.colorScheme
        context.appContrast = settings.contrastMode
        context.dynamicColorEnabled = settings.dynamicColorEnabled

        applyLocale(settings.language)
    }

    fun applyLocale(language: String) {
        val currentLocales = runCatching { AppCompatDelegate.getApplicationLocales() }.getOrNull()
        val isEmpty = currentLocales == null || currentLocales.isEmpty
        val currentTags = currentLocales?.toLanguageTags().orEmpty()

        val isSystem = language == "system" || language.isBlank()

        if (isSystem) {
            if (!isEmpty) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
            }
            return
        }

        val targetLocale = Locale.forLanguageTag(language)
        val targetTag = targetLocale.toLanguageTag()

        val alreadyMatches = if (isEmpty) {
            false
        } else {
            currentTags.equals(targetTag, ignoreCase = true) ||
                currentTags.equals(language, ignoreCase = true)
        }

        // Keep the JVM default in step with the app language on every apply, not only when the
        // app locale changes: NumberFormat and the typeface branch read it, so a launch that
        // skips this would render Arabic text with the device locale's Latin digits.
        if (Locale.getDefault().toLanguageTag() != targetTag) {
            runCatching {
                Locale.setDefault(targetLocale)
            }
        }

        if (!alreadyMatches) {
            val appLocale = LocaleListCompat.forLanguageTags(language)
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
    }
}
