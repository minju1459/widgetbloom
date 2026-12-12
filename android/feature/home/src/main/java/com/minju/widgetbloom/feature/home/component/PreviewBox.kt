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
internal fun PreviewBox(state: HomeState, modifier: Modifier = Modifier) {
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
