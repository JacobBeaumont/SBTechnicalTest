package com.example.sbtechincaltest.photoScreen

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoScreen(viewModel: PhotoViewModel) {
    val uiState by viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }
    val swipeRefreshState = rememberPullToRefreshState()
    val context = LocalContext.current
    val activity = context as? Activity

    // Filters the image list based on user input, and empty input would return everything
    val filteredImages = remember(uiState.images, uiState.searchQuery) {
        uiState.images.filter {
            it.title.contains(uiState.searchQuery, ignoreCase = true)
        }
    }

    // Initial call to fetch the data from the API, only if we haven't already
    // A better state representative could be used?
    LaunchedEffect(Unit) {
        if (uiState.images.isEmpty()) {
            viewModel.fetchImages()
        }
    }

    // Updates if the error message from the Model changes,
    // displays permanent snackbar to allow the user to retry the API request
    // potential issue if the user swipes to dismiss the snackbar - implementation of swipe to refresh on empty list?
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Indefinite)
        }
    }

    Scaffold(topBar = {
        // Custom app bar to present Search, Title and Navigation Arrow
        PhotoAppBar(
            title = "Photos",
            searchQuery = uiState.searchQuery,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onBackClick = { activity?.finish() },
            uiState = uiState
        )
    }, snackbarHost = {
        SnackbarHost(snackbarHostState) { data ->
            Snackbar(
                action = {
                    TextButton(onClick = { viewModel.fetchImages() }) {
                        Text("Retry")
                    }
                }) {
                Text(data.visuals.message)
            }
        }
    }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding), contentAlignment = Alignment.Center
        ) {
            when {
                // API request is in flight, show loading indicator
                uiState.loading -> {
                    CircularProgressIndicator()
                }

                // Error message from the Model state is present, display error
                uiState.errorMessage != null -> {
                    // Could implement Swipe to refresh here?
                    Text(
                        "Unable to retrieve products.\nPlease check your connection and try again.",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // User input into search has resulted in nothing being shown
                // Present "error" message
                filteredImages.isEmpty() -> {
                    Text(
                        "No products found.\nTry a different search.",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                else -> {
                    // "Swipe" to refresh implementation, defaults to standard Loading Indicator
                    PullToRefreshBox(
                        modifier = Modifier.fillMaxSize(),
                        onRefresh = { viewModel.fetchImages() },
                        isRefreshing = uiState.isRefreshing,
                        state = swipeRefreshState
                    ) {
                        // Could implement a responsive layout, lazy grid if device is wider, etc.
                        LazyColumn(contentPadding = PaddingValues(16.dp)) {
                            items(filteredImages) { item ->
                                PhotoItem(item)
                            }
                        }
                    }
                }
            }
        }
    }
}