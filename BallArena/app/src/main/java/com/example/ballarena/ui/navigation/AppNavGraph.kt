package com.example.ballarena.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ballarena.data.GameRepository
import com.example.ballarena.ui.game.GameScreen
import com.example.ballarena.ui.name.NameScreen
import com.example.ballarena.ui.rank.RankScreen

@Composable
fun AppNavGraph(repo: GameRepository) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.NAME) {
        composable(Routes.NAME) {
            NameScreen(repo = repo) { name ->
                nav.navigate(Routes.game(name))
            }
        }
        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("name") { type = NavType.StringType })
        ) { back ->
            val name = back.arguments?.getString("name") ?: "无名球"
            GameScreen(name = name) { mass ->
                nav.navigate(Routes.rank(mass)) {
                    popUpTo(Routes.NAME)
                }
            }
        }
        composable(
            route = Routes.RANK,
            arguments = listOf(navArgument("mass") { type = NavType.IntType })
        ) { back ->
            val mass = back.arguments?.getInt("mass") ?: 0
            RankScreen(repo = repo, mass = mass) {
                nav.navigate(Routes.NAME) { popUpTo(0) }
            }
        }
    }
}
