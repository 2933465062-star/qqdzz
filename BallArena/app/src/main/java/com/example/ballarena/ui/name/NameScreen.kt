package com.example.ballarena.ui.name

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ballarena.data.GameRepository

@Composable
fun NameScreen(
    repo: GameRepository,
    onStart: (String) -> Unit
) {
    val vm: NameViewModel = viewModel(factory = viewModelFactory {
        initializer { NameViewModel(repo) }
    })
    val saved by vm.savedName.collectAsState()
    var input by remember { mutableStateOf(saved ?: "") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("球球大作战")
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("输入昵称") },
            singleLine = true
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { vm.submit(input, onStart) }) {
            Text("开始游戏")
        }
    }
}
