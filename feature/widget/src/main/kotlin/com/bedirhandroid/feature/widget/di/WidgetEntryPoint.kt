package com.bedirhandroid.feature.widget.di

import com.bedirhandroid.core.database.SpaceNewsDatabase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Widget'in Hilt dependency'lere erismesi icin EntryPoint.
 * GlanceAppWidget Hilt tarafindan yonetilmedigi icin EntryPoint kullaniyoruz.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun spaceNewsDatabase(): SpaceNewsDatabase
}
