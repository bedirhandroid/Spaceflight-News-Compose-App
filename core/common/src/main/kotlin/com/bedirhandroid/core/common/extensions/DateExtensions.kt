package com.bedirhandroid.core.common.extensions

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * ISO 8601 tarih formatini okunabilir formata donusturur.
 */
fun String.toFormattedDate(): String {
    return try {
        val instant = Instant.parse(this)
        val localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
        val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale("tr", "TR"))
        localDateTime.format(formatter)
    } catch (e: Exception) {
        this
    }
}

/**
 * ISO 8601 tarihini goreli zaman formatina donusturur.
 * Ornek: "2 saat once", "Dun", "3 gun once"
 */
fun String.toRelativeTime(): String {
    return try {
        val instant = Instant.parse(this)
        val now = Instant.now()
        val diffInSeconds = now.epochSecond - instant.epochSecond

        when {
            diffInSeconds < 60 -> "Az once"
            diffInSeconds < 3600 -> "${diffInSeconds / 60} dakika once"
            diffInSeconds < 86400 -> "${diffInSeconds / 3600} saat once"
            diffInSeconds < 172800 -> "Dun"
            diffInSeconds < 604800 -> "${diffInSeconds / 86400} gun once"
            diffInSeconds < 2592000 -> "${diffInSeconds / 604800} hafta once"
            else -> toFormattedDate()
        }
    } catch (e: Exception) {
        this
    }
}
