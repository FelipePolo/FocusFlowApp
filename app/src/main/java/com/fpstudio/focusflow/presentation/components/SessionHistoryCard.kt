package com.fpstudio.focusflow.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fpstudio.focusflow.domain.model.SessionSummary
import com.fpstudio.focusflow.presentation.theme.AlertRed
import com.fpstudio.focusflow.presentation.theme.FocusFlowTheme
import com.fpstudio.focusflow.presentation.theme.SoftGreen
import com.fpstudio.focusflow.presentation.theme.SuccessGreen
import com.fpstudio.focusflow.presentation.theme.TextMediumEmphasis

@Composable
fun SessionHistoryCard(
    session: SessionSummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                val perfectStreakText = if (session.totalDistractions == 0) "Perfect streak achieved." else ""
                contentDescription = "Session: ${session.title}, on ${session.dateLabel}. Duration: ${session.durationLabel}. ${session.totalDistractions} total distractions. $perfectStreakText ${session.noiseDistractions} noise and ${session.movementDistractions} movement distractions."
            },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = session.dateLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMediumEmphasis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "• ${session.durationLabel}", 
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMediumEmphasis,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.width(16.dp))

                if (session.totalDistractions > 0) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Distractions",
                        tint = AlertRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${session.totalDistractions} Distractions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AlertRed,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Perfect",
                        tint = SuccessGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "0 Distractions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (session.totalDistractions == 0) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftGreen)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "PERFECT STREAK",
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF0F0F0))
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔊 ${session.noiseDistractions} Noise",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMediumEmphasis
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "👋 ${session.movementDistractions} Movement",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMediumEmphasis
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SessionHistoryCardPreview() {
    FocusFlowTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            val mockSession = SessionSummary(
                id = "mock-1",
                title = "Deep Work Session",
                dateLabel = "Nov 02, 10:00 AM",
                isoDate = "2026-11-02T10:00:00Z",
                durationLabel = "45m",
                durationSeconds = 2700,
                totalDistractions = 2,
                noiseDistractions = 1,
                movementDistractions = 1
            )
            SessionHistoryCard(session = mockSession)
        }
    }
}
