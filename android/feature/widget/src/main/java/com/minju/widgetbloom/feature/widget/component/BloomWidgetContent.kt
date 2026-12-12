package com.minju.widgetbloom.feature.widget.component

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

@Composable
internal fun BloomWidgetContent(
    bitmap: Bitmap?,
    prompt: String?,
    emptyText: String,
    imageDescription: String,
    isLoading: Boolean = false,
    modifier: GlanceModifier = GlanceModifier
) {
    Box(
        modifier = modifier.fillMaxSize().cornerRadius(
            16.dp
        ).background(GlanceTheme.colors.surfaceVariant),
        contentAlignment = Alignment.BottomStart
    ) {
        if (bitmap != null) {
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = prompt ?: imageDescription,
                contentScale = ContentScale.Crop,
                modifier = GlanceModifier.fillMaxSize()
            )
            if (prompt != null) {
                Text(
                    text = prompt,
                    maxLines = 2,
                    style = TextStyle(
                        color = ColorProvider(Color.White)
                    ),
                    // 밝은 사진에서도 글자가 보이게 반투명 배경을 깐다
                    modifier = GlanceModifier.fillMaxWidth().background(
                        Color(0x66000000)
                    ).padding(8.dp)
                )
            }
        } else if (!isLoading) {
            Box(
                modifier = GlanceModifier.fillMaxSize().padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyText,
                    style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant)
                )
            }
        }
    }
}
