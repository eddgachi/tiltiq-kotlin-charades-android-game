package com.example.tiltiq.ui.screens.matchwinner

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tiltiq.domain.model.Team
import com.example.tiltiq.ui.theme.SecondaryContainer
import com.example.tiltiq.ui.theme.WinGreen
import kotlin.random.Random

@Composable
fun MatchWinnerScreen(
    teams: List<Team>,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
    viewModel: MatchWinnerViewModel = hiltViewModel()
) {
    val ranked = remember(teams) { teams.sortedByDescending { it.score } }
    val winner = ranked.firstOrNull()

    Box(Modifier.fillMaxSize()) {
        ConfettiBurst()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = SecondaryContainer,
                        modifier = Modifier.size(96.dp)
                    )
                    Text("CONGRATULATIONS", style = MaterialTheme.typography.labelLarge, color = SecondaryContainer)
                    Text(
                        winner?.name?.uppercase() ?: "",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            item {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Final Scores", style = MaterialTheme.typography.titleMedium)
                        ranked.forEachIndexed { index, team ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(if (index == 0) SecondaryContainer else MaterialTheme.colorScheme.outlineVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text((index + 1).toString(), color = Color.White, style = MaterialTheme.typography.labelLarge)
                                    }
                                    Text(team.name, modifier = Modifier.padding(start = 12.dp))
                                }
                                Text(
                                    team.score.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (index == 0) SecondaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(50)) {
                    Icon(Icons.Filled.Replay, contentDescription = null)
                    Text(" PLAY AGAIN", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                }
            }
            item {
                OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(50)) {
                    Icon(Icons.Filled.Home, contentDescription = null)
                    Text(" HOME", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

private data class ConfettiPiece(val xFraction: Float, val delayMs: Int, val color: Color, val sizeDp: Float)

@Composable
private fun ConfettiBurst() {
    val colors = listOf(WinGreen, SecondaryContainer, MaterialTheme.colorScheme.primary, Color.White)
    val pieces = remember {
        List(40) {
            ConfettiPiece(
                xFraction = Random.nextFloat(),
                delayMs = Random.nextInt(0, 600),
                color = colors[it % colors.size],
                sizeDp = Random.nextInt(4, 9).toFloat()
            )
        }
    }
    val animatedProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 2200, easing = LinearEasing),
        label = "confetti"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        pieces.forEach { piece ->
            val localProgress = ((animatedProgress * 2200 - piece.delayMs) / 1800f).coerceIn(0f, 1f)
            if (localProgress <= 0f) return@forEach
            val y = size.height * localProgress
            val x = size.width * piece.xFraction
            drawCircle(color = piece.color.copy(alpha = 1f - localProgress * 0.6f), radius = piece.sizeDp, center = androidx.compose.ui.geometry.Offset(x, y))
        }
    }
}
