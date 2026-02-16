package com.bedirhandroid.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SpaceBlue80,
    onPrimary = SpaceBlue20,
    primaryContainer = SpaceBlue30,
    onPrimaryContainer = SpaceBlue90,

    secondary = CosmicPurple80,
    onSecondary = CosmicPurple20,
    secondaryContainer = CosmicPurple30,
    onSecondaryContainer = CosmicPurple90,

    tertiary = NebulaGreen80,
    onTertiary = NebulaGreen20,
    tertiaryContainer = NebulaGreen30,
    onTertiaryContainer = NebulaGreen90,

    error = Error80,
    onError = Error20,
    errorContainer = Error30,
    onErrorContainer = Error90,

    background = SurfaceDark,
    onBackground = Neutral90,
    surface = SurfaceDark,
    onSurface = Neutral90,
    surfaceVariant = Neutral30,
    onSurfaceVariant = Neutral80,

    outline = Neutral60
)

private val LightColorScheme = lightColorScheme(
    primary = SpaceBlue40,
    onPrimary = Neutral99,
    primaryContainer = SpaceBlue90,
    onPrimaryContainer = SpaceBlue10,

    secondary = CosmicPurple40,
    onSecondary = Neutral99,
    secondaryContainer = CosmicPurple90,
    onSecondaryContainer = CosmicPurple10,

    tertiary = NebulaGreen40,
    onTertiary = Neutral99,
    tertiaryContainer = NebulaGreen90,
    onTertiaryContainer = NebulaGreen10,

    error = Error40,
    onError = Neutral99,
    errorContainer = Error90,
    onErrorContainer = Error10,

    background = SurfaceLight,
    onBackground = Neutral10,
    surface = SurfaceLight,
    onSurface = Neutral10,
    surfaceVariant = Neutral90,
    onSurfaceVariant = Neutral30,

    outline = Neutral50
)

/**
 * SpaceNews uygulamasi icin tema.
 * Dynamic color Android 12+ destekli.
 */
@Composable
fun SpaceNewsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SpaceNewsTypography,
        shapes = SpaceNewsShapes,
        content = content
    )
}
