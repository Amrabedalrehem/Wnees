package com.reading.wnees

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.reading.wnees.feature.tasbih.presentation.TasbihRoute
import com.reading.wnees.ui.theme.WneesTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WneesTheme {
                TasbihRoute()
            }
        }
    }
}
