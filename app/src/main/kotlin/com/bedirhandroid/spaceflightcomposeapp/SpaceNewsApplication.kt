package com.bedirhandroid.spaceflightcomposeapp

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.bedirhandroid.feature.widget.FavoritesWidgetWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Ana Application sinifi.
 * Hilt, WorkManager ve Coil yapilandirmasi.
 */
@HiltAndroidApp
class SpaceNewsApplication : Application(), Configuration.Provider, ImageLoaderFactory {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var imageLoader: ImageLoader

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun newImageLoader(): ImageLoader = imageLoader

    override fun onCreate() {
        super.onCreate()

        // Widget guncelleme worker'ini planla
        FavoritesWidgetWorker.enqueue(this)
    }
}
