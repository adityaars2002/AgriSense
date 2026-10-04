package com.example.presentation.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.presentation.components.AppTopAppBar
import com.example.presentation.components.EmptyStateView
import com.example.presentation.components.ErrorCard
import com.example.presentation.components.LoadingView
import com.example.presentation.components.PrimaryButton
import com.example.presentation.components.RecommendationHistoryCard

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onNavigateToRecommend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            AppTopAppBar(
                title = "Recommendation History",
                actions = {
                    IconButton(
                        onClick = { viewModel.loadHistory(forceRefresh = true) },
                        modifier = Modifier.testTag("btn_refresh_history")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh history"
                        )
                    }
                }
            )
        },
        modifier = modifier.testTag("history_screen")
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                uiState.isLoading && uiState.items.isEmpty() -> {
                    LoadingView(message = "Loading historical recommendation records...")
                }
                uiState.errorMessage != null && uiState.items.isEmpty() -> {
                    ErrorCard(
                        message = uiState.errorMessage!!,
                        onRetry = { viewModel.loadHistory(forceRefresh = true) }
                    )
                }
                uiState.items.isEmpty() -> {
                    EmptyStateView(
                        title = "No History Records",
                        description = "You haven't requested any soil-based crop recommendations yet. Submit your soil NPK test values to see records here.",
                        icon = Icons.Default.History,
                        actionButton = {
                            PrimaryButton(
                                text = "Start First Recommendation",
                                onClick = onNavigateToRecommend,
                                leadingIcon = Icons.Default.Science,
                                testTag = "btn_start_first_recommendation"
                            )
                        }
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.items,
                            key = { it.id }
                        ) { item ->
                            RecommendationHistoryCard(
                                item = item,
                                onClick = {}
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}
