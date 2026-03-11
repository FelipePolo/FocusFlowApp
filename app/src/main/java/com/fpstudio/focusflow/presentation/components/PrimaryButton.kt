package com.fpstudio.focusflow.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fpstudio.focusflow.presentation.theme.FocusFlowTheme
import com.fpstudio.focusflow.presentation.theme.PrimaryOrange

@Composable
fun PrimaryButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    // Outer glow ring
    Box(
        modifier = modifier
            .size(160.dp)
            .shadow(
                elevation = 24.dp,
                shape = CircleShape,
                ambientColor = PrimaryOrange.copy(alpha = 0.6f),
                spotColor = PrimaryOrange.copy(alpha = 0.5f)
            )
            .clip(CircleShape)
            .background(PrimaryOrange.copy(alpha = 0.15f))
            .semantics {
                role = Role.Button
                contentDescription = "Start Focus Session Button"
            }
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White)
            ),
        contentAlignment = Alignment.Center
    ) {
        // Inner solid orange circle
        Box(
            modifier = Modifier
                .size(130.dp)
                .clip(CircleShape)
                .background(PrimaryOrange),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null, // Handled by parent semantics
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Start Session",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PrimaryButtonPreview() {
    FocusFlowTheme {
        Box(modifier = Modifier.padding(32.dp)) {
            PrimaryButton(onClick = {})
        }
    }
}
