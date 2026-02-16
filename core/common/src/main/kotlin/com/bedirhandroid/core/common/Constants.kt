package com.bedirhandroid.core.common

/**
 * Uygulama genelinde kullanilan sabitler.
 */
object Constants {
    // API
    const val BASE_URL = "https://api.spaceflightnewsapi.net/v4/"
    const val DEFAULT_PAGE_SIZE = 20
    const val NETWORK_TIMEOUT = 30L // saniye

    // Database
    const val DATABASE_NAME = "spacenews_database"
    const val DATABASE_VERSION = 1

    // Paging
    const val INITIAL_LOAD_SIZE = 40
    const val PREFETCH_DISTANCE = 5
}
