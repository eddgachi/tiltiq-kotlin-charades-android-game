package com.example.tiltiq.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tiltiq.domain.model.ActiveMatch
import com.example.tiltiq.domain.model.Match
import com.example.tiltiq.ui.theme.PrimaryContainer
import com.example.tiltiq.ui.theme.StreakOrange
import com.example.tiltiq.ui.theme.WinGreen

@Composable
fun HomeScreen(
    onStartNewMatch: () -> Unit,
    onResumeMatch: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (uiState.activeMatch != null) {
            item { ActiveMatchCard(uiState.activeMatch!!, onClick = onResumeMatch) }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(listOf(PrimaryContainer, MaterialTheme.colorScheme.primary)))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.PlayCircle,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    "Ready to Tilt?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    "Gather your friends and start a high-energy word guessing game!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Button(
                    onClick = onStartNewMatch,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color.White,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Start New Match", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.size(8.dp))
                    Icon(Icons.Filled.RocketLaunch, contentDescription = null)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.EmojiEvents,
                    tint = MaterialTheme.colorScheme.secondary,
                    label = "MATCHES WON",
                    value = uiState.matchesWon.toString()
                )
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.LocalFireDepartment,
                    tint = WinGreen,
                    label = "STREAK",
                    value = if (uiState.streakDays == 1) "1 Day" else "${uiState.streakDays} Days"
                )
            }
        }

        if (uiState.recentMatch != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Match", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "View All",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            item { RecentMatchCard(uiState.recentMatch!!, onClick = onOpenHistory) }
        }

        item {
            QuickLinkRow(
                icon = Icons.Filled.History,
                title = "Match History",
                subtitle = "Analyze your past performance",
                onClick = onOpenHistory
            )
        }
        item {
            QuickLinkRow(
                icon = Icons.Filled.Settings,
                title = "Game Settings",
                subtitle = "Configure sensors and teams",
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun ActiveMatchCard(activeMatch: ActiveMatch, onClick: () -> Unit) {
    val leader = activeMatch.leader
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WinGreen.copy(alpha = 0.12f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(WinGreen)
                    )
                    Text(
                        " MATCH IN PROGRESS",
                        style = MaterialTheme.typography.labelLarge,
                        color = WinGreen,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = WinGreen)
            }
            Text(
                activeMatch.categories.firstOrNull() ?: "Mixed Match",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (leader != null) {
                Text(
                    "${leader.name} leads with ${leader.score} pts",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                activeMatch.teams.forEach { team ->
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(androidx.compose.ui.graphics.Color(team.colorArgb).copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${team.name} ${team.score}",
                            style = MaterialTheme.typography.labelLarge,
                            color = androidx.compose.ui.graphics.Color(team.colorArgb)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text(label, style = MaterialTheme.typography.labelLarge, color = tint)
            }
            Text(value, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun RecentMatchCard(match: Match, onClick: () -> Unit) {
    val won = match.winningTeamName == match.teamNames.firstOrNull()
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(match.categories.firstOrNull() ?: "Mixed Match", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (won) "Victory" else "Defeat",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (won) WinGreen else MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    if (won) "WON" else "LOST",
                    color = if (won) WinGreen else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.size(12.dp))
            ScoreBar(match)
        }
    }
}

@Composable
private fun ScoreBar(match: Match) {
    val a = match.teamScores.getOrElse(0) { 0 }
    val b = match.teamScores.getOrElse(1) { 0 }
    val total = (a + b).coerceAtLeast(1)
    Row(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier
                .weight((a.toFloat() / total).coerceAtLeast(0.02f))
                .fillMaxSize()
                .background(StreakOrange)
        )
        androidx.compose.foundation.layout.Box(
            Modifier
                .weight((b.toFloat() / total).coerceAtLeast(0.02f))
                .fillMaxSize()
                .background(PrimaryContainer)
        )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            "${match.teamNames.getOrElse(0) { "Team A" }} ($a)",
            style = MaterialTheme.typography.labelLarge
        )
        if (match.teamNames.size > 1) {
            Text(
                "${match.teamNames.getOrElse(1) { "Team B" }} ($b)",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun QuickLinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null)
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null)
        }
    }
}
