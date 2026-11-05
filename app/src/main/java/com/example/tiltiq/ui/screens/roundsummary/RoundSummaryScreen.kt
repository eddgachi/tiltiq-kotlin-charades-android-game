package com.example.tiltiq.ui.screens.roundsummary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tiltiq.domain.model.RoundSummary
import com.example.tiltiq.domain.model.enums.WordOutcome
import com.example.tiltiq.ui.theme.Primary
import com.example.tiltiq.ui.theme.PrimaryContainer
import com.example.tiltiq.ui.theme.WinGreen

@Composable
fun RoundSummaryScreen(
    summary: RoundSummary,
    onNextTeam: () -> Unit
) {
    var showDetails by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(listOf(PrimaryContainer, Primary)))
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Amazing Work!", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Black)
                Text(summary.teamName, style = MaterialTheme.typography.titleLarge, color = Color.White.copy(alpha = 0.85f))
                if (summary.longestStreak >= 2) {
                    Row(modifier = Modifier.padding(top = 8.dp)) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color.White)
                        Text(" Best streak: ${summary.longestStreak}", color = Color.White)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryStat(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.CheckCircle,
                    tint = WinGreen,
                    label = "CORRECT",
                    value = summary.correct.toString()
                )
                SummaryStat(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Cancel,
                    tint = MaterialTheme.colorScheme.error,
                    label = "WRONG",
                    value = summary.wrong.toString()
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryStat(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.FastForward,
                    tint = MaterialTheme.colorScheme.secondary,
                    label = "SKIPS",
                    value = summary.skipped.toString()
                )
                SummaryStat(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.LocalFireDepartment,
                    tint = MaterialTheme.colorScheme.tertiary,
                    label = "NEAR HITS",
                    value = summary.nearHits.toString()
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("TOTAL POINTS EARNED", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "+${summary.pointsEarned}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "Running total: ${summary.runningTotal}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Button(
                onClick = onNextTeam,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50)
            ) {
                Text("Next Team", fontWeight = FontWeight.Bold)
                Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = 8.dp))
            }
        }

        item {
            OutlinedButton(
                onClick = { showDetails = !showDetails },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Filled.BarChart, contentDescription = null)
                Text(if (showDetails) " Hide Details" else " View Details", modifier = Modifier.padding(start = 8.dp))
            }
        }

        if (showDetails) {
            items(summary.wordsAttempted) { (word, outcome) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(word, style = MaterialTheme.typography.bodyLarge)
                    val (symbol, color) = when (outcome) {
                        WordOutcome.CORRECT -> "✓" to WinGreen
                        WordOutcome.WRONG -> "✗" to MaterialTheme.colorScheme.error
                        WordOutcome.SKIPPED -> "⏭" to MaterialTheme.colorScheme.secondary
                        WordOutcome.NEAR_HIT -> "〜" to MaterialTheme.colorScheme.tertiary
                    }
                    Text(symbol, color = color)
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(end = 4.dp))
                Text(label, style = MaterialTheme.typography.labelLarge, color = tint)
            }
            Text(value, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
