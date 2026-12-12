package com.minju.widgetbloom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import com.minju.widgetbloom.core.ui.theme.WidgetbloomTheme
import com.minju.widgetbloom.feature.home.screen.HomeRoute
import com.minju.widgetbloom.feature.widget.BloomWidget
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WidgetbloomTheme {
                // feature끼리 참조하지 않도록 위젯 갱신은 app에서 연결한다
                // 화면을 나가도 갱신이 취소되지 않게 NonCancellable로 감싼다
                HomeRoute(onApplied = {
                    lifecycleScope.launch {
                        withContext(NonCancellable) { BloomWidget().updateAll(applicationContext) }
                    }
                })
            }
        }
    }
}
