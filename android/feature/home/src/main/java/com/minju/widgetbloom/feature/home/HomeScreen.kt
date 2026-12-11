package com.minju.widgetbloom.feature.generate

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun GenerateRoute(viewModel: GenerateViewModel = hiltViewModel()) {
    val state by viewModel.collectAsState()
    GenerateScreen(state = state)
}

@Composable
internal fun GenerateScreen(state: GenerateState) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = if (state.isLoading) "..." else "widgetbloom")
    }
}

@Preview
@Composable
private fun GenerateScreenPreview() {
    GenerateScreen(state = GenerateState())
}
