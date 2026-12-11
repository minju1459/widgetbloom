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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.minju.widgetbloom.core.designsystem.Spacing
import com.minju.widgetbloom.core.designsystem.WidgetbloomTheme
import com.minju.widgetbloom.core.domain.GenerateImageUseCase
import com.minju.widgetbloom.core.domain.ImageGenerationError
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
        onAiClick = viewModel::onAiClick,
        onPromptChange = viewModel::onPromptChange,
        onGenerateClick = viewModel::onGenerateClick,
        onApplyClick = viewModel::onApplyClick
    )
}

@Composable
internal fun HomeScreen(
    state: HomeState,
    onPickPhotoClick: () -> Unit,
    onAiClick: () -> Unit,
    onPromptChange: (String) -> Unit,
    onGenerateClick: () -> Unit,
    onApplyClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PreviewBox(state = state, modifier = Modifier.weight(1f))

        if (state.error != null) ErrorText(stringResource(R.string.home_error_apply_failed))

        if (state.isPromptOpen) {
            PromptInput(
                state = state,
                onPromptChange = onPromptChange,
                onGenerateClick = onGenerateClick
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onPickPhotoClick,
                enabled = !state.isBusy,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.home_pick_photo))
            }
            OutlinedButton(
                onClick = onAiClick,
                enabled = !state.isBusy && !state.isPromptOpen,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.home_ai_open))
            }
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

@Composable
private fun PreviewBox(state: HomeState, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val model: Any? = when (val preview = state.preview) {
            is PreviewImage.Photo -> preview.uri
            is PreviewImage.Generated -> preview.bytes
            null -> null
        }
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = stringResource(R.string.home_preview_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (!state.isGenerating) {
            Text(
                text = stringResource(R.string.home_preview_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(Spacing.medium)
            )
        }
        if (state.isBusy) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                if (state.isGenerating) {
                    Text(
                        text = stringResource(R.string.home_generating),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = Spacing.small)
                    )
                }
            }
        }
    }
}

@Composable
private fun PromptInput(
    state: HomeState,
    onPromptChange: (String) -> Unit,
    onGenerateClick: () -> Unit
) {
    OutlinedTextField(
        value = state.prompt,
        onValueChange = onPromptChange,
        enabled = !state.isGenerating,
        singleLine = true,
        isError = state.isPromptTooLong,
        placeholder = { Text(stringResource(R.string.home_prompt_placeholder)) },
        supportingText = {
            Text(
                stringResource(
                    R.string.home_prompt_counter,
                    state.prompt.trim().length,
                    GenerateImageUseCase.MAX_PROMPT_LENGTH
                )
            )
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (state.canGenerate) onGenerateClick() }),
        modifier = Modifier.fillMaxWidth()
    )
    val error = state.generateError
    if (error != null) ErrorText(stringResource(error.messageRes()))
    Button(
        onClick = onGenerateClick,
        enabled = state.canGenerate,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            stringResource(
                if (error !=
                    null
                ) {
                    R.string.home_ai_retry
                } else {
                    R.string.home_ai_generate
                }
            )
        )
    }
}

@Composable
private fun ErrorText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error
    )
}

private fun ImageGenerationError.messageRes(): Int = when (this) {
    ImageGenerationError.InvalidPrompt -> R.string.home_error_invalid_prompt
    ImageGenerationError.DailyLimit -> R.string.home_error_daily_limit
    ImageGenerationError.Timeout -> R.string.home_error_timeout
    ImageGenerationError.Server -> R.string.home_error_server
    ImageGenerationError.Network -> R.string.home_error_network
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenEmptyPreview() {
    WidgetbloomTheme {
        HomeScreen(HomeState(), onPickPhotoClick = {
        }, onAiClick = {}, onPromptChange = {}, onGenerateClick = {}, onApplyClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenErrorPreview() {
    WidgetbloomTheme {
        HomeScreen(
            state = HomeState(
                preview = PreviewImage.Photo("content://preview"),
                error = HomeError.ApplyFailed
            ),
            onPickPhotoClick = {},
            onAiClick = {},
            onPromptChange = {},
            onGenerateClick = {},
            onApplyClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenGenerateErrorPreview() {
    WidgetbloomTheme {
        HomeScreen(
            state = HomeState(
                isPromptOpen = true,
                prompt = "비 오는 밤 네온 골목, 고양이 한 마리",
                generateError = ImageGenerationError.DailyLimit
            ),
            onPickPhotoClick = {},
            onAiClick = {},
            onPromptChange = {},
            onGenerateClick = {},
            onApplyClick = {}
        )
    }
}
