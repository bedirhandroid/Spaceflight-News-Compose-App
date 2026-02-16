package com.bedirhandroid.spaceflightcomposeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bedirhandroid.spaceflightcomposeapp.ui.SpaceNewsApp
import dagger.hilt.android.AndroidEntryPoint

/**
 * Ana Activity.
 * Single Activity pattern kullanilir.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpaceNewsApp()
        }
    }
}
