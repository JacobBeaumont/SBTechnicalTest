package com.example.sbtechincaltest.photoScreen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// Custom Top App Bar for implementing: A search bar, Title, and Back Arrow
fun PhotoAppBar(
    title: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    uiState: PhotoViewModel.PhotoUIState
) {
    // Variable to track whether we show the search bar or title
    var isSearching by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            // If the user has opened the search action in the toolbar
            if (isSearching) {
                DebouncedSearchBar(
                    initialQuery = searchQuery,
                    onDebouncedQueryChange = onSearchQueryChange
                )
            } else {
                // Otherwise we show the title "Photos"
                Text(title)
            }
        },
        // Navigation Icon to allow the user to go back to the Login Screen
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        actions = {
            // Show the search icon option, but only if we actually have images to search
            if (uiState.images.isNotEmpty()) {
                IconButton(onClick = {
                    if (isSearching) {
                        // If we close the search, we reset the filtering and show the full list again without having to refresh or clear the search manually
                        onSearchQueryChange("")
                        isSearching = false
                    } else {
                        isSearching = true
                    }
                }) {
                    Icon(
                        // Switch the icon depending on whether the user has opened the search
                        imageVector = if (isSearching) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = if (isSearching) "Close Search" else "Open Search"
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@OptIn(FlowPreview::class)
@Composable
// Composable to implement Debounce to the search and delay the list filtering taking place
fun DebouncedSearchBar(
    initialQuery: String,
    onDebouncedQueryChange: (String) -> Unit
) {
    // The actual user input
    var query by remember { mutableStateOf(initialQuery) }

    // To request focus onto the searhc bar when it's shown, so the user can start typing without
    // having to select the search TextField
    val focusRequester = remember { FocusRequester() }

    // Add the debounce logic, timed to 500 milliseconds
    LaunchedEffect(query) {
        snapshotFlow { query }
            .debounce(500)
            .collect { debouncedQuery ->
                onDebouncedQueryChange(debouncedQuery)
            }
    }

    TextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Search...") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus() // Set to focus to the TextField
    }
}