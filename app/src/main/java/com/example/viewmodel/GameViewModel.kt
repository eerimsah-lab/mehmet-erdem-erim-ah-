package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import com.example.data.model.CharacterClass
import com.example.data.model.CharacterCustomization
import com.example.data.model.Enemy
import com.example.data.model.EnemyType
import com.example.data.model.FloatingText
import com.example.data.model.InventorySlot
import com.example.data.model.ItemType
import com.example.data.model.Particle
import com.example.data.model.ParticleType
import com.example.data.model.Quest
import com.example.data.model.Season
import com.example.data.model.TileType
import com.example.data.model.TimeState
import com.example.engine.WorldEngine
import com.example.ui.game.Recipe
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class ControlMode { MINING, COMBAT, BUILDING }

data class GameUiState(
    val playerX: Float = 80f,
    val playerY: Float = 14f,
    val playerVx: Float = 0f,
    val playerVy: Float = 0f,
    val playerHp: Int = 100,
    val playerMaxHp: Int = 100,
    val playerStamina: Float = 100f,
    val playerMaxStamina: Float = 100f,
    val isSprinting: Boolean = false,
    val isStaminaCritical: Boolean = false,
    val isJumping: Boolean = false,
    val playerMana: Int = 50,
    val playerMaxMana: Int = 50,
    val isGrounded: Boolean = true,
    val isMiningProgress: Float = 0f,
    val selectedTileX: Int = 80,
    val selectedTileY: Int = 15,
    val activeHotbarIndex: Int = 0,
    val controlMode: ControlMode = ControlMode.MINING,
    val characterCustomization: CharacterCustomization = CharacterCustomization(),
    val timeState: TimeState = TimeState(hour = 9.0f, season = Season.SPRING, dayCount = 1),
    val hotbar: List<InventorySlot> = emptyList(),
    val inventory: List<InventorySlot> = emptyList(),
    val chestStorage: List<InventorySlot> = emptyList(),
    val isChestOpen: Boolean = false,
    val inventoryCategoryTab: Int = 0,
    val zoomScale: Float = 1.35f,
    val facingRight: Boolean = true,
    val armSwingAngle: Float = 0f,
    val enemies: List<Enemy> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val quests: List<Quest> = emptyList(),
    val isSoundEnabled: Boolean = true,
    val isAmbienceEnabled: Boolean = true,
    val activeBiomeName: String = "Yüzey Harabeleri",
    val currentStoryChapter: Int = 1,
    val storyChapterTitle: String = "Bölüm 1: Uyanış ve Sığınak",
    val storyChapterObjective: String = "Meşale yerleştir ve ahşap sığınak kur.",
    val storyObjectiveProgress: String = "0/3 Meşale",
    val storyBannerMessage: String? = "📜 BÖLÜM 1: Uyanış ve Sığınak — Gölge Diyarı'nda maceran başladı!",
    val isStoryCodexOpen: Boolean = false,
    val autoSaveText: String? = null
)

class GameViewModel : ViewModel() {

    val audioEngine = AudioEngine()
    val worldEngine = WorldEngine(width = 160, height = 90)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var autoSaveTickCount: Int = 0

    init {
        initializeInitialState()
        startLoop()
        audioEngine.startAmbience()
    }

    private fun initializeInitialState() {
        val initialHotbar = listOf(
            InventorySlot(ItemType.PICKAXE_IRON, 1),
            InventorySlot(ItemType.SWORD_IRON, 1),
            InventorySlot(ItemType.TORCH, 12),
            InventorySlot(ItemType.DIRT_BLOCK, 25),
            InventorySlot(ItemType.STONE_BLOCK, 20),
            InventorySlot(ItemType.HEALTH_POTION, 5)
        )

        val initialInventory = listOf(
            InventorySlot(ItemType.WOOD_BLOCK, 30),
            InventorySlot(ItemType.BONE, 5),
            InventorySlot(ItemType.IRON_ORE_ITEM, 15),
            InventorySlot(ItemType.VOID_BLADE, 1),
            InventorySlot(ItemType.HEALTH_POTION, 3),
            InventorySlot(ItemType.PICKAXE_WOOD, 1),
            InventorySlot(ItemType.DIRT_BLOCK, 64),
            InventorySlot(ItemType.STONE_BLOCK, 64),
            InventorySlot(ItemType.TORCH, 20),
            InventorySlot(ItemType.RUNE_STAFF, 1),
            InventorySlot(ItemType.WOOD_BLOCK, 40),
            InventorySlot(ItemType.HEALTH_POTION, 2)
        )

        val initialChestStorage = listOf(
            InventorySlot(ItemType.GOLD_ORE_ITEM, 8),
            InventorySlot(ItemType.RUNE_CRYSTAL, 12),
            InventorySlot(ItemType.BONE, 10),
            InventorySlot(ItemType.LEATHER, 6),
            InventorySlot(ItemType.HEALTH_POTION, 5),
            InventorySlot(ItemType.TORCH, 30)
        )

        val initialQuests = listOf(
            Quest("q1", "Karanlığın Eşiği", "3 meşale yerleştir ve maden alanı oluştur.", targetCount = 3, rewardItem = ItemType.HEALTH_POTION, rewardAmount = 2),
            Quest("q2", "Kristal Arayışı", "Derinliklerden 5 Rün Kristali çıkar.", targetCount = 5, rewardItem = ItemType.RUNE_CRYSTAL, rewardAmount = 10),
            Quest("q3", "Mahzen Canavarları", "Gölge Slime, Yarasa ve Avcıları yok et.", targetCount = 4, rewardItem = ItemType.VOID_BLADE, rewardAmount = 1)
        )

        val initialEnemies = listOf(
            Enemy("e1", "Gündüz Slime", EnemyType.DAY_SLIME, 72f, 14f, hp = 30, maxHp = 30, damage = 6, colorShade = Color(0xFF64DD17)),
            Enemy("e2", "Karanlık İblis Avcı", EnemyType.VOID_HUNTER, 92f, 14f, hp = 50, maxHp = 50, damage = 14, colorShade = Color(0xFFE040FB)),
            Enemy("e3", "Kristal Gece Yarasası", EnemyType.CRYSTAL_BAT, 65f, 24f, hp = 25, maxHp = 25, damage = 10, colorShade = Color(0xFF00E5FF)),
            Enemy("e4", "Şüpheli Sandık (Mimik)", EnemyType.MIMIC_CHEST, 79f, 14f, hp = 60, maxHp = 60, damage = 12, colorShade = Color(0xFF8D6E63)),
            Enemy("e5", "Çayır Tavuğu", EnemyType.CHICKEN, 75f, 14f, hp = 15, maxHp = 15, damage = 0, colorShade = Color(0xFFFFF176)),
            Enemy("e6", "Benekli İnek", EnemyType.COW, 85f, 14f, hp = 35, maxHp = 35, damage = 0, colorShade = Color(0xFFEEEEEE)),
            Enemy("e7", "Abissal Dev Golem", EnemyType.ABYSS_BOSS, 98f, 55f, hp = 220, maxHp = 220, damage = 28, colorShade = Color(0xFFFF3D00))
        )

        _uiState.value = _uiState.value.copy(
            hotbar = initialHotbar,
            inventory = initialInventory,
            chestStorage = initialChestStorage,
            quests = initialQuests,
            enemies = initialEnemies
        )
    }

