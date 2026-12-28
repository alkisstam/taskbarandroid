package com.alkisstam.taskbar.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.alkisstam.taskbar.R

@Composable
fun languageOptions(): List<Pair<String, String>> =
    listOf(stringResource(R.string.settings_language_system_default) to "") + LANGUAGES

private val LANGUAGES = listOf(
    "العربية" to "ar",
    "Deutsch" to "de",
    "Español" to "es",
    "Español (Latinoamérica)" to "es-419",
    "Français" to "fr",
    "हिन्दी" to "hi",
    "Bahasa Indonesia" to "id",
    "Italiano" to "it",
    "עברית" to "he",
    "日本語" to "ja",
    "Nederlands" to "nl",
    "Português (Brasil)" to "pt-BR",
    "Русский" to "ru",
    "ไทย" to "th",
    "Türkçe" to "tr",
    "中文（简体）" to "zh-CN"
)
