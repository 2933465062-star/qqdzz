package com.example.ballarena.ui.navigation

object Routes {
    const val NAME = "name"
    const val GAME = "game?name={name}"
    const val RANK = "rank?mass={mass}"

    fun game(name: String) = "game?name=$name"
    fun rank(mass: Int) = "rank?mass=$mass"
}
