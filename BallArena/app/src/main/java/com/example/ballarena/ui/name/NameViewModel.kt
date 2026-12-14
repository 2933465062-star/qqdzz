package com.example.ballarena.ui.name

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballarena.data.GameRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NameViewModel(private val repo: GameRepository) : ViewModel() {

    val savedName: StateFlow<String?> = repo.nameFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun submit(raw: String, onDone: (String) -> Unit) {
        val n = raw.trim().take(25).ifBlank { "无名球" }
        viewModelScope.launch {
            repo.saveName(n)
            onDone(n)
        }
    }
}