    fun applyCharacterCustomization(customization: CharacterCustomization) {
        val baseHp = customization.characterClass.baseHp
        val baseMana = customization.characterClass.baseMana

        val startingItem = when (customization.characterClass) {
            CharacterClass.SHADOW_HUNTER -> ItemType.VOID_BLADE
            CharacterClass.RUNE_MAGE -> ItemType.RUNE_STAFF
            CharacterClass.CRYPT_WARDEN -> ItemType.PICKAXE_IRON
        }

        val updatedHotbar = _uiState.value.hotbar.toMutableList()
        updatedHotbar[1] = InventorySlot(startingItem, 1)

        _uiState.value = _uiState.value.copy(
            characterCustomization = customization,
            playerHp = baseHp,
            playerMaxHp = baseHp,
            playerMana = baseMana,
            playerMaxMana = baseMana,
            hotbar = updatedHotbar
        )
    }

    private fun startLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (isActive) {
                updatePhysicsAndEntities()
                delay(16) // ~60 FPS
            }
        }
    }

    private fun updatePhysicsAndEntities() {
        var state = _uiState.value

        // Stamina calculation & critical stamina checks
        var currentStamina = state.playerStamina
        var isCritical = state.isStaminaCritical
        val isTryingToSprint = state.isSprinting && (isMovingLeft || isMovingRight)

        // Can only sprint if stamina > 10% (10f) and not critical
        val isSprintingActive = if (isTryingToSprint && !isCritical && currentStamina > 10f) {
            currentStamina = (currentStamina - 0.55f).coerceAtLeast(0f)
            if (currentStamina <= 10f) {
                isCritical = true
                addFloatingText("⚡ Stamina Tükendi! (Kritik %10)", state.playerX, state.playerY - 1.2f, Color(0xFFFF5252))
            }
            true
        } else {
            // Recover stamina when not sprinting
            val regen = if (isMovingLeft || isMovingRight) 0.35f else 0.7f
            currentStamina = (currentStamina + regen).coerceAtMost(state.playerMaxStamina)
            if (isCritical && currentStamina >= 25f) {
                isCritical = false // Critical stamina removed once recovered above 25%
            }

            // Passive health regen when full stamina and standing still
            if (currentStamina >= state.playerMaxStamina && state.playerHp < state.playerMaxHp && Random.nextFloat() < 0.012f) {
                val restoredHp = (state.playerHp + 1).coerceAtMost(state.playerMaxHp)
                state = state.copy(playerHp = restoredHp)
            }
            false
        }

        // 1. Calculate desired horizontal velocity
        val targetSpeed = if (isSprintingActive) 0.30f else 0.18f
        var pvx = if (kotlin.math.abs(analogX) > 0.02f) {
            analogX * targetSpeed
        } else if (isMovingLeft) {
            -targetSpeed
        } else if (isMovingRight) {
            targetSpeed
        } else {
            val d = state.playerVx * 0.75f
            if (kotlin.math.abs(d) < 0.01f) 0f else d
        }

        val newFacingRight = when {
            analogX > 0.05f || isMovingRight -> true
            analogX < -0.05f || isMovingLeft -> false
            else -> state.facingRight
        }

        var px = state.playerX
        var py = state.playerY
        var pvy = state.playerVy + 0.035f // Gravity
        var grounded = false

        // 2. Horizontal Movement & Solid Wall Collision
        if (pvx != 0f) {
            val candidateX = px + pvx
            val checkX = (candidateX + if (pvx > 0) 0.35f else -0.35f).toInt().coerceIn(0, worldEngine.width - 1)
            val feetY = (py + 0.85f).toInt().coerceIn(0, worldEngine.height - 1)
            val waistY = (py + 0.1f).toInt().coerceIn(0, worldEngine.height - 1)
            val headY = (py - 0.5f).toInt().coerceIn(0, worldEngine.height - 1)

            val feetSolid = worldEngine.grid[checkX][feetY].isSolid
            val waistSolid = worldEngine.grid[checkX][waistY].isSolid
            val headSolid = worldEngine.grid[checkX][headY].isSolid

            if (feetSolid || waistSolid || headSolid) {
                // Check if it's a 1-block low bump (feet solid, but waist & head free)
                val stepAboveY = feetY - 1
                if (feetSolid && !waistSolid && !headSolid && stepAboveY in 0 until worldEngine.height && !worldEngine.grid[checkX][stepAboveY].isSolid) {
                    // Smooth 1-tile step-up over bump
                    py = stepAboveY.toFloat() - 0.85f
                    pvy = 0f
                    grounded = true
                    px = candidateX
                } else {
                    // Wall hit! Stop horizontal velocity to prevent clipping inside solid tile
                    pvx = 0f
                }
            } else {
                px = candidateX.coerceIn(1f, (worldEngine.width - 2).toFloat())
            }
        }

        // 3. Vertical Movement & Floor / Ceiling Collision
        py += pvy
        val currentTileX = px.toInt().coerceIn(0, worldEngine.width - 1)
        val currentFeetY = (py + 0.9f).toInt().coerceIn(0, worldEngine.height - 1)
        val currentHeadY = (py - 0.6f).toInt().coerceIn(0, worldEngine.height - 1)

        if (pvy > 0 && worldEngine.grid[currentTileX][currentFeetY].isSolid) {
            py = currentFeetY.toFloat() - 0.9f
            pvy = 0f
            grounded = true
        } else if (pvy < 0 && worldEngine.grid[currentTileX][currentHeadY].isSolid) {
            py = currentHeadY.toFloat() + 1.0f
            pvy = 0f
        }

        // Auto-save loop (Every 3600 frames = 60 seconds at ~60 FPS)
        autoSaveTickCount++
        if (autoSaveTickCount >= 3600) {
            autoSaveTickCount = 0
            triggerAutoSave(px, py)
        }

        // Reveal fog of exploration
        worldEngine.revealExploredArea(px.toInt(), py.toInt(), radius = 9)

        // --- TIME & SEASON ADVANCEMENT ---
        // 24 game hours = 24 real minutes (1 game hour = 60 real seconds = 3600 ticks at 60fps)
        var newHour = state.timeState.hour + 0.00027778f
        var newDay = state.timeState.dayCount
        var newSeason = state.timeState.season

        if (newHour >= 24.0f) {
            newHour -= 24.0f
            newDay += 1
            // Change season every 3 days
            val seasons = Season.values()
            newSeason = seasons[(newDay / 3) % seasons.size]
        }
        val updatedTimeState = state.timeState.copy(
            hour = newHour,
            dayCount = newDay,
            season = newSeason
        )

        // --- ADVANCED ATMOSPHERIC PARTICLE EMITTERS (THROTTLED FOR SMOOTH MOBILE PERFORMANCE) ---
        val currentParticles = state.particles.toMutableList()
        val MAX_ACTIVE_PARTICLES = 30

        // 1. Surface Weather (Rain / Snow)
        if (currentParticles.size < MAX_ACTIVE_PARTICLES && py < 28f && Random.nextFloat() < 0.08f) {
            val rx = px + (Random.nextFloat() * 24f - 12f)
            val ry = py - 12f + Random.nextFloat() * 2f
            if (newSeason == Season.WINTER) {
                currentParticles.add(
                    Particle(
                        x = rx, y = ry,
                        vx = -0.02f + (Random.nextFloat() - 0.5f) * 0.02f,
                        vy = Random.nextFloat() * 0.05f + 0.03f,
                        color = Color.White,
                        secondaryColor = Color(0xFFE0F7FA),
                        life = 1.0f, maxLife = 1.0f,
                        size = Random.nextFloat() * 2f + 1.5f,
                        type = ParticleType.SNOW,
                        vRot = Random.nextFloat() * 3f - 1.5f
                    )
                )
            } else {
                currentParticles.add(
                    Particle(
                        x = rx, y = ry,
                        vx = -0.04f,
                        vy = Random.nextFloat() * 0.2f + 0.3f,
                        color = Color(0xFF80D8FF),
                        secondaryColor = Color(0xFF00B0FF),
                        life = 1.0f, maxLife = 1.0f,
                        size = 1.6f,
                        type = ParticleType.RAIN
                    )
                )
            }
        }

        // 2. Drifting Atmospheric Fog
        val fogCount = currentParticles.count { it.type == ParticleType.FOG }
        if (fogCount < 3 && currentParticles.size < MAX_ACTIVE_PARTICLES && Random.nextFloat() < 0.02f) {
            val fx = px + (Random.nextFloat() * 28f - 14f)
            val fy = py + (Random.nextFloat() * 16f - 8f)
            val fogColor = when {
                py > 42f -> Color(0xFF4A148C)
                py > 22f -> Color(0xFF37474F)
                state.timeState.isNight -> Color(0xFF0D47A1)
                else -> Color(0xFF78909C)
            }
            currentParticles.add(
                Particle(
                    x = fx, y = fy,
                    vx = (Random.nextFloat() - 0.5f) * 0.015f,
                    vy = (Random.nextFloat() - 0.5f) * 0.01f,
                    color = fogColor,
                    life = 1.0f, maxLife = 1.0f,
                    size = Random.nextFloat() * 12f + 14f,
                    type = ParticleType.FOG
                )
            )
        }

        // 3. Bioluminescent Cave Spores
        if (currentParticles.size < MAX_ACTIVE_PARTICLES && py > 18f && Random.nextFloat() < 0.03f) {
            val sx = px + (Random.nextFloat() * 20f - 10f)
            val sy = py + (Random.nextFloat() * 16f - 8f)
            val sporeColor = listOf(
                Color(0xFF80DEEA),
                Color(0xFFEA80FC),
                Color(0xFFFFD54F)
            ).random()
            currentParticles.add(
                Particle(
                    x = sx, y = sy,
                    vx = (Random.nextFloat() - 0.5f) * 0.01f,
                    vy = (Random.nextFloat() - 0.5f) * 0.01f,
                    color = sporeColor,
                    life = 1.0f, maxLife = 1.0f,
                    size = Random.nextFloat() * 2f + 1f,
                    type = ParticleType.SPORE
                )
            )
        }

        // 4. Light Source Embers (near player lantern & torches)
        if (currentParticles.size < MAX_ACTIVE_PARTICLES && Random.nextFloat() < 0.04f) {
            val ex = px + (Random.nextFloat() * 1.0f - 0.5f)
            val ey = py - 0.4f + (Random.nextFloat() * 0.4f)
            currentParticles.add(
                Particle(
                    x = ex, y = ey,
                    vx = (Random.nextFloat() - 0.5f) * 0.02f,
                    vy = -Random.nextFloat() * 0.03f - 0.015f,
                    color = Color(0xFFFFD54F),
                    secondaryColor = Color(0xFFFF3D00),
                    life = 1.0f, maxLife = 1.0f,
                    size = Random.nextFloat() * 2f + 1f,
                    type = ParticleType.EMBER
                )
            )
        }

        // Biome name calculation
        val currentDepth = py.toInt()
        val biome = when {
            currentDepth < 14 -> "Yüzey Harabeleri (${newSeason.displayName})"
            currentDepth < 28 -> "Kök ve Mahzen Katı"
            currentDepth < 45 -> "Kristal Derinlikler"
            else -> "Abissal Çekirdek"
        }

        // --- COMPREHENSIVE PHYSICS SIMULATION & COLLISION UPDATES ---
        val spawnedSplashes = mutableListOf<Particle>()
        val updatedParticles = currentParticles.mapNotNull { p ->
            p.x += p.vx
            p.y += p.vy
            p.vy += p.gravity
            p.rotation += p.vRot

            when (p.type) {
                ParticleType.RAIN -> {
                    val tileX = p.x.toInt().coerceIn(0, worldEngine.width - 1)
                    val tileY = p.y.toInt().coerceIn(0, worldEngine.height - 1)
                    if (worldEngine.grid[tileX][tileY].isSolid) {
                        // Rain splash burst
                        repeat(3) {
                            spawnedSplashes.add(
                                Particle(
                                    x = p.x, y = p.y - 0.2f,
                                    vx = (Random.nextFloat() - 0.5f) * 0.12f,
                                    vy = -Random.nextFloat() * 0.08f - 0.03f,
                                    color = Color(0xFF80D8FF),
                                    life = 1.0f, maxLife = 1.0f,
                                    size = Random.nextFloat() * 2f + 1f,
                                    type = ParticleType.RAIN_SPLASH,
                                    gravity = 0.01f
                                )
                            )
                        }
                        return@mapNotNull null // Rain drop dissipates
                    }
                    p.life -= 0.03f
                }
                ParticleType.RAIN_SPLASH -> {
                    p.life -= 0.12f
                }
                ParticleType.SNOW -> {
                    p.vx += (sin((p.y * 2f).toDouble()).toFloat()) * 0.002f
                    p.life -= 0.01f
                }
                ParticleType.FOG -> {
                    p.size = (p.size * 1.008f).coerceAtMost(48f)
                    p.life -= 0.008f
                }
                ParticleType.SPORE -> {
                    p.vx += (sin((p.y * 3f + p.x).toDouble()).toFloat()) * 0.0015f
                    p.life -= 0.012f
                }
                ParticleType.EMBER, ParticleType.LIGHT_ORB, ParticleType.HEART -> {
                    p.life -= 0.025f
                }
                ParticleType.DEBRIS -> {
                    if (p.bounce) {
                        val tileX = p.x.toInt().coerceIn(0, worldEngine.width - 1)
                        val tileY = p.y.toInt().coerceIn(0, worldEngine.height - 1)
                        if (worldEngine.grid[tileX][tileY].isSolid) {
                            p.vy = -p.vy * 0.42f
                            p.vx *= 0.65f
                            p.y -= 0.15f
                        }
                    }
                    p.life -= 0.022f
                }
            }

            if (p.life > 0) p else null
        } + spawnedSplashes

        // Floating text updates
        val updatedTexts = state.floatingTexts.mapNotNull {
            it.y -= 0.02f
            it.life -= 0.025f
            if (it.life > 0) it else null
        }

        // --- ENEMY AI BEHAVIORS ---
        val updatedEnemies = state.enemies.map { enemy ->
            var ex = enemy.x + enemy.vx
            var ey = enemy.y + enemy.vy
            var evy = enemy.vy + (if (enemy.enemyType == EnemyType.CRYSTAL_BAT) 0f else 0.03f) // Bats fly!

            val dx = px - ex
            val dy = py - ey
            val distToPlayer = sqrt(dx * dx + dy * dy)

            var evx = enemy.vx * 0.9f

            when (enemy.enemyType) {
                EnemyType.DAY_SLIME -> {
                    if (abs(dx) < 10f) {
                        evx = if (dx > 0) 0.035f else -0.035f
                    }
                    val exTile = ex.toInt().coerceIn(0, worldEngine.width - 1)
                    val eyTile = (ey + 0.8f).toInt().coerceIn(0, worldEngine.height - 1)
                    if (worldEngine.grid[exTile][eyTile].isSolid) {
                        ey = eyTile.toFloat() - 0.8f
                        evy = 0f
                        if (abs(dx) < 8f && Random.nextFloat() < 0.04f) {
                            evy = -0.32f
                        }
                    }
                }
                EnemyType.NIGHT_DEMON, EnemyType.VOID_HUNTER -> {
                    if (abs(dx) < 14f) {
                        evx = if (dx > 0) 0.08f else -0.08f
                    }
                    val exTile = ex.toInt().coerceIn(0, worldEngine.width - 1)
                    val eyTile = (ey + 0.8f).toInt().coerceIn(0, worldEngine.height - 1)
                    if (worldEngine.grid[exTile][eyTile].isSolid) {
                        ey = eyTile.toFloat() - 0.8f
                        evy = 0f
                        if (abs(dx) < 6f && Random.nextFloat() < 0.05f) {
                            evy = -0.36f
                        }
                    }
                }
                EnemyType.WILD_BOAR -> {
                    if (abs(dx) < 8f) {
                        evx = if (dx > 0) 0.05f else -0.05f
                    }
                    val exTile = ex.toInt().coerceIn(0, worldEngine.width - 1)
                    val eyTile = (ey + 0.8f).toInt().coerceIn(0, worldEngine.height - 1)
                    if (worldEngine.grid[exTile][eyTile].isSolid) {
                        ey = eyTile.toFloat() - 0.8f
                        evy = 0f
                    }
                }
                EnemyType.CRYSTAL_BAT -> {
                    if (distToPlayer < 14f) {
                        evx = if (dx > 0) 0.045f else -0.045f
                        evy = (if (dy > 0) 0.03f else -0.03f) + sin(ex * 0.5f) * 0.02f
                    }
                }
                EnemyType.MIMIC_CHEST -> {
                    if (enemy.isAggressive && distToPlayer < 10f) {
                        evx = if (dx > 0) 0.055f else -0.055f
                        val exTile = ex.toInt().coerceIn(0, worldEngine.width - 1)
                        val eyTile = (ey + 0.8f).toInt().coerceIn(0, worldEngine.height - 1)
                        if (worldEngine.grid[exTile][eyTile].isSolid) {
                            ey = eyTile.toFloat() - 0.8f
                            evy = 0f
                        }
                    }
                }
                EnemyType.CHICKEN, EnemyType.COW, EnemyType.SHEEP, EnemyType.WILD_BOAR -> {
                    if (enemy.isTamed) {
                        // Tamed animal follows player peacefully
                        if (distToPlayer in 2.5f..12f) {
                            evx = if (dx > 0) 0.038f else -0.038f
                        } else {
                            evx = 0f
                        }
                    } else {
                        if (distToPlayer < 5f) {
                            evx = if (dx > 0) -0.04f else 0.04f
                        } else if (Random.nextFloat() < 0.02f) {
                            evx = (Random.nextFloat() - 0.5f) * 0.03f
                        }
                    }
                    val exTile = ex.toInt().coerceIn(0, worldEngine.width - 1)
                    val eyTile = (ey + 0.8f).toInt().coerceIn(0, worldEngine.height - 1)
                    if (worldEngine.grid[exTile][eyTile].isSolid) {
                        ey = eyTile.toFloat() - 0.8f
                        evy = 0f
                    }
                }
                EnemyType.ABYSS_BOSS -> {
                    if (abs(dx) < 16f) {
                        evx = if (dx > 0) 0.025f else -0.025f
                    }
                    val exTile = ex.toInt().coerceIn(0, worldEngine.width - 1)
                    val eyTile = (ey + 1.2f).toInt().coerceIn(0, worldEngine.height - 1)
                    if (worldEngine.grid[exTile][eyTile].isSolid) {
                        ey = eyTile.toFloat() - 1.2f
                        evy = 0f
                    }
                }
            }

            enemy.hitTimer = (enemy.hitTimer - 1).coerceAtLeast(0)
            enemy.copy(x = ex, y = ey, vx = evx, vy = evy)
        }

        // Recalculate lighting around player
        worldEngine.recalculateLighting(px.toInt(), py.toInt())

        _uiState.value = state.copy(
            playerX = px,
            playerY = py,
            playerVx = pvx,
            playerVy = pvy,
            playerStamina = currentStamina,
            isSprinting = isSprintingActive,
            isStaminaCritical = isCritical,
            facingRight = newFacingRight,
            isGrounded = grounded,
            timeState = updatedTimeState,
            enemies = updatedEnemies,
            particles = updatedParticles,
            floatingTexts = updatedTexts,
            activeBiomeName = biome
        )
    }

    fun swapSlots(fromIndex: Int, isFromHotbar: Boolean, toIndex: Int, isToHotbar: Boolean) {
        val state = _uiState.value
        val hotbar = state.hotbar.toMutableList()
        val inventory = state.inventory.toMutableList()

        val itemFrom = if (isFromHotbar) hotbar.getOrNull(fromIndex) else inventory.getOrNull(fromIndex)
        val itemTo = if (isToHotbar) hotbar.getOrNull(toIndex) else inventory.getOrNull(toIndex)

        if (itemFrom != null && itemTo != null) {
            if (isFromHotbar) hotbar[fromIndex] = itemTo else inventory[fromIndex] = itemTo
            if (isToHotbar) hotbar[toIndex] = itemFrom else inventory[toIndex] = itemFrom

            _uiState.value = state.copy(hotbar = hotbar, inventory = inventory)
            audioEngine.playItemCollect()
        }
    }

    fun usePotion() {
        val state = _uiState.value
        val activeSlot = state.hotbar.getOrNull(state.activeHotbarIndex) ?: return
        if (activeSlot.count > 0) {
            val updatedHotbar = state.hotbar.toMutableList()
            val newCount = activeSlot.count - 1

            if (activeSlot.item == ItemType.HEALTH_POTION) {
                val restoredHp = (state.playerHp + 40).coerceAtMost(state.playerMaxHp)
                val restoredStamina = (state.playerStamina + 50f).coerceAtMost(state.playerMaxStamina)
                updatedHotbar[state.activeHotbarIndex] = activeSlot.copy(count = newCount)

                _uiState.value = state.copy(
                    playerHp = restoredHp,
                    playerStamina = restoredStamina,
                    isStaminaCritical = false,
                    hotbar = updatedHotbar
                )
                audioEngine.playTorchIgnite()
                addFloatingText("+40 Can ❤️ +50 Enerji ⚡", state.playerX, state.playerY - 1f, Color(0xFF00E676))
                spawnParticles(state.playerX, state.playerY, Color(0xFF00E676), 12)
            } else if (activeSlot.item == ItemType.RAW_MEAT) {
                val restoredHp = (state.playerHp + 25).coerceAtMost(state.playerMaxHp)
                val restoredStamina = (state.playerStamina + 60f).coerceAtMost(state.playerMaxStamina)
                updatedHotbar[state.activeHotbarIndex] = activeSlot.copy(count = newCount)

                _uiState.value = state.copy(
                    playerHp = restoredHp,
                    playerStamina = restoredStamina,
                    isStaminaCritical = false,
                    hotbar = updatedHotbar
                )
                audioEngine.playTorchIgnite()
                addFloatingText("+25 Can 🥩 +60 Enerji ⚡", state.playerX, state.playerY - 1f, Color(0xFFFF8A80))
                spawnParticles(state.playerX, state.playerY, Color(0xFFFF8A80), 8)
            }
        }
    }

    private var isMovingLeft = false
    private var isMovingRight = false
    private var analogX: Float = 0f
    private var isSprintButtonHeld = false
    private var lastLeftTapTime: Long = 0L
    private var lastRightTapTime: Long = 0L

    fun setAnalogX(x: Float) {
        analogX = x.coerceIn(-1f, 1f)
        val absX = kotlin.math.abs(analogX)
        val state = _uiState.value

        if (absX > 0.05f) {
            isMovingLeft = analogX < 0f
            isMovingRight = analogX > 0f

            // Auto-sprint if analog pushed past 78% threshold
            if (absX >= 0.78f && !state.isStaminaCritical && state.playerStamina > 10f) {
                if (!state.isSprinting) {
                    _uiState.value = state.copy(isSprinting = true)
                }
            } else if (!isSprintButtonHeld && state.isSprinting && absX < 0.78f) {
                _uiState.value = state.copy(isSprinting = false)
            }
        } else {
            isMovingLeft = false
            isMovingRight = false
            if (!isSprintButtonHeld && state.isSprinting) {
                _uiState.value = state.copy(isSprinting = false)
            }
        }
    }

    fun startSprint() {
        isSprintButtonHeld = true
        val state = _uiState.value
        if (!state.isStaminaCritical && state.playerStamina > 10f) {
            _uiState.value = state.copy(isSprinting = true)
            addFloatingText("🏃 KOŞMA AKTİF", state.playerX, state.playerY - 1f, Color(0xFFFFD54F))
        } else {
            addFloatingText("⚡ Yorgunsun! (Stamina < %10)", state.playerX, state.playerY - 1f, Color(0xFFFF5252))
        }
    }

    fun stopSprint() {
        isSprintButtonHeld = false
        val state = _uiState.value
        if (kotlin.math.abs(analogX) < 0.78f) {
            _uiState.value = state.copy(isSprinting = false)
        }
    }

    fun toggleSprint() {
        val state = _uiState.value
        if (state.isSprinting) {
            stopSprint()
        } else {
            startSprint()
        }
    }

    fun startMoveLeft() {
        val now = System.currentTimeMillis()
        val state = _uiState.value
        // Double-tap left detection for running
        if (now - lastLeftTapTime < 320L && !state.isStaminaCritical && state.playerStamina > 10f) {
            _uiState.value = state.copy(isSprinting = true)
            addFloatingText("🏃 KOŞMA AKTİF", state.playerX, state.playerY - 1f, Color(0xFFFFD54F))
        }
        lastLeftTapTime = now
        isMovingLeft = true
        isMovingRight = false
    }

    fun stopMoveLeft() {
        isMovingLeft = false
        if (!isMovingRight) {
            _uiState.value = _uiState.value.copy(isSprinting = false)
        }
    }

    fun startMoveRight() {
        val now = System.currentTimeMillis()
        val state = _uiState.value
        // Double-tap right detection for running
        if (now - lastRightTapTime < 320L && !state.isStaminaCritical && state.playerStamina > 10f) {
            _uiState.value = state.copy(isSprinting = true)
            addFloatingText("🏃 KOŞMA AKTİF", state.playerX, state.playerY - 1f, Color(0xFFFFD54F))
        }
        lastRightTapTime = now
        isMovingRight = true
        isMovingLeft = false
    }

    fun stopMoveRight() {
        isMovingRight = false
        if (!isMovingLeft) {
            _uiState.value = _uiState.value.copy(isSprinting = false)
        }
    }

    fun moveLeft() {
        val curr = _uiState.value
        _uiState.value = curr.copy(playerVx = if (curr.isSprinting) -0.28f else -0.18f)
    }

    fun moveRight() {
        val curr = _uiState.value
        _uiState.value = curr.copy(playerVx = if (curr.isSprinting) 0.28f else 0.18f)
    }

    fun jump() {
        val curr = _uiState.value
        if (curr.isGrounded) {
            // Balanced jump impulse -0.36f (down from -0.52f to prevent jumping too high!)
            _uiState.value = curr.copy(playerVy = -0.36f, isGrounded = false, isJumping = true)
            audioEngine.playJumpSwoosh()
            spawnParticles(curr.playerX, curr.playerY + 0.8f, Color.Gray, 5)
        }
    }

    fun releaseJump() {
        val curr = _uiState.value
        if (curr.isJumping) {
            // Cut jump velocity short if released early for short hop mechanic
            val newVy = if (curr.playerVy < -0.15f) -0.15f else curr.playerVy
            _uiState.value = curr.copy(playerVy = newVy, isJumping = false)
        }
    }

    fun setControlMode(mode: ControlMode) {
        _uiState.value = _uiState.value.copy(controlMode = mode)
    }

    fun selectHotbarSlot(index: Int) {
        _uiState.value = _uiState.value.copy(activeHotbarIndex = index)
    }

    fun zoomIn() {
        val curr = _uiState.value.zoomScale
        _uiState.value = _uiState.value.copy(zoomScale = (curr + 0.15f).coerceAtMost(2.2f))
    }

    fun zoomOut() {
        val curr = _uiState.value.zoomScale
        _uiState.value = _uiState.value.copy(zoomScale = (curr - 0.15f).coerceAtLeast(0.85f))
    }

    fun toggleChestOpen() {
        _uiState.value = _uiState.value.copy(isChestOpen = !_uiState.value.isChestOpen)
    }

    fun setInventoryCategoryTab(tab: Int) {
        _uiState.value = _uiState.value.copy(inventoryCategoryTab = tab)
    }

    fun performTileAction(targetX: Int, targetY: Int) {
        val state = _uiState.value
        val activeSlot = state.hotbar.getOrNull(state.activeHotbarIndex)
        val activeItem = activeSlot?.item ?: return

        // Distance check
        val dist = sqrt((targetX - state.playerX) * (targetX - state.playerX) + (targetY - state.playerY) * (targetY - state.playerY))
        if (dist > 8.0f) return // Reach limit

        // 1. Taming Check: Feeding animals with Bone, Raw Meat, or Feathers
        if (activeItem == ItemType.BONE || activeItem == ItemType.RAW_MEAT || activeItem == ItemType.FEATHER) {
            val nearbyAnimal = state.enemies.firstOrNull { enemy ->
                enemy.enemyType.isAnimal && !enemy.isTamed &&
                abs(enemy.x - targetX) < 2.5f && abs(enemy.y - targetY) < 2.5f
            }
            if (nearbyAnimal != null) {
                // Tame animal
                val updatedEnemies = state.enemies.map {
                    if (it.id == nearbyAnimal.id) it.copy(isTamed = true, isAggressive = false) else it
                }
                // Consume 1 item
                val newCount = activeSlot.count - 1
                val updatedHotbar = state.hotbar.toMutableList()
                if (newCount <= 0) {
                    updatedHotbar[state.activeHotbarIndex] = InventorySlot(ItemType.DIRT_BLOCK, 0)
                } else {
                    updatedHotbar[state.activeHotbarIndex] = activeSlot.copy(count = newCount)
                }

                _uiState.value = state.copy(enemies = updatedEnemies, hotbar = updatedHotbar)
                when (nearbyAnimal.enemyType) {
                    EnemyType.CHICKEN -> audioEngine.playAnimalChicken()
                    EnemyType.COW -> audioEngine.playAnimalCow()
                    EnemyType.WILD_BOAR -> audioEngine.playAnimalBoar()
                    else -> audioEngine.playAnimalSheep()
                }
                addFloatingText("❤️ Evcilleştirildi!", nearbyAnimal.x, nearbyAnimal.y - 1.2f, Color(0xFFF8BBD0))
                spawnHeartParticles(nearbyAnimal.x, nearbyAnimal.y, count = 12)
                checkStoryProgress()
                return
            }
        }

        // 2. Chest interaction check
        if (worldEngine.grid[targetX][targetY] == TileType.CHEST) {
            audioEngine.playItemCollect()
            _uiState.value = state.copy(isChestOpen = true)
            return
        }

        if (state.controlMode == ControlMode.MINING || activeItem.category == "Alet") {
            val power = activeItem.miningPower.coerceAtLeast(1)
            val destroyedTile = worldEngine.mineTile(targetX, targetY, power)
            if (destroyedTile != null) {
                audioEngine.playMineClink()
                spawnBlockDestructionDebris(targetX + 0.5f, targetY + 0.5f, destroyedTile, count = 16)
                addFloatingText("+1 ${destroyedTile.title}", targetX + 0.5f, targetY.toFloat(), Color(0xFFFFD54F))

                // Add mined item to inventory
                val droppedItem = when (destroyedTile) {
                    TileType.DIRT, TileType.MOSS_DIRT -> ItemType.DIRT_BLOCK
                    TileType.SHADOW_STONE -> ItemType.STONE_BLOCK
                    TileType.DARK_WOOD -> ItemType.WOOD_BLOCK
                    TileType.TORCH -> ItemType.TORCH
                    TileType.RUNE_CRYSTAL -> ItemType.RUNE_CRYSTAL
                    TileType.IRON_ORE -> ItemType.IRON_ORE_ITEM
                    else -> null
                }
                if (droppedItem != null) {
                    addItemToInventory(droppedItem, 1)
                    audioEngine.playItemCollect()
                }

                // Quest progress update
                if (destroyedTile == TileType.RUNE_CRYSTAL) {
                    updateQuestProgress("q2", 1)
                }
            } else {
                audioEngine.playMineClink()
                val targetTile = worldEngine.grid[targetX][targetY]
                if (targetTile != TileType.AIR) {
                    spawnBlockDestructionDebris(targetX + 0.5f, targetY + 0.5f, targetTile, count = 6)
                }
            }
        } else if (state.controlMode == ControlMode.BUILDING || activeItem.placeTile != null) {
            val tileToPlace = activeItem.placeTile ?: return
            val currentSlot = state.hotbar[state.activeHotbarIndex]
            if (currentSlot.count > 0) {
                val success = worldEngine.placeTile(targetX, targetY, tileToPlace)
                if (success) {
                    if (tileToPlace == TileType.TORCH) {
                        audioEngine.playTorchIgnite()
                        updateQuestProgress("q1", 1)
                    } else {
                        audioEngine.playBlockPlace()
                    }
                    spawnBlockDestructionDebris(targetX + 0.5f, targetY + 0.5f, tileToPlace, count = 8)
                    checkStoryProgress()

                    // Consume block item
                    val newCount = currentSlot.count - 1
                    val newHotbar = state.hotbar.toMutableList()
                    if (newCount <= 0) {
                        newHotbar[state.activeHotbarIndex] = InventorySlot(ItemType.DIRT_BLOCK, 0)
                    } else {
                        newHotbar[state.activeHotbarIndex] = currentSlot.copy(count = newCount)
                    }
                    _uiState.value = state.copy(hotbar = newHotbar)
                }
            }
        }
    }

    fun attackEnemies() {
        val state = _uiState.value
        val activeItem = state.hotbar.getOrNull(state.activeHotbarIndex)?.item ?: return
        val weaponDamage = activeItem.damage.coerceAtLeast(10)

        audioEngine.playSwordSlash()
        spawnParticles(state.playerX + 0.8f, state.playerY + 0.3f, Color(0xFFE040FB), 10)

        var playerDamageTaken = 0

        val updatedEnemies = state.enemies.map { enemy ->
            val dist = sqrt((enemy.x - state.playerX) * (enemy.x - state.playerX) + (enemy.y - state.playerY) * (enemy.y - state.playerY))
            if (dist < 3.2f) {
                // --- MIMIC DISGUISE LOGIC ---
                if (enemy.enemyType == EnemyType.MIMIC_CHEST && enemy.mimicHitCount < 2) {
                    val nextHit = enemy.mimicHitCount + 1
                    if (nextHit == 1) {
                        audioEngine.playMineClink()
                        spawnParticles(enemy.x, enemy.y, Color(0xFF8D6E63), 10)
                        addFloatingText("TIN! 📦 (Sandık sesi geldi... 2. vuruşa dikkat!)", enemy.x, enemy.y - 0.8f, Color(0xFFFFD54F))
                        enemy.copy(mimicHitCount = 1)
                    } else {
                        // 2nd Hit: MIMIC AWAKENS & EXPLODES WITH MILD DAMAGE
                        audioEngine.playHitImpact()
                        spawnParticles(enemy.x, enemy.y, Color.Red, 20)
                        addFloatingText("💥 PATLAMA! MİMİK UYANDI!", enemy.x, enemy.y - 0.8f, Color(0xFFFF1744))
                        playerDamageTaken += 12 // Mild explosion damage
                        enemy.copy(mimicHitCount = 2, isAggressive = true, hp = enemy.hp - weaponDamage, hitTimer = 10)
                    }
                } else {
                    // Standard damage logic
                    audioEngine.playHitImpact()
                    val newHp = enemy.hp - weaponDamage
                    addFloatingText("-$weaponDamage", enemy.x, enemy.y - 0.5f, Color(0xFFFF1744))
                    spawnParticles(enemy.x, enemy.y, Color.Red, 8)

                    if (newHp <= 0) {
                        addFloatingText("Yok Edildi!", enemy.x, enemy.y, Color(0xFF00E676))
                        updateQuestProgress("q3", 1)

                        // --- LOOT DROPS BY ENEMY TYPE ---
                        when (enemy.enemyType) {
                            EnemyType.CHICKEN -> {
                                addItemToInventory(ItemType.RAW_MEAT, 1)
                                if (Random.nextBoolean()) addItemToInventory(ItemType.FEATHER, 1) else addItemToInventory(ItemType.BONE, 1)
                                addFloatingText("+1 Taze Et 🥩", enemy.x, enemy.y - 1.2f, Color(0xFFFFCC80))
                            }
                            EnemyType.COW, EnemyType.SHEEP -> {
                                addItemToInventory(ItemType.RAW_MEAT, 2)
                                addItemToInventory(ItemType.LEATHER, 1)
                                addFloatingText("+2 Taze Et 🥩 +1 Deri 📜", enemy.x, enemy.y - 1.2f, Color(0xFFFFCC80))
                            }
                            EnemyType.NIGHT_DEMON, EnemyType.VOID_HUNTER -> {
                                addItemToInventory(ItemType.SHADOW_ESSENCE, 2)
                                addItemToInventory(ItemType.BONE, 2)
                                addItemToInventory(ItemType.RUNE_CRYSTAL, 1)
                                addFloatingText("+2 Kemik 🦴 +2 Gölge Özü 🔮", enemy.x, enemy.y - 1.2f, Color(0xFFB388FF))
                            }
                            EnemyType.MIMIC_CHEST -> {
                                addItemToInventory(ItemType.MIMIC_GEM, 1)
                                addItemToInventory(ItemType.BONE, 2)
                                addItemToInventory(ItemType.IRON_ORE_ITEM, 3)
                                addItemToInventory(ItemType.HEALTH_POTION, 1)
                                addFloatingText("💎 Efsanevi Mücevher! +2 Kemik", enemy.x, enemy.y - 1.2f, Color(0xFF00E5FF))
                            }
                            EnemyType.DAY_SLIME -> {
                                addItemToInventory(ItemType.HEALTH_POTION, 1)
                                addItemToInventory(ItemType.BONE, 1)
                                addFloatingText("+1 Can İksiri 🧪 +1 Kemik 🦴", enemy.x, enemy.y - 1.2f, Color(0xFF00E676))
                            }
                            else -> {
                                addItemToInventory(ItemType.RAW_MEAT, 1)
                            }
                        }
                        null
                    } else {
                        enemy.copy(hp = newHp, hitTimer = 10, vx = if (enemy.x > state.playerX) 0.3f else -0.3f, vy = -0.2f)
                    }
                }
            } else {
                enemy
            }
        }.filterNotNull()

        val finalHp = (state.playerHp - playerDamageTaken).coerceAtLeast(1)
        _uiState.value = state.copy(enemies = updatedEnemies, playerHp = finalHp)
    }

    fun craftRecipe(recipe: Recipe) {
        val state = _uiState.value
        // Verify player has all ingredients in required amounts
        val canCraft = recipe.ingredients.all { ing ->
            val totalOwned = state.hotbar.filter { it.item == ing.item }.sumOf { it.count }
            totalOwned >= ing.amount
        }

        if (canCraft) {
            val updatedHotbar = state.hotbar.map { it.copy() }.toMutableList()

            for (ing in recipe.ingredients) {
                var remaining = ing.amount
                for (i in updatedHotbar.indices) {
                    if (updatedHotbar[i].item == ing.item && updatedHotbar[i].count > 0) {
                        val deduct = remaining.coerceAtMost(updatedHotbar[i].count)
                        updatedHotbar[i] = updatedHotbar[i].copy(count = updatedHotbar[i].count - deduct)
                        remaining -= deduct
                        if (remaining <= 0) break
                    }
                }
            }

            _uiState.value = state.copy(hotbar = updatedHotbar)
            addItemToInventory(recipe.output, recipe.outputAmount)
            audioEngine.playItemCollect()
            addFloatingText("⚡ Dövüldü: ${recipe.outputAmount}x ${recipe.output.displayName}", state.playerX, state.playerY - 1.2f, Color(0xFFFFD54F))
            spawnParticles(state.playerX, state.playerY, Color(0xFFFFD54F), 20)
        } else {
            addFloatingText("Yetersiz Malzeme!", state.playerX, state.playerY - 1.2f, Color(0xFFFF5252))
        }
    }

    private fun addItemToInventory(item: ItemType, amount: Int) {
        val state = _uiState.value
        val hotbar = state.hotbar.toMutableList()

        val existingIndex = hotbar.indexOfFirst { it.item == item }
        if (existingIndex != -1) {
            val existing = hotbar[existingIndex]
            hotbar[existingIndex] = existing.copy(count = existing.count + amount)
        } else {
            val emptyIndex = hotbar.indexOfFirst { it.count <= 0 }
            if (emptyIndex != -1) {
                hotbar[emptyIndex] = InventorySlot(item, amount)
            }
        }
        _uiState.value = state.copy(hotbar = hotbar)
    }

    private fun updateQuestProgress(questId: String, addCount: Int) {
        val updatedQuests = _uiState.value.quests.map { q ->
            if (q.id == questId && !q.isCompleted) {
                val newCount = q.currentCount + addCount
                val completed = newCount >= q.targetCount
                if (completed) {
                    addItemToInventory(q.rewardItem, q.rewardAmount)
                    addFloatingText("Görev Tamamlandı! +${q.rewardAmount} ${q.rewardItem.displayName}", _uiState.value.playerX, _uiState.value.playerY - 1.5f, Color(0xFFFFD700))
                }
                q.copy(currentCount = newCount, isCompleted = completed)
            } else {
                q
            }
        }
        _uiState.value = _uiState.value.copy(quests = updatedQuests)
    }

    fun spawnBlockDestructionDebris(x: Float, y: Float, tileType: TileType, count: Int = 6) {
        val (secColor, pType) = when (tileType) {
            TileType.IRON_ORE -> Color.White to ParticleType.DEBRIS
            TileType.GOLD_ORE -> Color(0xFFFFF59D) to ParticleType.DEBRIS
            TileType.RUNE_CRYSTAL -> Color(0xFF80DEEA) to ParticleType.LIGHT_ORB
            TileType.OBSIDIAN -> Color(0xFFFF3D00) to ParticleType.EMBER
            TileType.TORCH -> Color(0xFFFFD54F) to ParticleType.EMBER
            TileType.DARK_WOOD -> Color(0xFF6D4C41) to ParticleType.DEBRIS
            TileType.MOSS_DIRT -> Color(0xFF7CB342) to ParticleType.DEBRIS
            else -> null to ParticleType.DEBRIS
        }

        val debris = List(count) {
            Particle(
                x = x,
                y = y,
                vx = (Random.nextFloat() - 0.5f) * 0.22f,
                vy = -Random.nextFloat() * 0.20f - 0.04f,
                color = tileType.color,
                secondaryColor = secColor,
                life = 1.0f,
                maxLife = 1.0f,
                size = Random.nextFloat() * 3.5f + 2f,
                type = pType,
                rotation = Random.nextFloat() * 360f,
                vRot = (Random.nextFloat() - 0.5f) * 12f,
                gravity = 0.015f,
                bounce = true
            )
        }
        val combined = (_uiState.value.particles + debris).takeLast(30)
        _uiState.value = _uiState.value.copy(particles = combined)
    }

    private fun spawnHeartParticles(x: Float, y: Float, count: Int) {
        val actualCount = count.coerceAtMost(8)
        val newParticles = List(actualCount) {
            Particle(
                x = x + (Random.nextFloat() - 0.5f) * 0.8f,
                y = y + (Random.nextFloat() - 0.5f) * 0.8f,
                vx = (Random.nextFloat() - 0.5f) * 0.05f,
                vy = -0.04f - Random.nextFloat() * 0.03f,
                color = Color(0xFFFF4081),
                secondaryColor = Color(0xFFF8BBD0),
                life = 1.0f,
                size = Random.nextFloat() * 4f + 4f,
                type = ParticleType.HEART,
                gravity = -0.005f
            )
        }
        val combined = (_uiState.value.particles + newParticles).takeLast(30)
        _uiState.value = _uiState.value.copy(particles = combined)
    }

    private fun spawnParticles(x: Float, y: Float, color: Color, count: Int) {
        val actualCount = count.coerceAtMost(6)
        val newParticles = List(actualCount) {
            Particle(
                x = x,
                y = y,
                vx = (Random.nextFloat() - 0.5f) * 0.18f,
                vy = (Random.nextFloat() - 0.5f) * 0.18f,
                color = color,
                life = 1.0f,
                size = Random.nextFloat() * 3.5f + 2f,
                type = ParticleType.DEBRIS,
                gravity = 0.01f,
                bounce = true
            )
        }
        val combined = (_uiState.value.particles + newParticles).takeLast(30)
        _uiState.value = _uiState.value.copy(particles = combined)
    }

    fun triggerAutoSave(px: Float = _uiState.value.playerX, py: Float = _uiState.value.playerY) {
        addFloatingText("💾 Otomatik Kaydedildi", px, py - 1.5f, Color(0xFF81D4FA))
        audioEngine.playItemCollect()
        _uiState.value = _uiState.value.copy(
            autoSaveText = "💾 Otomatik Kaydedildi"
        )
    }

    fun toggleStoryCodex() {
        _uiState.value = _uiState.value.copy(isStoryCodexOpen = !_uiState.value.isStoryCodexOpen)
    }

    fun dismissStoryBanner() {
        _uiState.value = _uiState.value.copy(storyBannerMessage = null)
    }

    fun checkStoryProgress() {
        val state = _uiState.value
        when (state.currentStoryChapter) {
            1 -> {
                // Chapter 1 Goal: Place 3 torches or craft items
                val torchesPlaced = (0 until worldEngine.width).sumOf { x ->
                    (0 until worldEngine.height).count { y -> worldEngine.grid[x][y] == TileType.TORCH }
                }
                val progressStr = "$torchesPlaced/3 Meşale"
                if (state.storyObjectiveProgress != progressStr) {
                    _uiState.value = state.copy(storyObjectiveProgress = progressStr)
                }

                if (torchesPlaced >= 3) {
                    advanceStoryChapter(
                        nextChapter = 2,
                        title = "Bölüm 2: Vahşi Doğayla Temas",
                        objective = "Hayvanlara Kuru Kemik vererek evcilleştir.",
                        progressLabel = "0/1 Evcil Dost",
                        banner = "🎉 BÖLÜM 1 TAMAMLANDI! Ödül: +3 Can İksiri 🧪, +1 Kemik Mızrak 🗡️",
                        rewardItems = listOf(
                            InventorySlot(ItemType.HEALTH_POTION, 3),
                            InventorySlot(ItemType.SPEAR_BONE, 1)
                        )
                    )
                }
            }
            2 -> {
                // Chapter 2 Goal: Tame an animal
                val tamedCount = state.enemies.count { it.isTamed }
                val progressStr = "$tamedCount/1 Evcil Dost"
                if (state.storyObjectiveProgress != progressStr) {
                    _uiState.value = state.copy(storyObjectiveProgress = progressStr)
                }

                if (tamedCount >= 1) {
                    advanceStoryChapter(
                        nextChapter = 3,
                        title = "Bölüm 3: Karanlık Derinlikler",
                        objective = "Derin mağaralardan 5 Demir Cevheri ve 3 Rün Kristali çıkar.",
                        progressLabel = "0/5 Demir, 0/3 Rün",
                        banner = "🎉 BÖLÜM 2 TAMAMLANDI! Ödül: +1 Deri Zırh 🛡️, +5 Taze Et 🥩",
                        rewardItems = listOf(
                            InventorySlot(ItemType.LEATHER_ARMOR, 1),
                            InventorySlot(ItemType.RAW_MEAT, 5)
                        )
                    )
                }
            }
            3 -> {
                // Chapter 3 Goal: Mine 5 Iron Ore and 3 Rune Crystals
                val ironCount = (state.hotbar + state.inventory).filter { it.item == ItemType.IRON_ORE_ITEM }.sumOf { it.count }
                val crystalCount = (state.hotbar + state.inventory).filter { it.item == ItemType.RUNE_CRYSTAL }.sumOf { it.count }
                val progressStr = "$ironCount/5 Demir, $crystalCount/3 Rün"
                if (state.storyObjectiveProgress != progressStr) {
                    _uiState.value = state.copy(storyObjectiveProgress = progressStr)
                }

                if (ironCount >= 5 && crystalCount >= 3) {
                    advanceStoryChapter(
                        nextChapter = 4,
                        title = "Bölüm 4: Kadim Sandık ve Mimik",
                        objective = "Şüpheli Sandığı (Mimik) bul ve mağlup et.",
                        progressLabel = "0/1 Mimik Mücevheri",
                        banner = "🎉 BÖLÜM 3 TAMAMLANDI! Ödül: +1 Rün Asa 🔮, +3 Can İksiri 🧪",
                        rewardItems = listOf(
                            InventorySlot(ItemType.RUNE_STAFF, 1),
                            InventorySlot(ItemType.HEALTH_POTION, 3)
                        )
                    )
                }
            }
            4 -> {
                // Chapter 4 Goal: Defeat Mimic Chest
                val hasMimicGem = (state.hotbar + state.inventory).any { it.item == ItemType.MIMIC_GEM }
                val progressStr = if (hasMimicGem) "1/1 Mimik Mücevheri" else "0/1 Mimik Mücevheri"
                if (state.storyObjectiveProgress != progressStr) {
                    _uiState.value = state.copy(storyObjectiveProgress = progressStr)
                }

                if (hasMimicGem) {
                    advanceStoryChapter(
                        nextChapter = 5,
                        title = "Bölüm 5: Abissal Dev Golem Zirvesi",
                        objective = "Derinliklerdeki Abissal Dev Golem Boss'unu mağlup et!",
                        progressLabel = "0/1 Dev Golem",
                        banner = "🎉 BÖLÜM 4 TAMAMLANDI! Ödül: +1 Gölge Kılıcı 🗡️, +20 Gölge Özü 🔮",
                        rewardItems = listOf(
                            InventorySlot(ItemType.VOID_BLADE, 1),
                            InventorySlot(ItemType.SHADOW_ESSENCE, 20)
                        )
                    )
                }
            }
            5 -> {
                // Chapter 5 Goal: Defeat Abyssal Boss
                val bossAlive = state.enemies.any { it.enemyType == EnemyType.ABYSS_BOSS && it.hp > 0 }
                val progressStr = if (!bossAlive) "1/1 Dev Golem Mağlup!" else "0/1 Dev Golem"
                if (state.storyObjectiveProgress != progressStr) {
                    _uiState.value = state.copy(storyObjectiveProgress = progressStr)
                }

                if (!bossAlive && state.enemies.none { it.enemyType == EnemyType.ABYSS_BOSS }) {
                    advanceStoryChapter(
                        nextChapter = 6,
                        title = "Bölüm 6: Gölge Diyarı Fatihi (Sonsuz Sandbox)",
                        objective = "Tebrikler! Gölge Diyarı'nın tüm bölümlerini bitirdin! Serbest keşfe devam et.",
                        progressLabel = "🏆 BÖLÜMLER TAMAMLANDI!",
                        banner = "👑 EFSANEVİ ZAFER! Gölge Diyarı Fatihi oldun! Ödül: +1 Gölge Yüzüğü 💍, +10 Can İksiri 🧪",
                        rewardItems = listOf(
                            InventorySlot(ItemType.SHADOW_RING, 1),
                            InventorySlot(ItemType.HEALTH_POTION, 10)
                        )
                    )
                }
            }
        }
    }

    private fun advanceStoryChapter(
        nextChapter: Int,
        title: String,
        objective: String,
        progressLabel: String,
        banner: String,
        rewardItems: List<InventorySlot> = emptyList()
    ) {
        audioEngine.playLevelUp()
        addFloatingText("🌟 BÖLÜM $nextChapter GEÇİLDİ!", _uiState.value.playerX, _uiState.value.playerY - 2f, Color(0xFFFFD54F))
        spawnHeartParticles(_uiState.value.playerX, _uiState.value.playerY, count = 20)

        // Grant reward items
        for (slot in rewardItems) {
            addItemToInventory(slot.item, slot.count)
        }

        _uiState.value = _uiState.value.copy(
            currentStoryChapter = nextChapter,
            storyChapterTitle = title,
            storyChapterObjective = objective,
            storyObjectiveProgress = progressLabel,
            storyBannerMessage = banner
        )
    }

    private fun addFloatingText(text: String, x: Float, y: Float, color: Color) {
        val ft = FloatingText(text, x, y, color)
        _uiState.value = _uiState.value.copy(floatingTexts = _uiState.value.floatingTexts + ft)
    }

    fun toggleSound(enabled: Boolean) {
        audioEngine.setSoundEnabled(enabled)
        _uiState.value = _uiState.value.copy(isSoundEnabled = enabled)
    }

    fun toggleAmbience(enabled: Boolean) {
        audioEngine.setAmbientEnabled(enabled)
        _uiState.value = _uiState.value.copy(isAmbienceEnabled = enabled)
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stopAmbience()
        gameLoopJob?.cancel()
    }
}
