package com.example.horror

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.hypot

@Composable
fun HorrorGameScreen(viewModel: HorrorGameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050508))
    ) {
        when (state.status) {
            HorrorStatus.READY -> HorrorStartScreen(onStart = viewModel::start)
            HorrorStatus.GAME_OVER, HorrorStatus.ESCAPED -> HorrorEndScreen(
                state = state,
                onRestart = viewModel::restart
            )
            HorrorStatus.PLAYING -> {
                HorrorCanvas(state = state, modifier = Modifier.fillMaxSize())
                HorrorHud(state = state, modifier = Modifier.align(Alignment.TopStart))
                Text(
                    text = state.message,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 68.dp)
                        .background(Color(0xB305050A))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    color = Color(0xFFFFF9C4),
                    fontSize = 12.sp
                )
                HorrorControls(
                    state = state,
                    viewModel = viewModel,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun HorrorCanvas(state: HorrorGameSnapshot, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val columns = state.grid[0].size
        val rows = state.grid.size
        val tileSize = size.height / 9f
        val mapWidth = columns * tileSize
        val mapHeight = rows * tileSize
        val desiredCameraX = (state.player.x + 0.5f) * tileSize - size.width / 2f
        val desiredCameraY = (state.player.y + 0.5f) * tileSize - size.height / 2f
        val cameraX = if (mapWidth > size.width) {
            desiredCameraX.coerceIn(0f, mapWidth - size.width)
        } else {
            (size.width - mapWidth) / 2f
        }
        val cameraY = if (mapHeight > size.height) {
            desiredCameraY.coerceIn(0f, mapHeight - size.height)
        } else {
            (size.height - mapHeight) / 2f
        }
        val visibleRadius = if (state.flashlightOn) 6f else 2.5f

        drawRect(color = Color(0xFF050508), size = size)

        for (y in 0 until rows) {
            for (x in 0 until columns) {
                val screenX = x * tileSize - cameraX
                val screenY = y * tileSize - cameraY
                if (screenX < -tileSize || screenY < -tileSize ||
                    screenX > size.width || screenY > size.height
                ) continue

                val position = HorrorPosition(x, y)
                if (position !in state.explored) continue
                val distance = hypot(
                    (x - state.player.x).toDouble(),
                    (y - state.player.y).toDouble()
                ).toFloat()
                val visible = distance <= visibleRadius
                val baseColor = when (state.grid[y][x]) {
                    HorrorTile.WALL -> Color(0xFF17171D)
                    HorrorTile.FLOOR -> Color(0xFF24242C)
                    HorrorTile.EXIT -> if (state.fuses == state.totalFuses) {
                        Color(0xFF1B5E20)
                    } else {
                        Color(0xFF4A1515)
                    }
                }
                drawRect(
                    color = baseColor.copy(alpha = if (visible) 1f else 0.35f),
                    topLeft = Offset(screenX, screenY),
                    size = Size(tileSize, tileSize)
                )
                if (state.grid[y][x] == HorrorTile.EXIT) {
                    drawRect(
                        color = if (state.fuses == state.totalFuses) Color(0xFF69F0AE) else Color(0xFFFF5252),
                        topLeft = Offset(screenX + 2f, screenY + 2f),
                        size = Size(tileSize - 4f, tileSize - 4f),
                        style = Stroke(width = 2f)
                    )
                }
            }
        }

        fun center(position: HorrorPosition) = Offset(
            (position.x + 0.5f) * tileSize - cameraX,
            (position.y + 0.5f) * tileSize - cameraY
        )

        val playerCenter = center(state.player)
        if (state.noiseRadius > 0) {
            drawCircle(
                color = Color(0x44FFCA28),
                radius = state.noiseRadius * tileSize,
                center = playerCenter,
                style = Stroke(width = 2f)
            )
        }

        for (item in state.items) {
            if (item in state.explored) {
                drawCircle(
                    color = Color(0xFFFFD54F),
                    radius = tileSize * 0.18f,
                    center = center(item)
                )
                drawCircle(
                    color = Color(0xFFFFF9C4),
                    radius = tileSize * 0.07f,
                    center = center(item)
                )
            }
        }

        val monsterDistance = hypot(
            (state.monster.x - state.player.x).toDouble(),
            (state.monster.y - state.player.y).toDouble()
        ).toFloat()
        if (monsterDistance <= visibleRadius || monsterDistance <= 2f) {
            val monsterCenter = center(state.monster)
            drawCircle(
                color = Color(0xFFB71C1C),
                radius = tileSize * 0.36f,
                center = monsterCenter
            )
            drawCircle(
                color = Color(0xFFFFEA00),
                radius = tileSize * 0.06f,
                center = Offset(monsterCenter.x - tileSize * 0.12f, monsterCenter.y - tileSize * 0.08f)
            )
            drawCircle(
                color = Color(0xFFFFEA00),
                radius = tileSize * 0.06f,
                center = Offset(monsterCenter.x + tileSize * 0.12f, monsterCenter.y - tileSize * 0.08f)
            )
        }

        drawCircle(
            color = Color(0xFFECEFF1),
            radius = tileSize * 0.28f,
            center = playerCenter
        )
        drawCircle(
            color = Color(0xFF37474F),
            radius = tileSize * 0.12f,
            center = playerCenter
        )
    }
}

@Composable
private fun HorrorHud(state: HorrorGameSnapshot, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0A0A0F))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HudValue("CAN", state.health.toString(), Color(0xFFEF5350))
            HudValue("AKIL", state.sanity.toString(), Color(0xFFB388FF))
            HudValue("PİL", state.battery.toString(), Color(0xFFFFD54F))
            HudValue("SİGORTA", "${state.fuses}/${state.totalFuses}", Color(0xFF69F0AE))
            HudValue(
                "MOD",
                if (state.running) "KOŞU" else "SESSİZ",
                if (state.running) Color(0xFFFF8A65) else Color(0xFF80D8FF)
            )
        }
    }
}

