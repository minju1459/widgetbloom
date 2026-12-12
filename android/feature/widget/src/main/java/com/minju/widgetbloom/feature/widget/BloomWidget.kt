package com.minju.widgetbloom.feature.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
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
import com.minju.widgetbloom.core.domain.repository.WallpaperRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class BloomWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(SMALL, WIDE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = EntryPointAccessors.fromApplication(
            context,
            BloomWidgetEntryPoint::class.java
        )
            .wallpaperRepository()
        // provideGlance는 세션마다 한 번만 돈다. 세션이 살아 있는 동안 updateAll은 다시 그리기만 하므로
        // 데이터는 provideContent 안에서 Flow로 읽어야 바뀐 값이 보인다.
        // 읽기·디코딩이 실패해도 로딩 상태에 멈추지 않게 빈 화면으로 보여준다
        val content = repository.latest()
            .map { wallpaper ->
                WidgetData(
                    bitmap = wallpaper?.let {
                        decodeScaled(File(it.filePath))
                    },
                    prompt = wallpaper?.prompt
                )
            }
            .catch { emit(WidgetData(bitmap = null, prompt = null)) }
            .flowOn(Dispatchers.IO)
        // 위젯을 누르면 메인 화면을 연다. feature는 app을 모르므로 런처 Intent를 쓴다
        val openApp = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent(Intent.ACTION_MAIN).setPackage(context.packageName)

        provideContent {
            val data by content.collectAsState(initial = null)
            GlanceTheme {
                BloomWidgetContent(
                    bitmap = data?.bitmap,
                    prompt = data?.prompt,
                    isLoading = data == null,
                    emptyText = context.getString(R.string.bloom_widget_empty),
                    imageDescription = context.getString(R.string.bloom_widget_image_description),
                    modifier = GlanceModifier.clickable(actionStartActivity(openApp))
                )
            }
        }
    }

    companion object {
        private val SMALL = DpSize(110.dp, 110.dp)
        private val WIDE = DpSize(250.dp, 110.dp)

        /** RemoteViews 비트맵 크기 제한 때문에 긴 변을 이 값 이하로 줄여서 넘긴다. */
        internal const val MAX_BITMAP_SIDE = 720
    }
}

private class WidgetData(val bitmap: Bitmap?, val prompt: String?)

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface BloomWidgetEntryPoint {
    fun wallpaperRepository(): WallpaperRepository
}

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

private fun decodeScaled(file: File): Bitmap? {
    if (!file.exists()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    val longSide = maxOf(bounds.outWidth, bounds.outHeight)
    // 2의 거듭제곱으로 MAX 이상까지만 줄여 읽고, 나머지는 정확히 MAX에 맞춘다
    var sample = 1
    while (longSide / (sample * 2) >= BloomWidget.MAX_BITMAP_SIDE) sample *= 2
    return try {
        val decoded =
            BitmapFactory.decodeFile(
                file.path,
                BitmapFactory.Options().apply {
                    inSampleSize =
                        sample
                }
            )
                ?: return null
        val scale = BloomWidget.MAX_BITMAP_SIDE.toFloat() / maxOf(decoded.width, decoded.height)
        if (scale >= 1f) return decoded
        Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * scale).toInt(),
            (decoded.height * scale).toInt(),
            true
        )
            .also { if (it !== decoded) decoded.recycle() }
    } catch (e: OutOfMemoryError) {
        null
    }
}
