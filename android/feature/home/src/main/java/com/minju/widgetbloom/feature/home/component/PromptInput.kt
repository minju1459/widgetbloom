package com.minju.widgetbloom.feature.home.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.minju.widgetbloom.core.domain.usecase.GenerateImageUseCase
import com.minju.widgetbloom.feature.home.R
import com.minju.widgetbloom.feature.home.contract.HomeState
import com.minju.widgetbloom.feature.home.util.extension.toMessageRes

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
    if (error != null) ErrorText(stringResource(error.toMessageRes()))
    Button(
        onClick = onGenerateClick,
        enabled = state.canGenerate,
        modifier = Modifier.fillMaxWidth()
    ) {
        val label = if (state.isRetryable) R.string.home_ai_retry else R.string.home_ai_generate
        Text(stringResource(label))
    }
}
