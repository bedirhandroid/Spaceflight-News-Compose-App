package com.bedirhandroid.core.common

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * UI'da gosterilecek metinleri temsil eden sealed class.
 * ViewModel'den UI'a string gondermenin best practice yolu.
 */
sealed class UiText {
    /**
     * Dinamik string (API'den gelen hata mesajlari gibi).
     */
    data class DynamicString(val value: String) : UiText()

    /**
     * String resource ID ile tanimlanan string.
     */
    class StringResource(
        @StringRes val resId: Int,
        vararg val args: Any
    ) : UiText()

    /**
     * Composable icinde string'e donustur.
     */
    @Composable
    fun asString(): String {
        return when (this) {
            is DynamicString -> value
            is StringResource -> stringResource(resId, *args)
        }
    }

    /**
     * Context ile string'e donustur (non-Composable).
     */
    fun asString(context: Context): String {
        return when (this) {
            is DynamicString -> value
            is StringResource -> context.getString(resId, *args)
        }
    }
}
