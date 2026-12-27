package com.example.horror

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class HorrorGameEngineTest {
    @Test
    fun movementCollidesWithWalls() {
        val engine = testEngine(
            width = 5,
            height = 5,
            playerStart = HorrorPosition(1, 1),
            monsterStart = HorrorPosition(1, 3),
            items = emptyList(),
            exit = HorrorPosition(3, 3)
        )
        engine.start()

        engine.move(-1, 0)

        assertEquals(HorrorPosition(1, 1), engine.snapshot().player)
    }

    @Test
    fun collectingAllFusesAndInteractingAtExitEscapes() {
        val engine = testEngine(
            width = 5,
            height = 5,
            playerStart = HorrorPosition(1, 1),
            monsterStart = HorrorPosition(1, 3),
            items = listOf(HorrorPosition(2, 1), HorrorPosition(3, 1)),
            exit = HorrorPosition(3, 3)
        )
        engine.start()

        engine.move(1, 0)
        engine.move(1, 0)
        engine.move(0, 1)
        engine.move(0, 1)
        engine.interact()

        val state = engine.snapshot()
        assertEquals(2, state.fuses)
        assertEquals(HorrorStatus.ESCAPED, state.status)
    }

    @Test
    fun runningCreatesLargerNoiseAndMonsterInvestigates() {
        val engine = testEngine(
            width = 9,
            height = 9,
            playerStart = HorrorPosition(1, 1),
            monsterStart = HorrorPosition(7, 1),
            items = emptyList(),
            exit = HorrorPosition(7, 7)
        )
        engine.start()
        engine.toggleRunning()
        engine.move(1, 0)

        assertEquals(7, engine.snapshot().noiseRadius)
        engine.tick()
        engine.tick()

        assertEquals(HorrorPosition(6, 1), engine.snapshot().monster)
    }

    @Test
    fun flashlightDrainsBatteryAndDarknessDrainsSanity() {
        val engine = testEngine(
            width = 15,
            height = 15,
            playerStart = HorrorPosition(1, 1),
            monsterStart = HorrorPosition(13, 1),
            items = emptyList(),
            exit = HorrorPosition(13, 13)
        )
        engine.start()

        repeat(4) { engine.tick() }
        assertEquals(99, engine.snapshot().battery)

        engine.toggleFlashlight()
        repeat(4) { engine.tick() }

        val state = engine.snapshot()
        assertEquals(99, state.battery)
        assertEquals(99, state.sanity)
        assertTrue(!state.flashlightOn)
    }

    @Test
    fun defaultGameContainsThreeFuses() {
        val state = HorrorGameEngine.createDefault(42L).snapshot()

        assertEquals(3, state.totalFuses)
        assertEquals(3, state.items.size)
        assertEquals(HorrorStatus.READY, state.status)
        assertTrue(state.items.all { position ->
            state.grid[position.y][position.x] != HorrorTile.WALL
        })
    }

    private fun testEngine(
        width: Int,
        height: Int,
        playerStart: HorrorPosition,
        monsterStart: HorrorPosition,
        items: List<HorrorPosition>,
        exit: HorrorPosition
    ): HorrorGameEngine {
        val grid = List(height) { y ->
            List(width) { x ->
                val position = HorrorPosition(x, y)
                when {
                    x == 0 || y == 0 || x == width - 1 || y == height - 1 -> HorrorTile.WALL
                    position == exit -> HorrorTile.EXIT
                    else -> HorrorTile.FLOOR
                }
            }
        }
        return HorrorGameEngine(grid, playerStart, monsterStart, items, exit, Random(1L))
    }
}
