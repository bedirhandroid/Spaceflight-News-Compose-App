package com.bedirhandroid.core.domain.usecase.base

import com.bedirhandroid.core.common.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Suspend UseCase base class.
 * Tek seferlik islemler icin kullanilir (API call, DB write).
 */
abstract class UseCase<in P, R>(
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(params: P): Result<R> {
        return withContext(dispatcher) {
            try {
                Result.Success(execute(params))
            } catch (e: Exception) {
                Result.Error(e, e.message)
            }
        }
    }

    protected abstract suspend fun execute(params: P): R
}

/**
 * Parametresiz suspend UseCase.
 */
abstract class NoParamUseCase<R>(
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(): Result<R> {
        return withContext(dispatcher) {
            try {
                Result.Success(execute())
            } catch (e: Exception) {
                Result.Error(e, e.message)
            }
        }
    }

    protected abstract suspend fun execute(): R
}

/**
 * Flow UseCase base class.
 * Surekli veri akisi icin kullanilir (DB observe, real-time updates).
 */
abstract class FlowUseCase<in P, R>(
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    operator fun invoke(params: P): Flow<R> {
        return execute(params)
            .catch { e -> throw e }
            .flowOn(dispatcher)
    }

    protected abstract fun execute(params: P): Flow<R>
}

/**
 * Parametresiz Flow UseCase.
 */
abstract class NoParamFlowUseCase<R>(
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    operator fun invoke(): Flow<R> {
        return execute()
            .catch { e -> throw e }
            .flowOn(dispatcher)
    }

    protected abstract fun execute(): Flow<R>
}
