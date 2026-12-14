package com.example.ballarena.ui.game

data class CellView(
    val x: Float, val y: Float, val r: Float,
    val mass: Float, val color: Int, val name: String, val isPlayer: Boolean
)

data class FoodView(
    val x: Float, val y: Float, val r: Float, val color: Int, val gold: Boolean
)

data class VirusView(
    val x: Float, val y: Float, val r: Float
)

data class GameUiState(
    val foods: List<FoodView>,
    val viruses: List<VirusView>,
    val cells: List<CellView>,
    val camX: Float, val camY: Float, val zoom: Float,
    val leaderboard: List<Pair<String, Float>>,
    val mass: Float,
    val dead: Boolean
)
