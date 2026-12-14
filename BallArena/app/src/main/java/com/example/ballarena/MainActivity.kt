package com.example.ballarena

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.ballarena.data.GameRepository
import com.example.ballarena.ui.AppTheme
import com.example.ballarena.ui.navigation.AppNavGraph

class MainActivity : ComponentActivity() {

    private lateinit var repository: GameRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = GameRepository.create(this)
        setContent {
            AppTheme {
                AppNavGraph(repo = repository)
            }
        }
    }
}
