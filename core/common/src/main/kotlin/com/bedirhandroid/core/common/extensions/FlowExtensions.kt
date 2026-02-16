package com.bedirhandroid.core.common.extensions

import com.bedirhandroid.core.common.result.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/**
 * Flow'u Result flow'a donusturur.
 * Hata durumlarini yakalar ve Result.Error olarak emit eder.
 */
fun <T> Flow<T>.asResult(): Flow<Result<T>> {
    return this
        .map<T, Result<T>> { Result.Success(it) }
        .onStart { emit(Result.Loading) }
        .catch { emit(Result.Error(it, it.message)) }
}

/**
 * Suspend fonksiyonu guvenli sekilde calistirir.
 * API cagrilari icin kullanilir.
 */
suspend fun <T> safeApiCall(
    apiCall: suspend () -> T
): Result<T> {
    return try {
        Result.Success(apiCall())
    } catch (e: Exception) {
        Result.Error(e, e.message ?: "Bilinmeyen bir hata olustu")
    }
}

/**
 * Suspend fonksiyonu guvenli sekilde calistirir.
 * Database islemleri icin kullanilir.
 */
suspend fun <T> safeDbCall(
    dbCall: suspend () -> T
): Result<T> {
    return try {
        Result.Success(dbCall())
    } catch (e: Exception) {
        Result.Error(e, e.message ?: "Veritabani hatasi olustu")
    }
}
