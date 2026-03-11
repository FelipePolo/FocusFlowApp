package com.fpstudio.focusflow.presentation.components

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fpstudio.focusflow.presentation.theme.FocusFlowTheme
import com.fpstudio.focusflow.presentation.theme.PrimaryOrange
import com.fpstudio.focusflow.presentation.theme.SoftOrange
import com.fpstudio.focusflow.presentation.theme.TextMediumEmphasis

@Composable
fun ActiveTrackerCard(
    title: String,
    description: String,
    valueCount: Int,
    currentLevel: Float, // 0.0 to 1.0 (percentage towards the threshold)
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(targetValue = currentLevel.coerceIn(0f, 1f))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Tracker for $title. $description. $valueCount instances detected. Sensitivity level at ${(currentLevel * 100).toInt()}%."
            },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Icon with soft background
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftOrange),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Middle: Title, Subtitle, and Progress Bar
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMediumEmphasis,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                // Custom Linear Progress Bar (shorter, left aligned)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f) // Don't let it touch the right edge number
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(SoftOrange)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(PrimaryOrange)
                    )
                }
            }

            // Right: Big Number Count
            Text(
                text = valueCount.toString().padStart(2, '0'),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
                fontWeight = FontWeight.ExtraBold,
                color = if (valueCount > 0) MaterialTheme.colorScheme.onSurface else TextMediumEmphasis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ActiveTrackerCardPreview() {
    FocusFlowTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ActiveTrackerCard(
                title = "Noise",
                description = "Decibel threshold exceeded",
                valueCount = 3,
                currentLevel = 0.6f,
                icon = Icons.Default.Warning
            )
        }
    }
}
