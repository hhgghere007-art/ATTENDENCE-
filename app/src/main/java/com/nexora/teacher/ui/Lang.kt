package com.nexora.teacher.ui

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** UI language state; English text lives in res/values and Bengali in res/values-bn. */
object Lang {
    var bengali by mutableStateOf(false)

    fun locale(): Locale = if (bengali) Locale("bn", "BD") else Locale.ENGLISH
}

const val PREFS_UI = "ui"
const val KEY_BENGALI = "bengali"
const val KEY_THEME = "theme"

/** Wraps the activity context so string resources and locale formatting follow the in-app language. */
fun Context.withAppLocale(bengali: Boolean): Context {
    val locale = if (bengali) Locale("bn", "BD") else Locale.ENGLISH
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    return createConfigurationContext(config)
}
