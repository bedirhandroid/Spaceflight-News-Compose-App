package com.bedirhandroid.spaceflightcomposeapp.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.bedirhandroid.core.designsystem.theme.SpaceNewsTheme
import com.bedirhandroid.spaceflightcomposeapp.navigation.SpaceNewsNavHost

/**
 * Ana uygulama composable.
 * Theme ve navigation yapisini icerir.
 */
@Composable
fun SpaceNewsApp(
    modifier: Modifier = Modifier
) {
    SpaceNewsTheme {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()

            SpaceNewsNavHost(
                navController = navController,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
