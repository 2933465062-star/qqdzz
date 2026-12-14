package com.example.ballarena.engine

import kotlin.math.max
import kotlin.math.sqrt

/** 单个球体（分身）。颜色为 ARGB Int，引擎层不依赖 Android/Compose。 */
data class Cell(
    val id: String,
    var x: Float,
    var y: Float,
    var mass: Float,
    val color: Int,
    val name: String,
    val isAi: Boolean,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var cooldown: Int = 0,
    var alive: Boolean = true
) {
    val r: Float
        get() = max(12f, sqrt(max(14.0, mass.toDouble())).toFloat() * 2.05f)
}

/** 一个玩家或一支 AI，可含多个分身细胞。 */
data class Team(
    val id: String,
    val name: String,
    val color: Int,
    val isAi: Boolean,
    val parts: MutableList<Cell> = mutableListOf()
) {
    val mass: Float
        get() = parts.filter { it.alive }.sumOf { it.mass.toDouble() }.toFloat()

    val alive: Boolean
        get() = parts.any { it.alive }

    fun aliveParts(): List<Cell> = parts.filter { it.alive }
}

data class Food(
    var x: Float,
    var y: Float,
    var mass: Float,
    val r: Float,
    val color: Int,
    val gold: Boolean
)

data class Virus(
    var x: Float,
    var y: Float,
    val r: Float
)

data class Camera(
    var x: Float,
    var y: Float,
    var zoom: Float
)
