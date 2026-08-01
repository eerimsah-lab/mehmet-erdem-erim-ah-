package com.example.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.model.EnemyType
import com.example.data.model.ParticleType
import com.example.data.model.Season
import com.example.data.model.TileType
import com.example.engine.WorldEngine
import com.example.ui.character.cloakColors
import com.example.ui.character.eyeGlowColors
import com.example.ui.character.hairColors
import com.example.ui.character.skinTones
import com.example.viewmodel.GameUiState
import com.example.viewmodel.MultiplayerPlayer
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameCanvas(
    uiState: GameUiState,
    worldEngine: WorldEngine,
    multiplayerFriends: List<MultiplayerPlayer>,
    onTileTap: (Int, Int) -> Unit
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(uiState.zoomScale) {
                detectTapGestures { offset ->
                    val tileSize = 32f * uiState.zoomScale
                    val screenWidth = size.width
                    val screenHeight = size.height

                    val cameraX = uiState.playerX * tileSize - screenWidth / 2f
                    val cameraY = uiState.playerY * tileSize - screenHeight / 2f

                    val worldPxX = offset.x + cameraX
                    val worldPxY = offset.y + cameraY

                    val tileX = (worldPxX / tileSize).toInt()
                    val tileY = (worldPxY / tileSize).toInt()

                    onTileTap(tileX, tileY)
                }
            }
    ) {
        val tileSize = 32f * uiState.zoomScale
        val screenWidth = size.width.toFloat()
        val screenHeight = size.height.toFloat()

        // --- DYNAMIC CAMERA WITH VELOCITY LEAD AND SCREEN SHAKE ---
        val cameraLeadX = uiState.playerVx * 18f
        val rawCameraX = uiState.playerX * tileSize - screenWidth / 2f + cameraLeadX
        val rawCameraY = uiState.playerY * tileSize - screenHeight / 2f

        // Screen shake if hit or near boss
        val isBossNearby = uiState.enemies.any { it.enemyType.isBoss && (it.x - uiState.playerX) * (it.x - uiState.playerX) < 400f }
        val shakeIntensity = if (isBossNearby) 2.5f else 0.0f
        val timeSec = System.currentTimeMillis() / 1000f
        val curTimeMs = System.currentTimeMillis()
        val shakeX = sin(timeSec * 25f) * shakeIntensity
        val shakeY = cos(timeSec * 20f) * shakeIntensity

        val cameraX = rawCameraX + shakeX
        val cameraY = rawCameraY + shakeY

        // --- 1. DYNAMIC DAY/NIGHT & SEASON SKY BACKGROUND ---
        val hour = uiState.timeState.hour
        val season = uiState.timeState.season

        val (skyTopColor, skyBottomColor) = when {
            hour in 5.0f..8.0f -> Color(0xFF2D112C) to Color(0xFFFF7043) // Dawn
            hour in 8.0f..17.0f -> Color(0xFF0F1B33) to Color(0xFF1E3A5F) // Day
            hour in 17.0f..20.0f -> Color(0xFF31123F) to Color(0xFFC2185B) // Sunset
            else -> Color(0xFF05030A) to Color(0xFF0B0718) // Night
        }

        drawRect(
            brush = Brush.verticalGradient(listOf(skyTopColor, skyBottomColor)),
            size = Size(screenWidth, screenHeight)
        )

        // --- PARALLAX BACKGROUND SILHOUETTE LAYERS ---
        if (uiState.playerY < 35) {
            val bgOffset1 = cameraX * 0.15f
            val bgOffset2 = cameraX * 0.35f

            // Distant Mountain Silhouettes
            val mountainPath = Path().apply {
                moveTo(0f - (bgOffset1 % 300f), screenHeight)
                lineTo(0f - (bgOffset1 % 300f), screenHeight - 120f)
                lineTo(80f - (bgOffset1 % 300f), screenHeight - 220f)
                lineTo(180f - (bgOffset1 % 300f), screenHeight - 140f)
                lineTo(280f - (bgOffset1 % 300f), screenHeight - 260f)
                lineTo(380f - (bgOffset1 % 300f), screenHeight - 110f)
                lineTo(screenWidth + 300f, screenHeight)
                close()
            }
            drawPath(mountainPath, color = skyTopColor.copy(alpha = 0.45f))

            // Nearer Ruin Pillars Parallax
            for (pX in -200..screenWidth.toInt() + 400 step 160) {
                val pillarX = pX - (bgOffset2 % 160f)
                drawRect(
                    color = Color(0x22100820),
                    topLeft = Offset(pillarX, screenHeight - 320f),
                    size = Size(28f, 320f)
                )
            }
        }

        // Draw Celestial Body (Sun/Moon)
        if (uiState.playerY < 25) {
            val angle = ((hour - 6f) / 24f) * 2 * Math.PI
            val celestialX = screenWidth * 0.5f + cos(angle).toFloat() * screenWidth * 0.4f
            val celestialY = screenHeight * 0.35f + sin(angle).toFloat() * 160f

            if (hour in 6.0f..18.0f) {
                // Sun with specular glint
                drawCircle(color = Color(0xFFFFD54F), radius = 32f, center = Offset(celestialX, celestialY))
                drawCircle(color = Color(0x33FFB300), radius = 60f, center = Offset(celestialX, celestialY))
            } else {
                // Moon
                drawCircle(color = Color(0xFFE0E0E0), radius = 28f, center = Offset(celestialX, celestialY))
                drawCircle(color = Color(0x33B388FF), radius = 55f, center = Offset(celestialX, celestialY))
            }
        }

        // --- 2. DRAW HYPER-DETAILED TILE MAP ---
        val minTileX = (cameraX / tileSize).toInt().coerceAtLeast(0)
        val maxTileX = ((cameraX + screenWidth) / tileSize).toInt().coerceAtMost(worldEngine.width - 1)
        val minTileY = (cameraY / tileSize).toInt().coerceAtLeast(0)
        val maxTileY = ((cameraY + screenHeight) / tileSize).toInt().coerceAtMost(worldEngine.height - 1)

        for (x in minTileX..maxTileX) {
            for (y in minTileY..maxTileY) {
                val tile = worldEngine.grid[x][y]
                val screenX = x * tileSize - cameraX
                val screenY = y * tileSize - cameraY

                if (tile != TileType.AIR) {
                    // Base Block Fill
                    drawRect(
                        color = tile.color,
                        topLeft = Offset(screenX, screenY),
                        size = Size(tileSize, tileSize)
                    )

                    // Fine Pixel Texture Details
                    when (tile) {
                        TileType.DIRT, TileType.MOSS_DIRT -> {
                            // Sub-pixel soil specks & root fibers
                            drawRect(color = Color(0x33000000), topLeft = Offset(screenX + 4f, screenY + 8f), size = Size(6f, 4f))
                            drawRect(color = Color(0x22FFFFFF), topLeft = Offset(screenX + 18f, screenY + 20f), size = Size(4f, 4f))
                            drawRect(color = Color(0x33000000), topLeft = Offset(screenX + 12f, screenY + 16f), size = Size(8f, 3f))

                            if (tile == TileType.MOSS_DIRT) {
                                val topGrassColor = if (season == Season.WINTER) Color(0xFFE0F7FA) else Color(0xFF64DD17)
                                drawRect(color = topGrassColor, topLeft = Offset(screenX, screenY), size = Size(tileSize, 6f))
                                // Micro Grass Tufts
                                drawRect(color = topGrassColor, topLeft = Offset(screenX + 4f, screenY - 2f), size = Size(3f, 4f))
                                drawRect(color = topGrassColor, topLeft = Offset(screenX + 16f, screenY - 3f), size = Size(4f, 5f))
                                drawRect(color = topGrassColor, topLeft = Offset(screenX + 24f, screenY - 2f), size = Size(3f, 4f))
                            }
                        }
                        TileType.SHADOW_STONE, TileType.OBSIDIAN -> {
                            // Stone grain texture noise
                            drawRect(color = Color(0x22000000), topLeft = Offset(screenX + 2f, screenY + 4f), size = Size(8f, 6f))
                            drawRect(color = Color(0x22000000), topLeft = Offset(screenX + 16f, screenY + 18f), size = Size(10f, 8f))
                            drawRect(color = Color(0x22FFFFFF), topLeft = Offset(screenX + 20f, screenY + 6f), size = Size(4f, 4f))
                            drawRect(color = Color(0x11FFFFFF), topLeft = Offset(screenX + 6f, screenY + 22f), size = Size(5f, 5f))

                            if (tile == TileType.OBSIDIAN) {
                                // Magma glass purple veins
                                drawRect(color = Color(0x667C4DFF), topLeft = Offset(screenX + 8f, screenY + 8f), size = Size(14f, 2f))
                                drawRect(color = Color(0x667C4DFF), topLeft = Offset(screenX + 18f, screenY + 14f), size = Size(8f, 2f))
                            }
                        }
                        TileType.IRON_ORE -> {
                            // Metallic Nuggets with Glint Specular Highlight
                            drawCircle(color = Color(0xFFB0BEC5), radius = 5f, center = Offset(screenX + 10f, screenY + 12f))
                            drawCircle(color = Color.White, radius = 1.5f, center = Offset(screenX + 9f, screenY + 10f)) // Metallic Glint

                            drawCircle(color = Color(0xFFB0BEC5), radius = 6f, center = Offset(screenX + 22f, screenY + 20f))
                            drawCircle(color = Color.White, radius = 2f, center = Offset(screenX + 21f, screenY + 18f)) // Glint
                        }
                        TileType.GOLD_ORE -> {
                            // Sparkling Gold Ore Veins
                            drawCircle(color = Color(0xFFFFD54F), radius = 6f, center = Offset(screenX + 12f, screenY + 16f))
                            drawCircle(color = Color(0xFFFFF59D), radius = 2f, center = Offset(screenX + 11f, screenY + 14f)) // Gold Specular

                            drawCircle(color = Color(0xFFFFD54F), radius = 5f, center = Offset(screenX + 22f, screenY + 8f))
                            drawCircle(color = Color(0xFFFFF59D), radius = 2f, center = Offset(screenX + 21f, screenY + 6f))
                        }
                        TileType.RUNE_CRYSTAL -> {
                            // Diamond Faceted Rune Crystal with Outer Bloom Halo
                            drawCircle(color = Color(0x44E040FB), radius = 18f, center = Offset(screenX + 16f, screenY + 16f))

                            val gemPath = Path().apply {
                                moveTo(screenX + 16f, screenY + 4f)
                                lineTo(screenX + 26f, screenY + 16f)
                                lineTo(screenX + 16f, screenY + 28f)
                                lineTo(screenX + 6f, screenY + 16f)
                                close()
                            }
                            drawPath(gemPath, color = Color(0xFFEA80FC))
                            // Facet Highlight
                            drawRect(color = Color.White.copy(alpha = 0.8f), topLeft = Offset(screenX + 14f, screenY + 10f), size = Size(4f, 4f))
                        }
                        TileType.DARK_WOOD, TileType.WOOD_WALL -> {
                            // Wood Grain Lines & Ring
                            drawRect(color = Color(0x33000000), topLeft = Offset(screenX + 2f, screenY + 6f), size = Size(28f, 2f))
                            drawRect(color = Color(0x33000000), topLeft = Offset(screenX + 2f, screenY + 16f), size = Size(28f, 2f))
                            drawRect(color = Color(0x33000000), topLeft = Offset(screenX + 2f, screenY + 24f), size = Size(28f, 2f))
                            drawCircle(color = Color(0x22000000), radius = 4f, center = Offset(screenX + 20f, screenY + 11f))
                        }
                        TileType.LEAF -> {
                            // Lush Leaf Texture with Background Depth & Shimmer
                            val leafSway = (kotlin.math.sin(curTimeMs * 0.003f + x) * 1.5f).toFloat()
                            val distToPlayer = kotlin.math.hypot(x - uiState.playerX, y - uiState.playerY)
                            val leafAlpha = if (distToPlayer < 2.5f) 0.65f else 0.9f // Fade leaves when player is behind tree

                            drawCircle(color = Color(0xFF1B5E20).copy(alpha = leafAlpha), radius = tileSize * 0.45f, center = Offset(screenX + 16f, screenY + 16f))
                            drawCircle(color = Color(0xFF43A047).copy(alpha = leafAlpha), radius = tileSize * 0.35f, center = Offset(screenX + 14f + leafSway, screenY + 12f))
                            drawCircle(color = Color(0xFF81C784).copy(alpha = leafAlpha), radius = tileSize * 0.18f, center = Offset(screenX + 10f + leafSway, screenY + 9f))
                            // Apple / Berry accent on leaves
                            if ((x * 7 + y * 13) % 9 == 0) {
                                drawCircle(color = Color(0xFFFF1744).copy(alpha = leafAlpha), radius = 3.5f, center = Offset(screenX + 20f, screenY + 20f))
                                drawCircle(color = Color.White.copy(alpha = leafAlpha), radius = 1f, center = Offset(screenX + 19f, screenY + 19f))
                            }
                        }
                        TileType.BUSH -> {
                            // Detailed Bush Mound
                            drawCircle(color = Color(0xFF2E7D32), radius = 10f, center = Offset(screenX + 16f, screenY + 22f))
                            drawCircle(color = Color(0xFF4CAF50), radius = 8f, center = Offset(screenX + 10f, screenY + 18f))
                            drawCircle(color = Color(0xFF66BB6A), radius = 7f, center = Offset(screenX + 22f, screenY + 18f))
                            drawCircle(color = Color(0xFFFF8A80), radius = 2f, center = Offset(screenX + 12f, screenY + 16f)) // Red Berries
                            drawCircle(color = Color(0xFFFF8A80), radius = 2f, center = Offset(screenX + 20f, screenY + 18f))
                        }
                        TileType.FLOWER -> {
                            // Gentle Swaying Blossom
                            val flowerSway = (kotlin.math.sin(curTimeMs * 0.004f + x * 2) * 2f).toFloat()
                            drawRect(color = Color(0xFF388E3C), topLeft = Offset(screenX + 15f, screenY + 16f), size = Size(2f, 16f)) // Green Stem
                            drawCircle(color = Color(0xFF2E7D32), radius = 4f, center = Offset(screenX + 12f, screenY + 24f)) // Leaf
                            // Petals
                            val flowerCenter = Offset(screenX + 16f + flowerSway, screenY + 14f)
                            drawCircle(color = Color(0xFFF8BBD0), radius = 6f, center = flowerCenter)
                            drawCircle(color = Color(0xFFFF4081), radius = 4.5f, center = flowerCenter)
                            drawCircle(color = Color(0xFFFFEB3B), radius = 2.5f, center = flowerCenter) // Yellow Core
                        }
                        TileType.TORCH -> {
                            // Torch Handle
                            drawRect(color = Color(0xFF795548), topLeft = Offset(screenX + 14f, screenY + 12f), size = Size(4f, 16f))
                            // Radiant Flame Bloom
                            drawCircle(color = Color(0x33FF6D00), radius = 22f, center = Offset(screenX + 16f, screenY + 10f))
                            drawCircle(color = Color(0xFFFFD54F), radius = 8f, center = Offset(screenX + 16f, screenY + 10f))
                            drawCircle(color = Color(0xFFFF3D00), radius = 4f, center = Offset(screenX + 16f, screenY + 10f))
                        }
                        else -> {}
                    }

                    // Pixel Edge Bevel
                    drawRect(
                        color = Color(0x2A000000),
                        topLeft = Offset(screenX, screenY),
                        size = Size(tileSize, tileSize),
                        style = Stroke(width = 1f)
                    )

                    // Minecraft-Style Mining Cracks Animation Overlay
                    val curDurability = worldEngine.durabilityGrid[x][y]
                    val maxDurability = tile.maxDurability
                    if (curDurability in 1 until maxDurability) {
                        val crackRatio = 1f - (curDurability.toFloat() / maxDurability.toFloat())
                        drawMiningCrackOverlay(screenX, screenY, tileSize, crackRatio)
                    }
                }
            }
        }

        // --- 3. DARKNESS FOG OF WAR & DAY/NIGHT LIGHTING ---
        val ambientNightDarkness = if (uiState.timeState.isNight && uiState.playerY < 20) 0.55f else 0.0f

        for (x in minTileX..maxTileX) {
            for (y in minTileY..maxTileY) {
                val screenX = x * tileSize - cameraX
                val screenY = y * tileSize - cameraY

                val isExplored = worldEngine.exploredGrid[x][y]
                if (!isExplored) {
                    // Hidden cavern rock until dug / approached
                    drawRect(
                        color = Color(0xFF0A0712),
                        topLeft = Offset(screenX, screenY),
                        size = Size(tileSize, tileSize)
                    )
                } else {
                    val light = worldEngine.lightGrid[x][y]
                    val baseDarkness = (1.0f - (light / 12.0f)).coerceIn(0.0f, 0.94f)
                    val totalDarkness = (baseDarkness + ambientNightDarkness).coerceAtMost(0.95f)

                    if (totalDarkness > 0.05f) {
                        drawRect(
                            color = Color.Black.copy(alpha = totalDarkness),
                            topLeft = Offset(screenX, screenY),
                            size = Size(tileSize, tileSize)
                        )
                    }
                }
            }
        }

        // --- ATMOSPHERIC WEATHER & DRIFTING MIST ---
        if (uiState.playerY < 28) {
            // Surface Rain / Snow
            for (i in 0..25) {
                val dropX = (curTimeMs * 0.4f + i * 73f) % (screenWidth + 100f) - 50f
                val dropY = (curTimeMs * 0.8f + i * 47f) % screenHeight
                if (season == Season.WINTER) {
                    drawCircle(color = Color.White.copy(alpha = 0.6f), radius = 2.5f, center = Offset(dropX, dropY))
                } else {
                    drawLine(
                        color = Color(0x7780D8FF),
                        start = Offset(dropX, dropY),
                        end = Offset(dropX - 6f, dropY + 18f),
                        strokeWidth = 1.5f
                    )
                }
            }
        } else {
            // Cavern Floating Mist
            val mistOffsetX = (curTimeMs * 0.02f) % screenWidth
            drawRect(
                color = Color(0x1278909C),
                topLeft = Offset(mistOffsetX - screenWidth, 0f),
                size = Size(screenWidth * 2f, screenHeight)
            )
        }

        // --- 4. CHARACTERISTIC & DETAILED MONSTER & NPC DRAWING (CULLED & OPTIMIZED) ---
        // NPC Eldrin Drawing at (48, 11)
        val npx = 48f * tileSize - cameraX
        val npy = 11.2f * tileSize - cameraY
        if (npx in -50f..screenWidth + 50f && npy in -50f..screenHeight + 50f) {
            drawCircle(color = Color(0x44FFD54F), radius = 24f, center = Offset(npx, npy - 10f))
            drawRoundRect(color = Color(0xFF3F51B5), topLeft = Offset(npx - 10f, npy - 8f), size = Size(20f, 26f), cornerRadius = CornerRadius(4f, 4f)) // Blue Robe
            drawCircle(color = Color(0xFFFFCC80), radius = 9f, center = Offset(npx, npy - 20f)) // Face
            drawCircle(color = Color.White, radius = 7f, center = Offset(npx, npy - 14f)) // White Beard
            drawRect(color = Color(0xFF1A237E), topLeft = Offset(npx - 12f, npy - 28f), size = Size(24f, 5f)) // Hat brim
        }

        for (enemy in uiState.enemies) {
            val esx = enemy.x * tileSize - cameraX
            val esy = enemy.y * tileSize - cameraY

            // Viewport Culling: Skip rendering off-screen monsters
            if (esx !in -60f..screenWidth + 60f || esy !in -60f..screenHeight + 60f) continue

            when (enemy.enemyType) {
                EnemyType.DAY_SLIME -> {
                    val squishY = sin(curTimeMs * 0.008f) * 2f
                    drawCircle(color = enemy.color, radius = 16f, center = Offset(esx, esy + squishY))
                    drawCircle(color = Color.White, radius = 3.5f, center = Offset(esx - 5f, esy - 4f + squishY))
                    drawCircle(color = Color.Black, radius = 1.5f, center = Offset(esx - 4f, esy - 4f + squishY))
                    drawCircle(color = Color.White, radius = 3.5f, center = Offset(esx + 5f, esy - 4f + squishY))
                    drawCircle(color = Color.Black, radius = 1.5f, center = Offset(esx + 6f, esy - 4f + squishY))
                }
                EnemyType.NIGHT_DEMON -> {
                    // Horned Red Demon with Cape and Horns
                    drawRect(color = Color(0xFFB71C1C), topLeft = Offset(esx - 14f, esy - 20f), size = Size(28f, 36f))
                    // Obsidian Horns
                    drawRect(color = Color(0xFF212121), topLeft = Offset(esx - 12f, esy - 30f), size = Size(5f, 10f))
                    drawRect(color = Color(0xFF212121), topLeft = Offset(esx + 7f, esy - 30f), size = Size(5f, 10f))
                    // Fiery Eyes
                    drawCircle(color = Color(0xFFFFEA00), radius = 4f, center = Offset(esx - 6f, esy - 12f))
                    drawCircle(color = Color(0xFFFFEA00), radius = 4f, center = Offset(esx + 6f, esy - 12f))
                    // Claws
                    drawRect(color = Color(0xFFFF1744), topLeft = Offset(esx - 18f, esy - 2f), size = Size(5f, 8f))
                    drawRect(color = Color(0xFFFF1744), topLeft = Offset(esx + 13f, esy - 2f), size = Size(5f, 8f))
                }
                EnemyType.VOID_HUNTER -> {
                    // Shadow Stalker
                    drawRect(color = Color(0xFF1A0A2A), topLeft = Offset(esx - 14f, esy - 20f), size = Size(28f, 36f))
                    drawCircle(color = Color(0xFFE040FB), radius = 18f, center = Offset(esx, esy - 2f))
                    drawCircle(color = Color.Red, radius = 4f, center = Offset(esx - 6f, esy - 12f))
                    drawCircle(color = Color.Red, radius = 4f, center = Offset(esx + 6f, esy - 12f))
                }
                EnemyType.WILD_BOAR -> {
                    // Bristly Wild Boar
                    drawRoundRect(color = Color(0xFF4E342E), topLeft = Offset(esx - 18f, esy - 14f), size = Size(36f, 24f), cornerRadius = CornerRadius(6f, 6f))
                    drawRect(color = Color(0xFF3E2723), topLeft = Offset(esx - 18f, esy - 18f), size = Size(36f, 4f)) // Spine bristles
                    // Curved White Tusks
                    drawRect(color = Color.White, topLeft = Offset(esx + 14f, esy - 4f), size = Size(6f, 10f))
                    drawCircle(color = Color(0xFFFF1744), radius = 3f, center = Offset(esx + 10f, esy - 8f)) // Red eye
                    // Legs
                    drawRect(color = Color(0xFF212121), topLeft = Offset(esx - 12f, esy + 10f), size = Size(5f, 6f))
                    drawRect(color = Color(0xFF212121), topLeft = Offset(esx + 7f, esy + 10f), size = Size(5f, 6f))
                }
                EnemyType.MIMIC_CHEST -> {
                    if (enemy.mimicHitCount < 2) {
                        // Passive Disguised Chest with subtle wobble
                        val wobbleX = sin(curTimeMs * 0.005f) * 1.5f
                        drawRect(color = Color(0xFF8D6E63), topLeft = Offset(esx - 14f + wobbleX, esy - 14f), size = Size(28f, 24f))
                        drawRect(color = Color(0xFF5D4037), topLeft = Offset(esx - 14f + wobbleX, esy - 4f), size = Size(28f, 3f))
                        drawRect(color = Color(0xFFFFD54F), topLeft = Offset(esx - 4f + wobbleX, esy - 6f), size = Size(8f, 8f))
                    } else {
                        // Awakened Angry Mimic
                        drawCircle(color = Color(0x55E040FB), radius = 22f, center = Offset(esx, esy - 5f))
                        drawRect(color = Color(0xFF3E2723), topLeft = Offset(esx - 16f, esy - 20f), size = Size(32f, 30f))
                        drawCircle(color = Color.Red, radius = 4f, center = Offset(esx - 6f, esy - 12f))
                        drawCircle(color = Color.Red, radius = 4f, center = Offset(esx + 6f, esy - 12f))
                        // Sharp White Teeth
                        drawRect(color = Color.White, topLeft = Offset(esx - 12f, esy - 2f), size = Size(5f, 7f))
                        drawRect(color = Color.White, topLeft = Offset(esx - 3f, esy - 2f), size = Size(5f, 7f))
                        drawRect(color = Color.White, topLeft = Offset(esx + 6f, esy - 2f), size = Size(5f, 7f))
                    }
                }
                EnemyType.CHICKEN -> {
                    // Fluffy Chicken with Wing & Comb
                    val wingFlap = sin(curTimeMs * 0.015f) * 3f
                    drawCircle(color = Color(0xFFFFF59D), radius = 11f, center = Offset(esx, esy))
                    // Head
                    drawCircle(color = Color(0xFFFFF59D), radius = 7f, center = Offset(esx + 6f, esy - 8f))
                    // Red Comb & Wattle
                    drawRect(color = Color(0xFFFF1744), topLeft = Offset(esx + 4f, esy - 17f), size = Size(5f, 5f))
                    drawRect(color = Color(0xFFFF1744), topLeft = Offset(esx + 9f, esy - 4f), size = Size(3f, 5f))
                    // Orange Beak
                    drawRect(color = Color(0xFFFF9800), topLeft = Offset(esx + 12f, esy - 9f), size = Size(5f, 4f))
                    // Eye
                    drawCircle(color = Color.Black, radius = 1.5f, center = Offset(esx + 8f, esy - 9f))
                    // Flapping Wing
                    drawOval(color = Color(0xFFFFF176), topLeft = Offset(esx - 7f, esy - 4f + wingFlap), size = Size(10f, 7f))
                    // Yellow Legs
                    drawRect(color = Color(0xFFFFD54F), topLeft = Offset(esx - 4f, esy + 11f), size = Size(3f, 5f))
                    drawRect(color = Color(0xFFFFD54F), topLeft = Offset(esx + 2f, esy + 11f), size = Size(3f, 5f))
                }
                EnemyType.COW -> {
                    // Spotted Cow with Pink Snout & Horns
                    drawRoundRect(color = Color(0xFFFAFAFA), topLeft = Offset(esx - 20f, esy - 16f), size = Size(40f, 28f), cornerRadius = CornerRadius(6f, 6f))
                    // Black Spots
                    drawCircle(color = Color(0xFF212121), radius = 6f, center = Offset(esx - 10f, esy - 8f))
                    drawCircle(color = Color(0xFF212121), radius = 7f, center = Offset(esx + 8f, esy - 4f))
                    drawCircle(color = Color(0xFF212121), radius = 5f, center = Offset(esx, esy + 4f))
                    // Head & Pink Snout
                    drawRoundRect(color = Color(0xFFFAFAFA), topLeft = Offset(esx + 14f, esy - 18f), size = Size(14f, 16f), cornerRadius = CornerRadius(4f, 4f))
                    drawRect(color = Color(0xFFF8BBD0), topLeft = Offset(esx + 20f, esy - 10f), size = Size(8f, 8f)) // Pink Snout
                    drawRect(color = Color(0xFF424242), topLeft = Offset(esx + 22f, esy - 8f), size = Size(2f, 2f)) // Nostril
                    // Horns
                    drawRect(color = Color(0xFFFFF59D), topLeft = Offset(esx + 12f, esy - 23f), size = Size(4f, 6f))
                    // Legs
                    drawRect(color = Color(0xFF424242), topLeft = Offset(esx - 14f, esy + 12f), size = Size(5f, 6f))
                    drawRect(color = Color(0xFF424242), topLeft = Offset(esx + 8f, esy + 12f), size = Size(5f, 6f))
                }
                EnemyType.SHEEP -> {
                    // Fluffy Puffy Cloud Wool Sheep
                    drawCircle(color = Color(0xFFF5F5F5), radius = 13f, center = Offset(esx - 6f, esy - 4f))
                    drawCircle(color = Color(0xFFFAFAFA), radius = 14f, center = Offset(esx + 2f, esy - 2f))
                    drawCircle(color = Color(0xFFEEEEEE), radius = 11f, center = Offset(esx + 8f, esy - 6f))
                    // Black Head & Ears
                    drawRoundRect(color = Color(0xFF37474F), topLeft = Offset(esx + 12f, esy - 10f), size = Size(12f, 14f), cornerRadius = CornerRadius(4f, 4f))
                    drawCircle(color = Color.White, radius = 1.5f, center = Offset(esx + 18f, esy - 6f)) // Eye
                    // Legs
                    drawRect(color = Color(0xFF263238), topLeft = Offset(esx - 10f, esy + 10f), size = Size(4f, 7f))
                    drawRect(color = Color(0xFF263238), topLeft = Offset(esx + 4f, esy + 10f), size = Size(4f, 7f))
                }
                EnemyType.CRYSTAL_BAT -> {
                    val batWings = sin(curTimeMs * 0.012f) * 6f
                    drawCircle(color = Color(0xFF00B0FF), radius = 14f, center = Offset(esx - 12f, esy + batWings))
                    drawCircle(color = Color(0xFF00B0FF), radius = 14f, center = Offset(esx + 12f, esy + batWings))
                    drawCircle(color = Color(0xFFB388FF), radius = 10f, center = Offset(esx, esy))
                }
                EnemyType.ABYSS_BOSS -> {
                    drawRoundRect(
                        color = Color(0xFF263238),
                        topLeft = Offset(esx - 30f, esy - 40f),
                        size = Size(60f, 65f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawCircle(color = Color(0xFFFF3D00), radius = 14f, center = Offset(esx, esy - 10f))
                    drawCircle(color = Color(0xFFFFD54F), radius = 8f, center = Offset(esx, esy - 10f))
                }
            }

            // Health bar / Tamed Heart above enemy
            if (enemy.isTamed) {
                // Tamed Pink Heart badge floating over head
                val heartPulse = sin(curTimeMs * 0.008f) * 2f
                drawCircle(color = Color(0xFFFF4081), radius = 7f, center = Offset(esx, esy - 28f + heartPulse))
                drawCircle(color = Color.White, radius = 2.5f, center = Offset(esx - 2f, esy - 30f + heartPulse))
            } else if (!enemy.enemyType.isAnimal && !(enemy.enemyType.isMimic && enemy.mimicHitCount < 2)) {
                val hpRatio = enemy.hp.toFloat() / enemy.maxHp.toFloat()
                val barWidth = if (enemy.enemyType.isBoss) 70f else 32f
                drawRect(color = Color.DarkGray, topLeft = Offset(esx - barWidth / 2, esy - 34f), size = Size(barWidth, 5f))
                drawRect(color = if (enemy.enemyType.isBoss) Color(0xFFFF3D00) else Color.Red, topLeft = Offset(esx - barWidth / 2, esy - 34f), size = Size(barWidth * hpRatio, 5f))
            }
        }

        // --- 5. DETAILED FINE PIXEL CHARACTER DRAWING (WITH HEAD TRACKING & ANIMATED LEGS) ---
        val psx = uiState.playerX * tileSize - cameraX
        val psy = uiState.playerY * tileSize - cameraY
        val cust = uiState.characterCustomization

        val skinCol = skinTones.getOrElse(cust.skinToneIndex) { skinTones[0] }
        val hairCol = hairColors.getOrElse(cust.hairColorIndex) { hairColors[0] }
        val cloakCol = cloakColors.getOrElse(cust.cloakColorIndex) { cloakColors[0] }
        val eyeCol = eyeGlowColors.getOrElse(cust.eyeGlowIndex) { eyeGlowColors[0] }

        val isMoving = kotlin.math.abs(uiState.playerVx) > 0.02f
        val walkPhase = curTimeMs * 0.024f
        val bodyBob = if (isMoving) (kotlin.math.abs(sin(walkPhase.toDouble())) * 3.0).toFloat() else 0f
        val walkCycle = if (isMoving) sin(walkPhase.toDouble()).toFloat() * 10f else 0f
        val headOffset = if (uiState.facingRight) 4f else -4f
        val curPsy = psy - bodyBob

        // Character Ground Level Calculation (Align feet exactly with top of solid ground tile)
        val groundLevelY = psy + 0.9f * tileSize
        val curGroundY = groundLevelY - bodyBob

        // Ground Drop Shadow under feet
        drawOval(
            color = Color.Black.copy(alpha = 0.38f),
            topLeft = Offset(psx - 14f, groundLevelY - 2f),
            size = Size(28f, 5f)
        )

        // Animated Legs & Boots (Resting perfectly on ground level)
        val legLeftOffset = -5f + walkCycle
        val legRightOffset = 3f - walkCycle
        drawRect(color = Color(0xFF1C2833), topLeft = Offset(psx + legLeftOffset, curGroundY - 14f), size = Size(5f, 9f))
        drawRect(color = Color(0xFF1C2833), topLeft = Offset(psx + legRightOffset, curGroundY - 14f), size = Size(5f, 9f))
        drawRect(color = Color(0xFF212121), topLeft = Offset(psx + legLeftOffset - 1f, curGroundY - 5f), size = Size(7f, 5f)) // Left Boot
        drawRect(color = Color(0xFF212121), topLeft = Offset(psx + legRightOffset - 1f, curGroundY - 5f), size = Size(7f, 5f)) // Right Boot

        // Fine Cloak Layer
        drawRoundRect(
            color = cloakCol,
            topLeft = Offset(psx - 14f, curGroundY - 37f),
            size = Size(28f, 26f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Detailed Chest Armor
        drawRoundRect(
            color = Color(0xFF37474F),
            topLeft = Offset(psx - 10f, curGroundY - 37f),
            size = Size(20f, 22f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        // Gold Belt Buckle
        drawRect(color = Color(0xFFFFD54F), topLeft = Offset(psx - 4f, curGroundY - 21f), size = Size(8f, 4f))

        // Head & Skin (Shifts dynamically with movement direction)
        val headX = psx + headOffset
        val headY = curGroundY - 59f
        drawRoundRect(
            color = skinCol,
            topLeft = Offset(headX - 11f, headY),
            size = Size(22f, 22f),
            cornerRadius = CornerRadius(5f, 5f)
        )

        // Fine Pixel Hair Strands
        drawRoundRect(
            color = hairCol,
            topLeft = Offset(headX - 12f, headY - 3f),
            size = Size(24f, 12f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        val lockX = if (uiState.facingRight) headX + 7f else headX - 13f
        drawRect(color = hairCol, topLeft = Offset(lockX, headY + 4f), size = Size(5f, 10f)) // Side lock

        // Eye Glow & Directional Pupil
        val eyeShiftX = if (uiState.facingRight) 2f else -2f
        drawCircle(color = eyeCol, radius = 3.5f, center = Offset(headX - 4f + eyeShiftX, headY + 9f))
        drawCircle(color = eyeCol, radius = 3.5f, center = Offset(headX + 4f + eyeShiftX, headY + 9f))
        drawCircle(color = eyeCol.copy(alpha = 0.45f), radius = 8f, center = Offset(headX + eyeShiftX, headY + 9f))

        // Weapon/Tool in Hand
        val activeItem = uiState.hotbar.getOrNull(uiState.activeHotbarIndex)?.item
        if (activeItem != null) {
            when (activeItem.category) {
                "Silah" -> {
                    drawRect(color = Color(0xFFE0E0E0), topLeft = Offset(psx + 10f, psy - 22f), size = Size(6f, 32f))
                    drawRect(color = Color(0xFFFFD54F), topLeft = Offset(psx + 7f, psy + 2f), size = Size(12f, 4f))
                }
                "Alet" -> {
                    drawRect(color = Color(0xFF795548), topLeft = Offset(psx + 10f, psy - 15f), size = Size(5f, 26f))
                    drawRect(color = Color(0xFFB0BEC5), topLeft = Offset(psx + 5f, psy - 20f), size = Size(15f, 6f))
                }
                else -> {
                    drawCircle(color = Color(0xFFFFD54F), radius = 6f, center = Offset(psx + 12f, psy))
                }
            }
        }

        // --- 6. OPTIMIZED PARTICLES & ATMOSPHERIC EFFECTS RENDERING ---
        for (p in uiState.particles) {
            val px = p.x * tileSize - cameraX
            val py = p.y * tileSize - cameraY

            val margin = if (p.type == ParticleType.FOG) 60f else 20f
            if (px !in -margin..screenWidth + margin || py !in -margin..screenHeight + margin) continue

            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)

            when (p.type) {
                ParticleType.DEBRIS -> {
                    if (p.rotation != 0f) {
                        withTransform({
                            rotate(degrees = p.rotation, pivot = Offset(px, py))
                        }) {
                            drawRect(
                                color = p.color.copy(alpha = alpha),
                                topLeft = Offset(px - p.size / 2f, py - p.size / 2f),
                                size = Size(p.size, p.size)
                            )
                        }
                    } else {
                        drawRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(px - p.size / 2f, py - p.size / 2f),
                            size = Size(p.size, p.size)
                        )
                    }
                }
                ParticleType.RAIN -> {
                    drawLine(
                        color = p.color.copy(alpha = alpha * 0.85f),
                        start = Offset(px, py),
                        end = Offset(px - 2f, py + 10f),
                        strokeWidth = p.size
                    )
                }
                ParticleType.RAIN_SPLASH -> {
                    drawCircle(color = p.color.copy(alpha = alpha), radius = p.size, center = Offset(px, py))
                }
                ParticleType.SNOW -> {
                    drawCircle(color = Color.White.copy(alpha = alpha * 0.9f), radius = p.size, center = Offset(px, py))
                }
                ParticleType.FOG -> {
                    val fogAlpha = (alpha * 0.15f).coerceIn(0f, 0.18f)
                    drawCircle(
                        color = p.color.copy(alpha = fogAlpha),
                        radius = p.size,
                        center = Offset(px, py)
                    )
                }
                ParticleType.SPORE -> {
                    drawCircle(color = p.color.copy(alpha = alpha * 0.35f), radius = p.size * 2f, center = Offset(px, py))
                    drawCircle(color = Color.White.copy(alpha = alpha), radius = p.size * 0.8f, center = Offset(px, py))
                }
                ParticleType.EMBER -> {
                    drawCircle(color = Color(0xFFFF3D00).copy(alpha = alpha * 0.4f), radius = p.size * 1.8f, center = Offset(px, py))
                    drawCircle(color = p.color.copy(alpha = alpha), radius = p.size, center = Offset(px, py))
                }
                ParticleType.LIGHT_ORB -> {
                    drawCircle(color = p.color.copy(alpha = alpha * 0.5f), radius = p.size * 2f, center = Offset(px, py))
                    drawCircle(color = Color.White.copy(alpha = alpha), radius = p.size * 0.6f, center = Offset(px, py))
                }
                ParticleType.HEART -> {
                    drawCircle(color = p.color.copy(alpha = alpha * 0.5f), radius = p.size * 1.5f, center = Offset(px, py))
                    drawCircle(color = Color(0xFFFF4081).copy(alpha = alpha), radius = p.size * 0.8f, center = Offset(px - 2.5f, py - 2.5f))
                    drawCircle(color = Color(0xFFFF4081).copy(alpha = alpha), radius = p.size * 0.8f, center = Offset(px + 2.5f, py - 2.5f))
                }
            }
        }

        // Target Cursor
        val cursorX = uiState.selectedTileX * tileSize - cameraX
        val cursorY = uiState.selectedTileY * tileSize - cameraY
        drawRect(
            color = Color(0xFF00E5FF),
            topLeft = Offset(cursorX, cursorY),
            size = Size(tileSize, tileSize),
            style = Stroke(width = 2f)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMiningCrackOverlay(x: Float, y: Float, size: Float, ratio: Float) {
    val cX = x + size / 2f
    val cY = y + size / 2f
    val stroke = 2.5f
    val crackColor = Color(0xEE111111)

    // Stage 1 (>= 0.15): Primary central fractures
    if (ratio >= 0.15f) {
        drawLine(crackColor, Offset(cX - 6f, cY - 8f), Offset(cX + 8f, cY + 6f), strokeWidth = stroke)
        drawLine(crackColor, Offset(cX + 6f, cY - 6f), Offset(cX - 8f, cY + 8f), strokeWidth = stroke)
    }
    // Stage 2 (>= 0.45): Spreading side cracks
    if (ratio >= 0.45f) {
        drawLine(crackColor, Offset(cX - 6f, cY - 8f), Offset(x + 2f, y + 4f), strokeWidth = stroke)
        drawLine(crackColor, Offset(cX + 8f, cY + 6f), Offset(x + size - 3f, y + size - 4f), strokeWidth = stroke)
        drawLine(crackColor, Offset(cX - 8f, cY + 8f), Offset(x + 4f, y + size - 2f), strokeWidth = stroke)
    }
    // Stage 3 (>= 0.75): Heavy spiderweb fracture grid
    if (ratio >= 0.75f) {
        drawLine(crackColor, Offset(cX + 6f, cY - 6f), Offset(x + size - 2f, y + 3f), strokeWidth = stroke)
        drawLine(crackColor, Offset(x + 4f, y + size / 2f), Offset(x + size - 4f, y + size / 2f), strokeWidth = stroke)
        drawLine(crackColor, Offset(x + size / 2f, y + 4f), Offset(x + size / 2f, y + size - 4f), strokeWidth = stroke)
    }
}