@Composable
private fun HudValue(label: String, value: String, color: Color) {
    Column {
        Text(text = label, fontSize = 9.sp, color = Color.Gray)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun HorrorControls(
    state: HorrorGameSnapshot,
    viewModel: HorrorGameViewModel,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HorrorButton(text = "↑", onClick = { viewModel.move(0, -1) })
            Row {
                HorrorButton(text = "←", onClick = { viewModel.move(-1, 0) })
                HorrorButton(text = "↓", onClick = { viewModel.move(0, 1) })
                HorrorButton(text = "→", onClick = { viewModel.move(1, 0) })
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HorrorButton(
                text = if (state.flashlightOn) "FENERİ KAPAT" else "FENERİ AÇ",
                onClick = viewModel::toggleFlashlight
            )
            HorrorButton(
                text = if (state.running) "SESSİZ YÜRÜ" else "KOŞ",
                onClick = viewModel::toggleRunning
            )
            HorrorButton(text = "ETKİLEŞİM", onClick = viewModel::interact)
        }
    }
}

@Composable
private fun HorrorButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF26262E),
            contentColor = Color(0xFFECEFF1)
        )
    ) {
        Text(text = text, fontSize = 12.sp)
    }
}

@Composable
private fun HorrorStartScreen(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF205050A)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SESSİZ KAT",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFEF5350)
            )
            Text(
                text = "Dinleyici kördür; seni sesinle bulur.",
                fontSize = 16.sp,
                color = Color(0xFFECEFF1)
            )
            Text(
                text = "Üç sigorta topla. Fener pilini koru. Çıkışa ulaş.",
                fontSize = 14.sp,
                color = Color(0xFFB0BEC5)
            )
            Button(onClick = onStart) {
                Text(text = "BAŞLA", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun HorrorEndScreen(state: HorrorGameSnapshot, onRestart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF205050A)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (state.status == HorrorStatus.ESCAPED) "KAÇTIIN" else "OYUN BİTTİ",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.status == HorrorStatus.ESCAPED) Color(0xFF69F0AE) else Color(0xFFEF5350)
            )
            Text(
                text = state.message,
                fontSize = 16.sp,
                color = Color(0xFFECEFF1)
            )
            Button(onClick = onRestart) {
                Text(text = "YENİDEN BAŞLA", fontSize = 16.sp)
            }
        }
    }
}
