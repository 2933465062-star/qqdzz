package com.example.ballarena.ui.rank

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ballarena.data.GameRepository

@Composable
fun RankScreen(
    repo: GameRepository,
    mass: Int,
    onRetry: () -> Unit
) {
    val vm: RankViewModel = viewModel(factory = viewModelFactory {
        initializer { RankViewModel(repo) }
    })
    val rank by vm.rank.collectAsState()
    val savedName by vm.name.collectAsState()

    LaunchedEffect(Unit) {
        vm.saveResult(savedName ?: "无名球", mass)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("本局质量：$mass")
        Spacer(Modifier.height(16.dp))
        Text("历史排行")
        Spacer(Modifier.height(8.dp))
        rank.forEachIndexed { i, entry ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${i + 1}. ${entry.name}")
                Text("${entry.mass}")
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRetry) { Text("再来一局") }
    }
}
