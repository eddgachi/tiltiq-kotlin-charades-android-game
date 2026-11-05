package com.example.tiltiq.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object TeamSetup : Screen("team_setup")
    data object CategorySelect : Screen("category_select")
    data object PassPhone : Screen("pass_phone")
    data object Gameplay : Screen("gameplay")
    data object RoundSummary : Screen("round_summary")
    data object MatchWinner : Screen("match_winner")
    data object History : Screen("history")
    data object Settings : Screen("settings")

    data object MatchDetail : Screen("match_detail/{matchId}") {
        const val ARG_MATCH_ID = "matchId"
        fun createRoute(matchId: Long) = "match_detail/$matchId"
    }
}
