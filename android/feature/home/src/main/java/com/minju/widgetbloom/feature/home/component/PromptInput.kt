package com.minju.widgetbloom.feature.home.component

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
import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.usecase.GenerateImageUseCase
import com.minju.widgetbloom.core.ui.theme.Spacing
import com.minju.widgetbloom.core.ui.theme.WidgetbloomTheme
import com.minju.widgetbloom.feature.home.R
import com.minju.widgetbloom.feature.home.contract.HomeSideEffect
import com.minju.widgetbloom.feature.home.contract.HomeState
import com.minju.widgetbloom.feature.home.model.HomeError
import com.minju.widgetbloom.feature.home.model.PreviewImage
import com.minju.widgetbloom.feature.home.util.extension.messageRes
import com.minju.widgetbloom.feature.home.viewmodel.HomeViewModel
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

@Composable
internal fun PromptInput(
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
        val label = if (state.isRetryable) R.string.home_ai_retry else R.string.home_ai_generate
        Text(stringResource(label))
    }
}
