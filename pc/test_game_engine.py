from collections import deque
import random
import unittest

from pc.game_engine import HorrorGameEngine, Position, Status, Tile


class HorrorGameEngineTest(unittest.TestCase):
    def test_movement_collides_with_walls(self):
        engine = self.make_engine(5, 5, Position(1, 1), Position(1, 3), [], Position(3, 3))
        engine.start()
        engine.move(-1, 0)
        self.assertEqual(Position(1, 1), engine.snapshot().player)

    def test_collecting_all_fuses_and_interacting_at_exit_escapes(self):
        engine = self.make_engine(
            5,
            5,
            Position(1, 1),
            Position(1, 3),
            [Position(2, 1), Position(3, 1)],
            Position(3, 3),
        )
        engine.start()
        engine.move(1, 0)
        engine.move(1, 0)
        engine.move(0, 1)
        engine.move(0, 1)
        engine.interact()
        state = engine.snapshot()
        self.assertEqual(2, state.fuses)
        self.assertEqual(Status.ESCAPED, state.status)

    def test_running_creates_larger_noise_and_monster_investigates(self):
        engine = self.make_engine(9, 9, Position(1, 1), Position(7, 1), [], Position(7, 7))
        engine.start()
        engine.toggle_running()
        engine.move(1, 0)
        self.assertEqual(7, engine.snapshot().noise_radius)
        engine.tick()
        engine.tick()
        self.assertEqual(Position(6, 1), engine.snapshot().monster)

    def test_flashlight_drains_battery_and_darkness_drains_sanity(self):
        engine = self.make_engine(15, 15, Position(1, 1), Position(13, 1), [], Position(13, 13))
        engine.start()
        for _ in range(4):
            engine.tick()
        self.assertEqual(99, engine.snapshot().battery)
        engine.toggle_flashlight()
        for _ in range(4):
            engine.tick()
        state = engine.snapshot()
        self.assertEqual(99, state.battery)
        self.assertEqual(99, state.sanity)
        self.assertFalse(state.flashlight_on)

    def test_pickups_restore_battery_and_sanity(self):
        engine = self.make_engine(
            5,
            5,
            Position(1, 1),
            Position(1, 3),
            [],
            Position(3, 3),
            pickups=[Position(2, 1), Position(3, 1)],
        )
        engine.start()
        engine.battery = 50
        engine.sanity = 50
        engine.move(1, 0)
        engine.move(1, 0)
        state = engine.snapshot()
        self.assertEqual(80, state.battery)
        self.assertEqual(75, state.sanity)
        self.assertEqual([], state.pickups)

    def test_higher_difficulty_monster_moves_every_tick(self):
        engine = self.make_engine(
            9,
            9,
            Position(1, 1),
            Position(7, 1),
            [],
            Position(7, 7),
            difficulty=2,
        )
        engine.start()
        engine.toggle_running()
        engine.move(1, 0)
        engine.tick()
        self.assertEqual(Position(6, 1), engine.snapshot().monster)

    def test_default_game_contains_three_fuses(self):
        state = HorrorGameEngine.create_default(42).snapshot()
        self.assertEqual(3, state.total_fuses)
        self.assertEqual(3, len(state.items))
        self.assertEqual(2, len(state.pickups))
        self.assertEqual(Status.READY, state.status)
        for position in state.items:
            self.assertNotEqual(Tile.WALL, state.grid[position.y][position.x])

    def test_default_map_is_fully_connected(self):
        state = HorrorGameEngine.create_default(42).snapshot()
        start = state.player
        queue = deque([start])
        reached = {start}
        while queue:
            current = queue.popleft()
            for neighbor in [
                Position(current.x + 1, current.y),
                Position(current.x - 1, current.y),
                Position(current.x, current.y + 1),
                Position(current.x, current.y - 1),
            ]:
                if not (0 <= neighbor.x < len(state.grid[0]) and 0 <= neighbor.y < len(state.grid)):
                    continue
                if state.grid[neighbor.y][neighbor.x] == Tile.WALL or neighbor in reached:
                    continue
                reached.add(neighbor)
                queue.append(neighbor)
        for y, row in enumerate(state.grid):
            for x, tile in enumerate(row):
                if tile != Tile.WALL:
                    self.assertIn(Position(x, y), reached)
        self.assertIn(state.exit, reached)
        for item in state.items:
            self.assertIn(item, reached)

    @staticmethod
    def make_engine(width, height, player_start, monster_start, items, exit_position, pickups=None, difficulty=1):
        grid = []
        for y in range(height):
            row = []
            for x in range(width):
                position = Position(x, y)
                if x == 0 or y == 0 or x == width - 1 or y == height - 1:
                    row.append(Tile.WALL)
                elif position == exit_position:
                    row.append(Tile.EXIT)
                else:
                    row.append(Tile.FLOOR)
            grid.append(row)
        return HorrorGameEngine(
            grid,
            player_start,
            monster_start,
            items,
            exit_position,
            random.Random(1),
            pickups,
            difficulty,
        )


if __name__ == "__main__":
    unittest.main()
