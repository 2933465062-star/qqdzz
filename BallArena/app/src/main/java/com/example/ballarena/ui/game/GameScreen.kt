package com.example.ballarena.ui.game

import android.text.TextPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ballarena.engine.GameEngine
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

@Composable
fun GameScreen(
    name: String,
    onGameOver: (Int) -> Unit
) {
    val vm: GameViewModel = viewModel(factory = viewModelFactory {
        initializer { GameViewModel(name) }
    })
    val state by vm.state.collectAsState()

    LaunchedEffect(Unit) { vm.start() }
    LaunchedEffect(state.dead) {
        if (state.dead) onGameOver(vm.finishMass())
    }

    var stickOrigin by remember { mutableStateOf<Offset?>(null) }

    val namePaint = remember {
        TextPaint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            color = android.graphics.Color.WHITE
            style = android.graphics.Paint.Style.FILL
        }
    }
    val nameStrokePaint = remember {
        TextPaint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            color = android.graphics.Color.BLACK
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 4f
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { vm.attachViewport(it.width.toFloat(), it.height.toFloat()) }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { stickOrigin = it },
                        onDragEnd = { stickOrigin = null; vm.setMove(0f, 0f) },
                        onDragCancel = { stickOrigin = null; vm.setMove(0f, 0f) },
                        onDrag = { change, _ ->
                            val o = stickOrigin ?: change.position
                            val dx = change.position.x - o.x
                            val dy = change.position.y - o.y
                            val len = hypot(dx, dy)
                            if (len > 10f) vm.setMove(dx / len, dy / len) else vm.setMove(0f, 0f)
                        }
                    )
                }
        ) {
            val z = state.zoom
            val world = GameEngine.WORLD

            // 背景
            drawRect(color = Color(0xFFF2FBFF), size = size)

            // 网格（跟随相机，半透明）
            val gridStep = 120f * z
            val firstX = (state.camX * z) % gridStep
            val firstY = (state.camY * z) % gridStep
            val gridColor = Color.Black.copy(alpha = 0.15f)
            var gx = firstX
            while (gx < size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = firstY
            while (gy < size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += gridStep
            }

            // 世界边界
            val border = listOf(
                Offset(0f, 0f), Offset(world, 0f),
                Offset(world, world), Offset(0f, world)
            ).map { Offset((it.x - state.camX) * z, (it.y - state.camY) * z) }
            drawPath(Path().apply {
                moveTo(border[0].x, border[0].y)
                lineTo(border[1].x, border[1].y)
                lineTo(border[2].x, border[2].y)
                lineTo(border[3].x, border[3].y)
                close()
            }, color = Color.Black, style = Stroke(width = 2f))

            // 食物
            state.foods.forEach { f ->
                drawCircle(
                    color = Color(f.color),
                    radius = f.r * z,
                    center = Offset((f.x - state.camX) * z, (f.y - state.camY) * z)
                )
            }

            // 病毒：锯齿多边形
            state.viruses.forEach { v ->
                val cx = (v.x - state.camX) * z
                val cy = (v.y - state.camY) * z
                val vr = v.r * z
                val path = Path()
                val sides = 20
                for (i in 0..sides) {
                    val a = 2.0 * Math.PI * i / sides
                    val px = cx + (cos(a) * vr).toFloat()
                    val py = cy + (sin(a) * vr).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, Color(0xFF7CB342))
                drawPath(path, Color(0xFF33691E), style = Stroke(width = 2f))
            }

            // 细胞：填充 + 描边 + 名字
            state.cells.forEach { c ->
                val cx = (c.x - state.camX) * z
                val cy = (c.y - state.camY) * z
                val cr = c.r * z
                drawCircle(color = Color(c.color), radius = cr, center = Offset(cx, cy))
                drawCircle(
                    color = Color.Black.copy(alpha = 0.35f),
                    radius = cr,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3f)
                )
                if (c.name.isNotBlank()) {
                    val textSize = max(cr / 3f, 12f)
                    namePaint.textSize = textSize
                    nameStrokePaint.textSize = textSize
                    val ty = cy + textSize / 3f
                    val nc = drawContext.canvas.nativeCanvas
                    nc.drawText(c.name, cx, ty, nameStrokePaint)
                    nc.drawText(c.name, cx, ty, namePaint)
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text("质量：${state.mass.toInt()}")
            Spacer(Modifier.height(4.dp))
            state.leaderboard.take(5).forEachIndexed { i, (n, m) ->
                Text("${i + 1}. $n  ${m.toInt()}", color = Color(0xFF334155))
            }
        }

        Row(
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(onClick = { vm.split() }) { Text("分身") }
            Button(onClick = { vm.spit() }) { Text("吐孢子") }
        }
    }
}
