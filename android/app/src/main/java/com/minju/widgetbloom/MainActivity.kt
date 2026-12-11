package com.minju.widgetbloom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.minju.widgetbloom.core.designsystem.WidgetbloomTheme
import com.minju.widgetbloom.feature.generate.GenerateRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WidgetbloomTheme {
                GenerateRoute()
            }
        }
    }
}
