package com.example.horror

import kotlin.math.abs
import kotlin.random.Random

enum class HorrorTile {
    WALL,
    FLOOR,
    EXIT
}

enum class HorrorStatus {
    READY,
    PLAYING,
    GAME_OVER,
    ESCAPED
}

data class HorrorPosition(val x: Int, val y: Int)

data class HorrorGameSnapshot(
    val grid: List<List<HorrorTile>>,
    val player: HorrorPosition,
    val monster: HorrorPosition,
    val items: List<HorrorPosition>,
    val exit: HorrorPosition,
    val explored: Set<HorrorPosition>,
    val health: Int,
    val sanity: Int,
    val battery: Int,
    val fuses: Int,
    val totalFuses: Int,
    val flashlightOn: Boolean,
    val running: Boolean,
    val noiseRadius: Int,
    val status: HorrorStatus,
    val message: String
)

class HorrorGameEngine(
    val grid: List<List<HorrorTile>>,
    private val playerStart: HorrorPosition,
    private val monsterStart: HorrorPosition,
    itemStarts: List<HorrorPosition>,
    private val exitPosition: HorrorPosition,
    private val random: Random = Random.Default
) {
    val width: Int get() = grid[0].size
    val height: Int get() = grid.size

    private val itemPositions = itemStarts.toSet()
    val totalFuses: Int = itemPositions.size
    private val collectedItems = mutableSetOf<HorrorPosition>()
    private val explored = mutableSetOf<HorrorPosition>()
    private var player = playerStart
    private var monster = monsterStart
    private var health = 100
    private var sanity = 100
    private var battery = 100
    private var flashlightOn = true
    private var running = false
    private var status = HorrorStatus.READY
    private var message = "Üç sigorta bul, çıkışa ulaş."
    private var lastNoise: HorrorPosition? = null
    private var noiseRadius = 0
    private var noiseTicks = 0
    private var tickCount = 0
    private var monsterStunTicks = 0

    init {
        require(grid.isNotEmpty() && grid[0].isNotEmpty())
        require(grid.all { it.size == width })
        require(isFloor(playerStart) && isFloor(monsterStart) && isFloor(exitPosition))
        require(itemPositions.all { isFloor(it) })
        revealAround(player, 2)
    }

    fun snapshot() = HorrorGameSnapshot(
        grid = grid,
        player = player,
        monster = monster,
        items = itemPositions.filter { it !in collectedItems },
        exit = exitPosition,
        explored = explored.toSet(),
        health = health,
        sanity = sanity,
        battery = battery,
        fuses = collectedItems.size,
        totalFuses = totalFuses,
        flashlightOn = flashlightOn,
        running = running,
        noiseRadius = noiseRadius,
        status = status,
        message = message
    )

    fun start() {
        if (status == HorrorStatus.READY) {
            status = HorrorStatus.PLAYING
            message = "Dinleyici sese gelir. Sigortaları topla ve çıkışa git."
        }
    }

    fun move(dx: Int, dy: Int) {
        if (status != HorrorStatus.PLAYING) return
        require(abs(dx) + abs(dy) == 1)
        val target = HorrorPosition(player.x + dx, player.y + dy)
        if (!isFloor(target)) return

        player = target
        revealAround(player, if (flashlightOn) 6 else 2)
        if (player in itemPositions && player !in collectedItems) {
            collectedItems += player
            message = "Sigorta alındı (${collectedItems.size}/$totalFuses)."
        } else {
            message = if (running) "Koşuyorsun; Dinleyici sesini duydu." else "Sessizce ilerliyorsun."
        }
        lastNoise = player
        noiseRadius = if (running) 7 else 3
        noiseTicks = if (running) 8 else 4
    }

    fun toggleFlashlight() {
        if (status != HorrorStatus.PLAYING) return
        if (!flashlightOn && battery <= 0) {
            message = "Fener pili bitti."
            return
        }
        flashlightOn = !flashlightOn
        message = if (flashlightOn) "Fener açık; pil tüketiyor." else "Fener kapalı; karanlık aklı yiyor."
    }

    fun toggleRunning() {
        if (status != HorrorStatus.PLAYING) return
        running = !running
        message = if (running) "Koşma modu açık: daha büyük ses." else "Yürüme moduna dönüldü."
    }

    fun interact() {
        if (status != HorrorStatus.PLAYING) return
        if (player == exitPosition) {
            if (collectedItems.size == totalFuses) {
                status = HorrorStatus.ESCAPED
                message = "Dışarı çıktın. Sessiz Kat seni unuttu."
            } else {
                message = "Çıkış kilitli: ${totalFuses - collectedItems.size} sigorta eksik."
            }
        } else {
            message = if (noiseTicks > 0) "Dinleyici hâlâ sesini takip ediyor." else "Şimdi sessizsin. Sigortaları ara."
        }
    }

    fun tick() {
        if (status != HorrorStatus.PLAYING) return
        tickCount++

        if (noiseTicks > 0) {
            noiseTicks--
            if (noiseTicks == 0) {
                noiseRadius = 0
                lastNoise = null
            }
        }
        if (monsterStunTicks > 0) monsterStunTicks--

        if (tickCount % 4 == 0) {
            if (flashlightOn) {
                battery = (battery - 1).coerceAtLeast(0)
                if (battery == 0) {
                    flashlightOn = false
                    message = "Fener söndü. Karanlıkta kalma!"
                }
            } else {
                sanity = (sanity - 1).coerceAtLeast(0)
            }
        }

        val monsterDistance = distance(monster, player)
        if (monsterDistance <= 4 && tickCount % 2 == 0) {
            sanity = (sanity - 2).coerceAtLeast(0)
        }
        if (flashlightOn && monsterDistance > 4 && tickCount % 8 == 0) {
            sanity = (sanity + 1).coerceAtMost(100)
        }
        if (sanity <= 0) {
            status = HorrorStatus.GAME_OVER
            message = "Aklın karanlığa yenik düştü."
            return
        }

        if (tickCount % 2 == 0 && monsterStunTicks == 0) {
            moveMonster()
        }

        if (monsterStunTicks == 0 && distance(monster, player) <= 1) {
            health = (health - 25).coerceAtLeast(0)
            sanity = (sanity - 5).coerceAtLeast(0)
            message = "Dinleyici sana dokundu!"
            monsterStunTicks = 3
            separateMonster()
        }
        if (health <= 0) {
            status = HorrorStatus.GAME_OVER
            message = "Dinleyici seni buldu."
            return
        }
        if (sanity <= 0) {
            status = HorrorStatus.GAME_OVER
            message = "Aklın karanlığa yenik düştü."
            return
        }

        revealAround(player, if (flashlightOn) 6 else 2)
    }

    private fun moveMonster() {
        val target = when {
            noiseTicks > 0 -> lastNoise
            distance(monster, player) <= 3 -> player
            else -> null
        }
        val next = target?.let { nextStepToward(monster, it) } ?: randomFloorNeighbor(monster)
        if (next != null) monster = next
    }

    private fun nextStepToward(start: HorrorPosition, target: HorrorPosition): HorrorPosition? {
        if (start == target) return null
        val queue = ArrayDeque<HorrorPosition>()
        val cameFrom = mutableMapOf<HorrorPosition, HorrorPosition?>(start to null)
        queue.addLast(start)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in neighbors(current)) {
                if (next in cameFrom || !isFloor(next)) continue
                cameFrom[next] = current
                if (next == target) {
                    var step = next
                    var previous = cameFrom[step]
                    while (previous != null && previous != start) {
                        step = previous
                        previous = cameFrom[step]
                    }
                    return step
                }
                queue.addLast(next)
            }
        }
        return null
    }

    private fun randomFloorNeighbor(position: HorrorPosition): HorrorPosition? {
        val options = neighbors(position).filter { isFloor(it) }
        if (options.isEmpty()) return null
        return options[random.nextInt(options.size)]
    }

    private fun separateMonster() {
        val options = neighbors(monster).filter { isFloor(it) && it != player }
        if (options.isNotEmpty()) {
            monster = options.maxByOrNull { distance(it, player) } ?: monster
        }
    }

    private fun neighbors(position: HorrorPosition): List<HorrorPosition> = listOf(
        HorrorPosition(position.x, position.y - 1),
        HorrorPosition(position.x, position.y + 1),
        HorrorPosition(position.x - 1, position.y),
        HorrorPosition(position.x + 1, position.y)
    ).filter { it.x in 0 until width && it.y in 0 until height }

    private fun isFloor(position: HorrorPosition): Boolean =
        position.x in 0 until width && position.y in 0 until height && grid[position.y][position.x] != HorrorTile.WALL

    private fun distance(first: HorrorPosition, second: HorrorPosition): Double =
        kotlin.math.hypot((first.x - second.x).toDouble(), (first.y - second.y).toDouble())

    private fun revealAround(center: HorrorPosition, radius: Int) {
        val minX = (center.x - radius).coerceAtLeast(0)
        val maxX = (center.x + radius).coerceAtMost(width - 1)
        val minY = (center.y - radius).coerceAtLeast(0)
        val maxY = (center.y + radius).coerceAtMost(height - 1)
        for (y in minY..maxY) {
            for (x in minX..maxX) {
                val position = HorrorPosition(x, y)
                if (distance(center, position) <= radius) explored += position
            }
        }
    }

    companion object {
        fun createDefault(seed: Long = 13L): HorrorGameEngine {
            val random = Random(seed)
            val mutableGrid = Array(17) { Array(25) { HorrorTile.WALL } }

            fun carve(x: Int, y: Int) {
                if (x in 1 until 24 && y in 1 until 16) mutableGrid[y][x] = HorrorTile.FLOOR
            }

            fun room(x1: Int, y1: Int, x2: Int, y2: Int) {
                for (y in y1..y2) {
                    for (x in x1..x2) carve(x, y)
                }
            }

            fun corridor(from: HorrorPosition, to: HorrorPosition) {
                var x = from.x
                while (x != to.x) {
                    carve(x, from.y)
                    x += if (to.x > x) 1 else -1
                }
                carve(x, from.y)
                var y = from.y
                while (y != to.y) {
                    carve(x, y)
                    y += if (to.y > y) 1 else -1
                }
                carve(x, y)
            }

            room(1, 1, 7, 5)
            room(17, 1, 23, 5)
            room(1, 11, 7, 15)
            room(17, 11, 23, 15)
            room(10, 6, 14, 10)

            corridor(HorrorPosition(4, 3), HorrorPosition(10, 8))
            corridor(HorrorPosition(20, 3), HorrorPosition(14, 8))
            corridor(HorrorPosition(4, 13), HorrorPosition(10, 8))
            corridor(HorrorPosition(20, 13), HorrorPosition(14, 8))
            corridor(HorrorPosition(4, 3), HorrorPosition(4, 13))
            corridor(HorrorPosition(20, 3), HorrorPosition(20, 13))

            val exit = HorrorPosition(12, 6)
            val playerStart = HorrorPosition(12, 9)
            mutableGrid[exit.y][exit.x] = HorrorTile.EXIT

            val roomOptions = listOf(
                listOf(HorrorPosition(3, 2), HorrorPosition(6, 4)),
                listOf(HorrorPosition(18, 2), HorrorPosition(22, 4)),
                listOf(HorrorPosition(3, 12), HorrorPosition(6, 14)),
                listOf(HorrorPosition(18, 12), HorrorPosition(22, 14))
            )
            val items = roomOptions.shuffled(random).take(3).map { options ->
                options[random.nextInt(options.size)]
            }
            val monsterOptions = listOf(
                HorrorPosition(20, 3),
                HorrorPosition(4, 13),
                HorrorPosition(20, 13),
                HorrorPosition(4, 3)
            )
            val monsterStart = monsterOptions[random.nextInt(monsterOptions.size)]
            val grid = mutableGrid.map { it.toList() }

            return HorrorGameEngine(grid, playerStart, monsterStart, items, exit, random)
        }
    }
}
