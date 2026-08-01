package com.example.engine

import com.example.data.model.TileType
import kotlin.math.abs
import kotlin.random.Random

class WorldEngine(val width: Int = 160, val height: Int = 90) {

    val grid = Array(width) { Array(height) { TileType.AIR } }
    val durabilityGrid = Array(width) { IntArray(height) }
    val lightGrid = Array(width) { IntArray(height) }
    val exploredGrid = Array(width) { BooleanArray(height) { false } }

    init {
        generateProceduralWorld(seed = 1337L)
    }

    fun generateProceduralWorld(seed: Long) {
        val rand = Random(seed)
        val surfaceLevel = 16

        for (x in 0 until width) {
            // Smooth surface elevation variation
            val elevationOffset = (sinWave(x.toDouble() * 0.08) * 3.2).toInt()
            val groundY = surfaceLevel + elevationOffset

            for (y in 0 until height) {
                val tile = when {
                    y < groundY -> TileType.AIR
                    y == groundY -> TileType.MOSS_DIRT
                    y in (groundY + 1)..(groundY + 10) -> {
                        if (rand.nextFloat() < 0.09f) TileType.IRON_ORE else TileType.DIRT
                    }
                    y in (groundY + 11)..60 -> {
                        val chance = rand.nextFloat()
                        when {
                            chance < 0.06f -> TileType.IRON_ORE
                            chance < 0.10f -> TileType.GOLD_ORE
                            chance < 0.15f -> TileType.RUNE_CRYSTAL
                            chance < 0.25f && rand.nextFloat() < 0.45f -> TileType.AIR // Cave pockets
                            else -> TileType.SHADOW_STONE
                        }
                    }
                    else -> { // Abyssal depth
                        val chance = rand.nextFloat()
                        when {
                            chance < 0.18f -> TileType.RUNE_CRYSTAL
                            chance < 0.40f -> TileType.OBSIDIAN
                            chance < 0.55f -> TileType.AIR // Deep caverns
                            else -> TileType.SHADOW_STONE
                        }
                    }
                }

                grid[x][y] = tile
                durabilityGrid[x][y] = tile.maxDurability
                // Surface tiles start exposed; underground starts hidden in fog
                exploredGrid[x][y] = y <= (groundY + 2)
            }
        }

        val spawnX = width / 2
        val spawnY = surfaceLevel - 1

        // Generate Trees on Surface with Well-Spaced Leaves & Uncluttered Canopy
        var x = 8
        while (x < width - 8) {
            if (abs(x - spawnX) > 5 && rand.nextFloat() < 0.65f) {
                var groundY = -1
                for (y in 0 until height) {
                    if (grid[x][y] == TileType.MOSS_DIRT) {
                        groundY = y
                        break
                    }
                }
                if (groundY > 7) {
                    val treeHeight = rand.nextInt(4, 6)
                    // Trunk (Dark Wood)
                    for (h in 1..treeHeight) {
                        grid[x][groundY - h] = TileType.DARK_WOOD
                        durabilityGrid[x][groundY - h] = TileType.DARK_WOOD.maxDurability
                        exploredGrid[x][groundY - h] = true
                    }
                    // Neat Leaf Canopy Cluster
                    val topY = groundY - treeHeight
                    for (lx in (x - 1)..(x + 1)) {
                        for (ly in (topY - 2)..(topY)) {
                            if (lx in 0 until width && ly in 0 until height) {
                                if (grid[lx][ly] == TileType.AIR) {
                                    grid[lx][ly] = TileType.LEAF
                                    durabilityGrid[lx][ly] = TileType.LEAF.maxDurability
                                    exploredGrid[lx][ly] = true
                                }
                            }
                        }
                    }
                }
                x += rand.nextInt(5, 9) // Jump 5 to 8 blocks to avoid clutter
            } else {
                // Scatter bushes or flowers
                var groundY = -1
                for (y in 0 until height) {
                    if (grid[x][y] == TileType.MOSS_DIRT) {
                        groundY = y
                        break
                    }
                }
                if (groundY > 2 && grid[x][groundY - 1] == TileType.AIR && rand.nextFloat() < 0.3f) {
                    val flora = if (rand.nextBoolean()) TileType.BUSH else TileType.FLOWER
                    grid[x][groundY - 1] = flora
                    durabilityGrid[x][groundY - 1] = flora.maxDurability
                    exploredGrid[x][groundY - 1] = true
                }
                x += 2
            }
        }

        // Add starter torches & chest at spawn
        grid[spawnX - 2][spawnY] = TileType.TORCH
        durabilityGrid[spawnX - 2][spawnY] = TileType.TORCH.maxDurability
        grid[spawnX + 2][spawnY] = TileType.TORCH
        durabilityGrid[spawnX + 2][spawnY] = TileType.TORCH.maxDurability
        grid[spawnX + 3][spawnY] = TileType.CHEST
        durabilityGrid[spawnX + 3][spawnY] = TileType.CHEST.maxDurability

        revealExploredArea(spawnX, spawnY, radius = 10)
        recalculateLighting(playerX = spawnX, playerY = spawnY)
    }

