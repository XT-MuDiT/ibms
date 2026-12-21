package com.example.ui.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.model.AppLanguage

/**
 * The language the user picked, as snapshot state: any screen that calls [tx] while drawing
 * redraws itself when the language changes. Set once at the top of the app.
 */
object AppLang {
    var current by mutableStateOf(AppLanguage.HINGLISH)
}

/** Picks the text for the current language. Hindi falls back to Hinglish when no Hindi text is given. */
fun tx(hinglish: String, english: String, hindi: String? = null): String = when (AppLang.current) {
    AppLanguage.EN -> english
    AppLanguage.HI -> hindi ?: hinglish
    AppLanguage.HINGLISH -> hinglish
}

fun txFor(language: AppLanguage, hinglish: String, english: String, hindi: String? = null): String = when (language) {
    AppLanguage.EN -> english
    AppLanguage.HI -> hindi ?: hinglish
    AppLanguage.HINGLISH -> hinglish
}
