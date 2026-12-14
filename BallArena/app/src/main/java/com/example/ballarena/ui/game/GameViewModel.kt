package com.example.ballarena.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballarena.engine.GameEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.hypot

class GameViewModel(playerName: String) : ViewModel() {

    private val engine = GameEngine(playerName)
    private val _state = MutableStateFlow(snapshot())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    fun attachViewport(w: Float, h: Float) = engine.attachViewport(w, h)

    fun start() {
        viewModelScope.launch {
            while (isActive) {
                engine.update(1f)
                _state.value = snapshot()
                delay(16)
            }
        }
    }

    fun setMove(dx: Float, dy: Float) {
        engine.moveDx = dx
        engine.moveDy = dy
    }

    fun split() {
        val angle = currentAngle()
        engine.splitTeam(engine.player, angle)
    }

    fun spit() {
        val main = engine.player.aliveParts().firstOrNull() ?: return
        engine.spitFromPart(main, currentAngle())
    }

    fun finishMass(): Int = engine.playerMass().toInt()

    private fun currentAngle(): Float {
        return if (hypot(engine.moveDx, engine.moveDy) > 0.01f) {
            atan2(engine.moveDy, engine.moveDx)
        } else 0f
    }

    private fun snapshot(): GameUiState {
        val cells = engine.teams.flatMap { team ->
            team.aliveParts().map { c ->
                CellView(c.x, c.y, c.r, c.mass, c.color, team.name, team.id == "player")
            }
        }
        val foods = engine.foods.map { FoodView(it.x, it.y, it.r, it.color, it.gold) }
        val viruses = engine.viruses.map { VirusView(it.x, it.y, it.r) }
        return GameUiState(
            foods = foods,
            viruses = viruses,
            cells = cells,
            camX = engine.camera.x,
            camY = engine.camera.y,
            zoom = engine.camera.zoom,
            leaderboard = engine.leaderboard(),
            mass = engine.playerMass(),
            dead = engine.isPlayerDead()
        )
    }
}
