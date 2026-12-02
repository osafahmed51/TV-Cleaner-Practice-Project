package com.mi.tvcleaner.global

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import com.mi.tvcleaner.global.presentation.navigation.TvAppRoot
import com.mi.tvcleaner.global.presentation.theme.NavyBackground
import com.mi.tvcleaner.global.presentation.theme.TVCleanerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TVCleanerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape,
                    colors = androidx.tv.material3.SurfaceDefaults.colors(
                        containerColor = NavyBackground,
                    ),
                ) {
                    TvAppRoot(onExitApp = { finish() })
                }
            }
        }
    }
}
