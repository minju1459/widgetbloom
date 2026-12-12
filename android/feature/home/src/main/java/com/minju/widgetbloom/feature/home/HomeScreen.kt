package com.minju.widgetbloom.feature.home

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.minju.widgetbloom.core.designsystem.Spacing
import com.minju.widgetbloom.core.designsystem.WidgetbloomTheme
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

/** [onApplied]: 배경화면 적용이 끝났을 때. app이 위젯 갱신을 연결한다. */
@Composable
fun HomeRoute(onApplied: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.collectAsState()
    val context = LocalContext.current
    val appliedMessage = stringResource(R.string.home_applied)
    val noPickerMessage = stringResource(R.string.home_error_no_picker)
    val photoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        viewModel.onPhotoPicked(uri?.toString())
    }
    // 시스템 사진 선택기가 없는 기기(일부 에뮬레이터 등)용. 이것도 저장소 권한이 필요 없다
    val contentPicker = rememberLauncherForActivityResult(GetContent()) { uri ->
        viewModel.onPhotoPicked(uri?.toString())
    }

    viewModel.collectSideEffect { effect ->
        when (effect) {
            HomeSideEffect.OpenPhotoPicker ->
                try {
                    photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                } catch (e: ActivityNotFoundException) {
                    // 파일 선택기도 없으면 크래시 대신 안내만 한다
                    try {
                        contentPicker.launch("image/*")
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, noPickerMessage, Toast.LENGTH_SHORT).show()
                    }
                }

            HomeSideEffect.Applied -> {
                Toast.makeText(context, appliedMessage, Toast.LENGTH_SHORT).show()
                onApplied()
            }
        }
    }

    HomeScreen(
        state = state,
        onPickPhotoClick = viewModel::onPickPhotoClick,
        onApplyClick = viewModel::onApplyClick
    )
}

@Composable
internal fun HomeScreen(state: HomeState, onPickPhotoClick: () -> Unit, onApplyClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (state.previewUri != null) {
                AsyncImage(
                    model = state.previewUri,
                    contentDescription = stringResource(R.string.home_preview_description),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = stringResource(R.string.home_preview_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(Spacing.medium)
                )
            }
            if (state.isApplying) CircularProgressIndicator()
        }

        if (state.error != null) {
            Text(
                text = stringResource(R.string.home_error_apply_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        OutlinedButton(
            onClick = onPickPhotoClick,
            enabled = !state.isApplying,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.home_pick_photo))
        }
        Button(
            onClick = onApplyClick,
            enabled = state.canApply,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.home_apply))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenEmptyPreview() {
    WidgetbloomTheme { HomeScreen(state = HomeState(), onPickPhotoClick = {}, onApplyClick = {}) }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenErrorPreview() {
    WidgetbloomTheme {
        HomeScreen(
            state = HomeState(previewUri = "content://preview", error = HomeError.ApplyFailed),
            onPickPhotoClick = {},
            onApplyClick = {}
        )
    }
}
