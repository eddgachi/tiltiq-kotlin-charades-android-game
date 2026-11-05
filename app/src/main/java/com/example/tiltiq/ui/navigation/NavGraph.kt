package com.example.tiltiq.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.ui.components.TiltIQBottomNavBar
import com.example.tiltiq.ui.components.TiltIQTopBar
import com.example.tiltiq.ui.screens.categoryselect.CategorySelectScreen
import com.example.tiltiq.ui.screens.gameplay.GameplayScreen
import com.example.tiltiq.ui.screens.history.MatchHistoryScreen
import com.example.tiltiq.ui.screens.home.HomeScreen
import com.example.tiltiq.ui.screens.matchwinner.MatchWinnerScreen
import com.example.tiltiq.ui.screens.passphone.PassPhoneScreen
import com.example.tiltiq.ui.screens.roundsummary.RoundSummaryScreen
import com.example.tiltiq.ui.screens.settings.SettingsScreen
import com.example.tiltiq.ui.screens.teamsetup.ActiveMatchTeamsScreen
import com.example.tiltiq.ui.screens.teamsetup.TeamSetupScreen
import com.example.tiltiq.ui.session.GameSession

@Composable
fun TiltIQNavGraph() {
    val navController = rememberNavController()
    val gameSession: GameSession = hiltViewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showChrome = currentRoute != Screen.Gameplay.route

    fun goToPassPhoneOrCategories() {
        val categoriesChosen = gameSession.selectedCategories.value.isNotEmpty()
        navController.navigate(if (categoriesChosen) Screen.PassPhone.route else Screen.CategorySelect.route) {
            popUpTo(Screen.Home.route)
        }
    }

    Scaffold(
        topBar = { if (showChrome) TiltIQTopBar() },
        bottomBar = {
            if (showChrome) {
                TiltIQBottomNavBar(currentRoute = currentRoute) { screen ->
                    if (screen == Screen.Home) {
                        // navigate(Home) { popUpTo(Home) } is a self-referential no-op in
                        // Navigation Compose — popping back to the start destination works.
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    } else {
                        navController.navigate(screen.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onStartNewMatch = { navController.navigate(Screen.TeamSetup.route) },
                    onResumeMatch = { goToPassPhoneOrCategories() },
                    onOpenHistory = { navController.navigate(Screen.History.route) },
                    onOpenSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.TeamSetup.route) {
                val hasActiveMatch by gameSession.hasActiveMatch.collectAsState()
                if (hasActiveMatch) {
                    val teams by gameSession.teams.collectAsState()
                    val currentTeam by gameSession.currentTeam.collectAsState()
                    ActiveMatchTeamsScreen(
                        teams = teams,
                        currentTeamId = currentTeam?.id,
                        onSwitchTeam = { gameSession.setCurrentTeam(it) },
                        onEndMatch = {
                            gameSession.finalizeMatch()
                            navController.navigate(Screen.MatchWinner.route) {
                                popUpTo(Screen.Home.route)
                            }
                        }
                    )
                } else {
                    TeamSetupScreen(
                        onContinue = { names ->
                            gameSession.setupTeams(names)
                            navController.navigate(Screen.CategorySelect.route)
                        }
                    )
                }
            }

            composable(Screen.CategorySelect.route) {
                CategorySelectScreen(
                    onStartGame = { categories, difficulty ->
                        gameSession.setCategoriesAndDifficulty(categories, difficulty)
                        navController.navigate(Screen.PassPhone.route) {
                            popUpTo(Screen.CategorySelect.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.PassPhone.route) {
                val currentTeam by gameSession.currentTeam.collectAsState()
                val team = currentTeam
                if (team != null) {
                    PassPhoneScreen(
                        nextTeam = team,
                        onReady = {
                            navController.navigate(Screen.Gameplay.route) {
                                popUpTo(Screen.PassPhone.route) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(Screen.Gameplay.route) {
                val team by gameSession.currentTeam.collectAsState()
                val categories by gameSession.selectedCategories.collectAsState()
                val difficulty by gameSession.selectedDifficulty.collectAsState()
                val settings by gameSession.settingsRepository.settings.collectAsState(initial = GameSettings())
                val currentTeam = team
                if (currentTeam != null) {
                    GameplayScreen(
                        team = currentTeam,
                        categories = categories,
                        difficulty = difficulty,
                        settings = settings,
                        onRoundEnded = { summary ->
                            gameSession.recordRoundResult(summary)
                            navController.navigate(Screen.RoundSummary.route) {
                                popUpTo(Screen.Gameplay.route) { inclusive = true }
                            }
                        },
                        onExitMatch = {
                            navController.popBackStack(Screen.Home.route, inclusive = false)
                        }
                    )
                }
            }

            composable(Screen.RoundSummary.route) {
                val summary by gameSession.lastRoundSummary.collectAsState()
                val settings by gameSession.settingsRepository.settings.collectAsState(initial = GameSettings())
                val currentSummary = summary
                if (currentSummary != null) {
                    RoundSummaryScreen(
                        summary = currentSummary,
                        onNextTeam = {
                            if (gameSession.checkWinCondition(settings.targetScore)) {
                                gameSession.finalizeMatch()
                                navController.navigate(Screen.MatchWinner.route) {
                                    popUpTo(Screen.TeamSetup.route) { inclusive = true }
                                }
                            } else {
                                gameSession.nextTeam()
                                navController.navigate(Screen.PassPhone.route) {
                                    popUpTo(Screen.RoundSummary.route) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }

            composable(Screen.MatchWinner.route) {
                val teams by gameSession.teams.collectAsState()
                MatchWinnerScreen(
                    teams = teams,
                    onPlayAgain = {
                        gameSession.resetForRematch()
                        navController.navigate(Screen.CategorySelect.route) {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onHome = {
                        gameSession.resetAll()
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
                )
            }

            composable(Screen.History.route) {
                MatchHistoryScreen(onResumeMatch = { goToPassPhoneOrCategories() })
            }

            composable(Screen.Settings.route) {
                SettingsScreen(onStartGame = { navController.navigate(Screen.TeamSetup.route) })
            }
        }
    }
}
