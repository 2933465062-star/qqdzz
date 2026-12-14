package com.example.ballarena.ui.rank

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballarena.data.GameRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RankViewModel(private val repo: GameRepository) : ViewModel() {

    val rank = repo.rankFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val name = repo.nameFlow.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun saveResult(playerName: String, mass: Int) {
        viewModelScope.launch { repo.saveRank(playerName, mass) }
    }

    fun clear() {
        viewModelScope.launch { repo.clearRank() }
    }
}