    fun revealExploredArea(px: Int, py: Int, radius: Int = 9) {
        val minX = (px - radius).coerceIn(0, width - 1)
        val maxX = (px + radius).coerceIn(0, width - 1)
        val minY = (py - radius).coerceIn(0, height - 1)
        val maxY = (py + radius).coerceIn(0, height - 1)

        val radiusSq = radius * radius
        for (x in minX..maxX) {
            for (y in minY..maxY) {
                val dx = x - px
                val dy = y - py
                if (dx * dx + dy * dy <= radiusSq) {
                    exploredGrid[x][y] = true
                }
            }
        }
    }

    private fun sinWave(x: Double): Double {
        return kotlin.math.sin(x)
    }

    fun recalculateLighting(playerX: Int, playerY: Int) {
        // Reset light grid
        for (x in 0 until width) {
            for (y in 0 until height) {
                lightGrid[x][y] = 0
            }
        }

        // Array of buckets for light propagation (levels 12 down to 1)
        val lightSources = Array(13) { mutableListOf<Pair<Int, Int>>() }

        // 1. Surface daylight: Sky (y < 12) receives full ambient sunlight
        for (x in 0 until width) {
            for (y in 0 until 12) {
                lightGrid[x][y] = 12
                lightSources[12].add(Pair(x, y))
            }
        }

        // 2. Player lantern aura
        val px = playerX.coerceIn(0, width - 1)
        val py = playerY.coerceIn(0, height - 1)
        val playerLightLevel = 11
        if (playerLightLevel > lightGrid[px][py]) {
            lightGrid[px][py] = playerLightLevel
            lightSources[playerLightLevel].add(Pair(px, py))
        }

        // 3. Torches and light emitting tiles (Rune crystals, etc.)
        for (x in 0 until width) {
            for (y in 0 until height) {
                val t = grid[x][y]
                if (t.lightLevel > 0) {
                    if (t.lightLevel > lightGrid[x][y]) {
                        lightGrid[x][y] = t.lightLevel
                        lightSources[t.lightLevel].add(Pair(x, y))
                    }
                }
            }
        }

        // 4. Propagate light using BFS with differential decay
        val dx = intArrayOf(1, -1, 0, 0)
        val dy = intArrayOf(0, 0, 1, -1)

        for (level in 12 downTo 2) {
            val currentBucket = lightSources[level]
            for (i in 0 until currentBucket.size) {
                val (cx, cy) = currentBucket[i]
                val currentLight = lightGrid[cx][cy]

                for (d in 0..3) {
                    val nx = cx + dx[d]
                    val ny = cy + dy[d]

                    if (nx in 0 until width && ny in 0 until height) {
                        val targetTile = grid[nx][ny]
                        // Air transmits light easily (-1). Solid blocks absorb light heavily (-4).
                        val decay = if (targetTile.isSolid) 4 else 1
                        val nextLight = (currentLight - decay).coerceAtLeast(0)

                        if (nextLight > lightGrid[nx][ny]) {
                            lightGrid[nx][ny] = nextLight
                            if (nextLight > 1) {
                                lightSources[nextLight].add(Pair(nx, ny))
                            }
                        }
                    }
                }
            }
        }
    }

    fun mineTile(x: Int, y: Int, power: Int): TileType? {
        if (x !in 0 until width || y !in 0 until height) return null
        val current = grid[x][y]
        if (current == TileType.AIR || current == TileType.OBSIDIAN) return null

        durabilityGrid[x][y] -= power
        if (durabilityGrid[x][y] <= 0) {
            grid[x][y] = TileType.AIR
            durabilityGrid[x][y] = 0
            return current
        }
        return null
    }

    fun placeTile(x: Int, y: Int, tile: TileType): Boolean {
        if (x !in 0 until width || y !in 0 until height) return false
        if (grid[x][y] != TileType.AIR && tile != TileType.TORCH) return false

        grid[x][y] = tile
        durabilityGrid[x][y] = tile.maxDurability
        return true
    }
}
