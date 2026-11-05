package com.example.tiltiq.ui.screens.teamsetup

import androidx.lifecycle.ViewModel
import com.example.tiltiq.ui.session.TeamPalette
import androidx.compose.ui.graphics.toArgb
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class DraftTeam(val id: Int, val name: String, val colorArgb: Int)

private val defaultNames = listOf("Alpha Squad", "Fire Breathers", "Vortex Riders", "The Glitch")

@HiltViewModel
class TeamSetupViewModel @Inject constructor() : ViewModel() {

    private val _draftTeams = MutableStateFlow(
        listOf(0, 1).map { DraftTeam(it, defaultNames[it], TeamPalette[it].toArgb()) }
    )
    val draftTeams: StateFlow<List<DraftTeam>> = _draftTeams.asStateFlow()

    fun updateName(id: Int, name: String) {
        _draftTeams.value = _draftTeams.value.map { if (it.id == id) it.copy(name = name) else it }
    }

    fun addTeam() {
        val teams = _draftTeams.value
        if (teams.size >= 4) return
        val nextId = (teams.maxOfOrNull { it.id } ?: -1) + 1
        val name = defaultNames.getOrElse(teams.size) { "Team ${teams.size + 1}" }
        _draftTeams.value = teams + DraftTeam(nextId, name, TeamPalette[teams.size % TeamPalette.size].toArgb())
    }

    fun removeTeam(id: Int) {
        if (_draftTeams.value.size <= 2) return
        _draftTeams.value = _draftTeams.value.filterNot { it.id == id }
    }

    fun isValid(): Boolean = _draftTeams.value.size in 2..4 && _draftTeams.value.all { it.name.isNotBlank() }
}
