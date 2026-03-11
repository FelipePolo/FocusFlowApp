package com.fpstudio.focusflow.presentation.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.fpstudio.focusflow.domain.model.SessionSummary
import com.fpstudio.focusflow.presentation.components.SessionHistoryCard
import com.fpstudio.focusflow.presentation.theme.BackgroundLight
import com.fpstudio.focusflow.presentation.theme.FocusFlowTheme
import com.fpstudio.focusflow.presentation.theme.PrimaryOrange
import com.fpstudio.focusflow.presentation.theme.TextHighEmphasis

@Composable
fun SessionHistoryScreen(
    navController: NavController,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHistory() // Refresh fresh data on enter
    }

    SessionHistoryContent(
        state = state,
        onBackClicked = { navController.popBackStack() }
    )
}

@Composable
fun SessionHistoryContent(
    state: HistoryUiState,
    onBackClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        // App Bar Mock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 8.dp, end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClicked) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextHighEmphasis)
            }
            Text(
                text = "Session History",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextHighEmphasis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).padding(end = 48.dp) // Offset back button width for true center
            )
        }

        if (state.isLoading && state.history.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryOrange)
            }
        } else if (state.error != null && state.history.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = state.error, color = MaterialTheme.colorScheme.error)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(state.history, key = { it.id }) { session ->
                    SessionHistoryCard(session = session)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SessionHistoryPreview() {
    FocusFlowTheme {
        SessionHistoryContent(
            state = HistoryUiState(
                isLoading = false,
                error = null,
                history = listOf(
                    SessionSummary(
                        id = "a",
                        title = "Morning Deep Work",
                        dateLabel = "Nov 02, 09:30 AM",
                        isoDate = "",
                        durationLabel = "45m",
                        durationSeconds = 2700,
                        totalDistractions = 0,
                        noiseDistractions = 0,
                        movementDistractions = 0
                    ),
                    SessionSummary(
                        id = "b",
                        title = "Afternoon Grind",
                        dateLabel = "Nov 01, 02:15 PM",
                        isoDate = "",
                        durationLabel = "1h 30m",
                        durationSeconds = 5400,
                        totalDistractions = 4,
                        noiseDistractions = 3,
                        movementDistractions = 1
                    ),
                )
            ),
            onBackClicked = {}
        )
    }
}
