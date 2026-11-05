package com.example.tiltiq.ui.screens.gameplay

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.SensorsOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.domain.model.RoundSummary
import com.example.tiltiq.domain.model.Team
import com.example.tiltiq.domain.model.enums.Difficulty
import com.example.tiltiq.domain.model.enums.InputMode
import com.example.tiltiq.domain.model.enums.TiltGesture
import kotlin.math.abs
import com.example.tiltiq.ui.components.CircularTimer
import com.example.tiltiq.ui.theme.Primary
import com.example.tiltiq.ui.theme.PrimaryContainer
import com.example.tiltiq.ui.theme.SecondaryContainer
import com.example.tiltiq.ui.theme.WinGreen
import kotlinx.coroutines.launch

@Composable
fun GameplayScreen(
    team: Team,
    categories: List<String>,
    difficulty: Difficulty,
    settings: GameSettings,
    onRoundEnded: (RoundSummary) -> Unit,
    onExitMatch: () -> Unit,
    viewModel: RoundViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showExitDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val activity = context as Activity
        val window = activity.window
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val previousOrientation = activity.requestedOrientation
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity.requestedOrientation = previousOrientation
            viewModel.stopRound()
        }
    }

    BackHandler { showExitDialog = true }

    LaunchedEffect(team.id, categories, difficulty) {
        viewModel.startRound(team.name, categories, difficulty, settings, team.score)
    }

    LaunchedEffect(uiState) {
        val state = uiState
        if (state is RoundUiState.Ended) onRoundEnded(state.summary)
    }

    var flashBaseColor by remember { mutableStateOf(Color.Transparent) }
    val flashAlpha = remember { Animatable(0f) }
    val wrongColor = MaterialTheme.colorScheme.error
    LaunchedEffect(Unit) {
        viewModel.gestureFeedback.collect { gesture ->
            flashBaseColor = when (gesture) {
                TiltGesture.CORRECT -> WinGreen
                TiltGesture.WRONG -> wrongColor
                TiltGesture.SKIP -> SecondaryContainer
                TiltGesture.NEAR_HIT -> Color(0xFFFFD54F)
            }
            launch {
                flashAlpha.snapTo(0.45f)
                flashAlpha.animateTo(0f, animationSpec = tween(350))
            }
        }
    }

    val swipeThresholdPx = with(LocalDensity.current) { 56.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(PrimaryContainer, Primary)))
            .let { base ->
                if (settings.inputMode != InputMode.SWIPE) return@let base
                base.pointerInput(settings.inputMode) {
                    var dragOffset = Offset.Zero
                    detectDragGestures(
                        onDragStart = { dragOffset = Offset.Zero },
                        onDragEnd = {
                            val dx = dragOffset.x
                            val dy = dragOffset.y
                            val gesture = when {
                                abs(dy) > abs(dx) && dy < -swipeThresholdPx -> TiltGesture.CORRECT
                                abs(dy) > abs(dx) && dy > swipeThresholdPx -> TiltGesture.WRONG
                                abs(dx) > abs(dy) && dx < -swipeThresholdPx -> TiltGesture.SKIP
                                abs(dx) > abs(dy) && dx > swipeThresholdPx -> TiltGesture.NEAR_HIT
                                else -> null
                            }
                            gesture?.let { viewModel.onGesture(it) }
                        }
                    ) { change, dragAmount ->
                        dragOffset += dragAmount
                        change.consume()
                    }
                }
            }
    ) {
        when (val state = uiState) {
            is RoundUiState.Active -> ActiveRoundContent(
                team = team,
                state = state,
                inputMode = settings.inputMode,
                onPass = viewModel::onPass,
                onTogglePause = viewModel::togglePause
            )
            is RoundUiState.Loading -> Text(
                "Getting words ready…",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
            is RoundUiState.NoWordsAvailable -> Text(
                "Not enough words in this category.\nPick a different pack.",
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )
            is RoundUiState.Ended -> Unit
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(flashBaseColor.copy(alpha = flashAlpha.value))
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Pause this match?") },
            text = { Text("Your scores are saved. You can resume from the Home screen or the Teams tab.") },
            confirmButton = {
                TextButton(onClick = { showExitDialog = false; onExitMatch() }) { Text("Pause & Go Home") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Keep Playing") }
            }
        )
    }
}

@Composable
private fun ActiveRoundContent(
    team: Team,
    state: RoundUiState.Active,
    inputMode: InputMode,
    onPass: () -> Unit,
    onTogglePause: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Pill {
                Text("TEAM ${team.name.uppercase()}", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                Text(state.runningTotal.toString(), color = Color.White, style = MaterialTheme.typography.headlineMedium)
            }
            CircularTimer(timeLeftSeconds = state.timeLeftSeconds, totalSeconds = state.totalSeconds)
            Pill {
                Text(state.currentWord.category, color = Color.White, style = MaterialTheme.typography.labelLarge)
                if (state.currentStreak >= 2) {
                    Text("🔥 ${state.currentStreak}", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (!state.sensorAvailable) {
            Row(
                modifier = Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.SensorsOff, contentDescription = null, tint = Color.White)
                Text(
                    " Sensor unavailable — use PASS to advance",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = state.currentWord.text.uppercase(),
                    color = Color.White,
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = WinGreen, modifier = Modifier.padding(end = 2.dp))
                    Text("Correct", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
                    Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = Color(0xFFFF8A80), modifier = Modifier.padding(start = 12.dp, end = 2.dp))
                    Text("Wrong", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
                    Text("  ◀ Skip", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 12.dp))
                    Text("  Near ▶", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 12.dp))
                }
                Text(
                    if (inputMode == InputMode.TILT) "Tilt the phone" else "Swipe the screen",
                    color = Color.White.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (state.isPaused) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("PAUSED", color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.15f))
                    .clickable(onClick = onTogglePause)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Icon(
                    if (state.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (state.isPaused) "Resume" else "Pause",
                    tint = Color.White
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SecondaryContainer)
                    .clickable(onClick = onPass)
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Redo, contentDescription = null, tint = Color.White)
                Text(" PASS", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun Pill(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}
