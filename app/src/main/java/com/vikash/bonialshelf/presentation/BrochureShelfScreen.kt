package com.vikash.bonialshelf.presentation

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vikash.bonialshelf.R
import com.vikash.bonialshelf.domain.Brochure
import com.vikash.bonialshelf.presentation.theme.BonialShelfTheme

private const val COLUMNS_PORTRAIT = 2
private const val COLUMNS_LANDSCAPE = 3
private val GRID_PADDING = 10.dp
private val GRID_SPACING = 10.dp

@Composable
fun BrochureShelfScreen(
    viewModel: BrochureShelfViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    BrochureShelfContent(uiState = uiState, onRetry = viewModel::retry)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrochureShelfContent(
    uiState: ShelfUiState,
    onRetry: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.screen_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { it::class },
            label = "shelf_state",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { state ->
            when (state) {
                is ShelfUiState.Loading -> LoadingContent()
                is ShelfUiState.Empty -> EmptyContent()
                is ShelfUiState.Error -> ErrorContent(state.message, onRetry)
                is ShelfUiState.Success -> SuccessContent(state.brochures)
            }
        }
    }
}

@Composable
private fun SuccessContent(brochures: List<Brochure>) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val columns = if (isLandscape) COLUMNS_LANDSCAPE else COLUMNS_PORTRAIT

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(GRID_PADDING),
        horizontalArrangement = Arrangement.spacedBy(GRID_SPACING),
        verticalArrangement = Arrangement.spacedBy(GRID_SPACING),
        modifier = Modifier.fillMaxSize()
    ) {
        items(
            items = brochures,
            key = { it.id },
            span = { if (it.isPremium) GridItemSpan(maxLineSpan) else GridItemSpan(1) }
        ) { brochure ->
            BrochureCard(brochure = brochure)
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
private fun EmptyContent() {
    CenteredMessage(
        title = stringResource(R.string.empty_title),
        body = stringResource(R.string.empty_body)
    )
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = stringResource(R.string.error_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRetry) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@Composable
private fun CenteredMessage(title: String, body: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun PreviewLoading() {
    BonialShelfTheme { BrochureShelfContent(ShelfUiState.Loading, {}) }
}

@Preview(name = "Empty", showBackground = true)
@Composable
private fun PreviewEmpty() {
    BonialShelfTheme { BrochureShelfContent(ShelfUiState.Empty, {}) }
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun PreviewError() {
    BonialShelfTheme { BrochureShelfContent(ShelfUiState.Error("Unable to reach server"), {}) }
}

@Preview(name = "Success", showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun PreviewSuccess() {
    val items = listOf(
        Brochure(1, null, "Lidl", 0.93, false),
        Brochure(2, null, "REWE", 0.64, false),
        Brochure(3, null, "MediaMarkt", 1.87, true),
        Brochure(4, null, "EDEKA", 0.22, false),
        Brochure(5, null, "BAUHAUS", 3.95, false),
        Brochure(6, null, "IKEA", 4.50, true),
        Brochure(7, null, "budni", 1.66, false),
        Brochure(8, null, "Möbel Kraft", 1.77, false),
    )
    BonialShelfTheme { BrochureShelfContent(ShelfUiState.Success(items), {}) }
}
