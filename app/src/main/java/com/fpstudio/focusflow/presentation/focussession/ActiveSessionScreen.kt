package com.fpstudio.focusflow.presentation.focussession

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.fpstudio.focusflow.presentation.components.ActiveTrackerCard
import com.fpstudio.focusflow.presentation.theme.FocusFlowTheme
import com.fpstudio.focusflow.presentation.theme.PrimaryOrange
import com.fpstudio.focusflow.presentation.theme.TextHighEmphasis
import com.fpstudio.focusflow.presentation.theme.TextMediumEmphasis

@Composable
fun ActiveSessionScreen(
    navController: NavController,
    viewModel: FocusSessionViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    ActiveSessionContent(
        state = state,
        onStopClicked = {
            viewModel.stopSession { navController.popBackStack() }
        }
    )
}

@Composable
fun ActiveSessionContent(
    state: ActiveSessionState,
    onStopClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryOrange),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FilterCenterFocus,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "FOCUSFLOW",
                fontWeight = FontWeight.Black,
                color = TextHighEmphasis,
                letterSpacing = 1.sp
            )
        }

        // Faint horizontal divider line under top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.LightGray.copy(alpha = 0.3f))
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Timer Section
        Text(
            text = "ELAPSED TIME",
            style = MaterialTheme.typography.labelLarge,
            color = TextMediumEmphasis,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Medium
        )

        val m = (state.elapsedSeconds / 60).toString().padStart(2, '0')
        val s = (state.elapsedSeconds % 60).toString().padStart(2, '0')

        Text(
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(color = Color(0xFF161F2E))) { // Very dark navy
                    append("$m:")
                }
                withStyle(style = SpanStyle(color = PrimaryOrange)) {
                    append(s)
                }
            },
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 90.sp,
                letterSpacing = (-2).sp
            ),
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Sensors Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DynamicFeed,
                contentDescription = null,
                tint = TextMediumEmphasis,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Sensors monitoring environment",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMediumEmphasis
            )
        }

        // Trackers
        ActiveTrackerCard(
            title = "Noise",
            description = "Decibel threshold exceeded",
            valueCount = state.noiseCount,
            currentLevel = state.latestNoiseLevel,
            icon = Icons.Default.VolumeUp
        )

        Spacer(modifier = Modifier.height(16.dp))

        ActiveTrackerCard(
            title = "Movement",
            description = "Unnecessary shifts detected",
            valueCount = state.movementCount,
            currentLevel = state.latestMovementLevel,
            icon = Icons.Default.PanTool
        )

        Spacer(modifier = Modifier.weight(1f))

        // Stop Button
        if (state.isSaving) {
            CircularProgressIndicator(color = PrimaryOrange)
        } else {
            Button(
                onClick = onStopClicked,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(56.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color.White)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Stop Session",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // Footer Text
        Text(
            text = "“Focus is a muscle. The more you work it, the stronger it gets.”",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMediumEmphasis,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.padding(top = 32.dp, bottom = 16.dp)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ActiveSessionPreview() {
    FocusFlowTheme {
        ActiveSessionContent(
            state = ActiveSessionState(
                isSessionActive = true,
                isSaving = false,
                elapsedSeconds = 1458,
                noiseCount = 3,
                movementCount = 0,
                latestNoiseLevel = 0.4f,
                latestMovementLevel = 0.0f
            ),
            onStopClicked = {}
        )
    }
}
