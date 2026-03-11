package com.fpstudio.focusflow.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.fpstudio.focusflow.domain.model.SessionSummary
import com.fpstudio.focusflow.presentation.Screen
import com.fpstudio.focusflow.presentation.components.PrimaryButton
import com.fpstudio.focusflow.presentation.components.SensitivityCard
import com.fpstudio.focusflow.presentation.components.SummaryCard
import com.fpstudio.focusflow.presentation.theme.AlertRed
import com.fpstudio.focusflow.presentation.theme.FocusFlowTheme
import com.fpstudio.focusflow.presentation.theme.PrimaryOrange
import com.fpstudio.focusflow.presentation.theme.SoftGreen
import com.fpstudio.focusflow.presentation.theme.SoftOrange
import com.fpstudio.focusflow.presentation.theme.SuccessGreen
import com.fpstudio.focusflow.presentation.theme.TextHighEmphasis
import com.fpstudio.focusflow.presentation.theme.TextMediumEmphasis

@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadLastSession() // Refresh in case we come back
    }

    DashboardContent(
        state = state,
        onNavigate = { route -> navController.navigate(route) },
        onSensitivitySelected = viewModel::setSensitivity
    )
}

@Composable
fun DashboardContent(
    state: com.fpstudio.focusflow.presentation.dashboard.DashboardUiState,
    onNavigate: (String) -> Unit,
    onSensitivitySelected: (com.fpstudio.focusflow.domain.model.DistractionSensitivity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ── App Bar ──────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PrimaryOrange),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "FocusFlow",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextHighEmphasis
            )
        }

        // ── Header ───────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Ready to focus?",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = TextHighEmphasis
            )
            Text(
                text = "Your next deep work block is waiting.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMediumEmphasis,
                modifier = Modifier.padding(top = 6.dp, bottom = 40.dp)
            )

            // ── Big Play Button ───────────────────────────────────
            PrimaryButton(
                onClick = {
                    onNavigate("${Screen.ActiveSession.route}/${state.selectedSensitivity.name}")
                }
            )

            Spacer(modifier = Modifier.height(48.dp))
        }

        // ── Sensitivity Card ──────────────────────────────────────
        SensitivityCard(
            currentSensitivity = state.selectedSensitivity,
            onSensitivitySelected = onSensitivitySelected,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        // ── Last Session Summary ──────────────────────────────────
        val session = state.lastSession
        if (session != null) {
            Text(
                text = "Last Session Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextHighEmphasis,
                modifier = Modifier.padding(start = 24.dp, top = 28.dp, bottom = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryCard(
                    title = "DURATION",
                    value = session.durationLabel,
                    icon = Icons.Default.AccessTime,
                    iconBgColor = SoftOrange,
                    iconColor = PrimaryOrange,
                    modifier = Modifier.weight(1f)
                )

                val icon = if (session.totalDistractions > 0) Icons.Default.Warning else Icons.Outlined.CheckCircle
                val bg = if (session.totalDistractions > 0) Color(0xFFFFEBEE) else SoftGreen
                val tint = if (session.totalDistractions > 0) AlertRed else SuccessGreen
                SummaryCard(
                    title = "DISTRACTIONS",
                    value = session.totalDistractions.toString(),
                    icon = icon,
                    iconBgColor = bg,
                    iconColor = tint,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    FocusFlowTheme {
        DashboardContent(
            state = DashboardUiState(
                lastSession = SessionSummary(
                    id = "preview",
                    title = "Deep Work Session",
                    dateLabel = "Nov 14",
                    isoDate = "",
                    durationLabel = "1h 15m",
                    durationSeconds = 4500,
                    totalDistractions = 0,
                    noiseDistractions = 0,
                    movementDistractions = 0
                )
            ),
            onNavigate = {},
            onSensitivitySelected = {}
        )
    }
}
