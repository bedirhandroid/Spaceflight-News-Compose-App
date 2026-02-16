package com.bedirhandroid.feature.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * Widget guncellemesi icin background worker.
 * Periyodik olarak widget'i gunceller.
 */
@HiltWorker
class FavoritesWidgetWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Widget'i guncelle
            FavoritesWidget().updateAll(context)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "favorites_widget_update"

        /**
         * Periyodik widget guncelleme isini planlar.
         */
        fun enqueue(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<FavoritesWidgetWorker>(
                15, TimeUnit.MINUTES
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }

        /**
         * Anlik widget guncellemesi yapar.
         */
        suspend fun updateNow(context: Context) {
            FavoritesWidget().updateAll(context)
        }
    }
}
