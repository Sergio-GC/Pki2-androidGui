package ch.zemog.ki2

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale
import androidx.core.content.edit

object LocaleHelper {

    fun setLocale(context: Context, languageCode: String){
        // Save the language preference
        saveLanguagePreference(context, languageCode)

        // Apply the locale using AppCompatDelegate
        val localeList = LocaleListCompat.forLanguageTags(languageCode)
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    fun getCurrentLocale(context: Context): String {
        return getLanguagePreference(context) ?: Locale.getDefault().language
    }

    private fun saveLanguagePreference(context: Context, languageCode: String) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs.edit { putString("language", languageCode) }
    }

    private fun getLanguagePreference(context: Context): String? {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getString("language", null)
    }
}