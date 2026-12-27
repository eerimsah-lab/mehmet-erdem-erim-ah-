from collections import deque
from dataclasses import dataclass, field
from enum import Enum
import math
import random
from typing import List, Optional, Set


class Tile(Enum):
    WALL = "wall"
    FLOOR = "floor"
    EXIT = "exit"


class Status(Enum):
    READY = "ready"
    PLAYING = "playing"
    GAME_OVER = "game_over"
    ESCAPED = "escaped"


@dataclass(frozen=True)
class Position:
    x: int
    y: int


@dataclass
class Snapshot:
    grid: List[List[Tile]]
    player: Position
    monster: Position
    items: List[Position]
    exit: Position
    explored: Set[Position]
    health: int
    sanity: int
    battery: int
    fuses: int
    total_fuses: int
    flashlight_on: bool
    running: bool
    noise_radius: int
    status: Status
    message: str
    pickups: List[Position] = field(default_factory=list)


class HorrorGameEngine:
    def __init__(self, grid, player_start, monster_start, item_starts, exit_position, rng=None, pickup_starts=None, difficulty=1):
        if not grid or not grid[0]:
            raise ValueError("Harita boş olamaz")
        self.grid = grid
        self.width = len(grid[0])
        self.height = len(grid)
        if any(len(row) != self.width for row in grid):
            raise ValueError("Harita satırları eşit olmalı")
        self.player_start = player_start
        self.monster_start = monster_start
        self.exit_position = exit_position
        self.item_positions = set(item_starts)
        self.total_fuses = len(self.item_positions)
        self.pickup_types = {
            position: "battery" if index % 2 == 0 else "sanity"
            for index, position in enumerate(pickup_starts or [])
        }
        self.difficulty = difficulty
        self.rng = rng or random.Random()
        if not self._is_floor(player_start) or not self._is_floor(monster_start) or not self._is_floor(exit_position):
            raise ValueError("Başlangıç pozisyonları duvar olamaz")
        if any(not self._is_floor(position) for position in self.item_positions):
            raise ValueError("Sigortalar duvar üzerine konulamaz")
        if any(not self._is_floor(position) for position in self.pickup_types):
            raise ValueError("İksirler duvar üzerine konulamaz")

        self.collected_items = set()
        self.collected_pickups = set()
        self.explored = set()
        self.player = player_start
        self.monster = monster_start
        self.health = 100
        self.sanity = 100
        self.battery = 100
        self.flashlight_on = True
        self.running = False
        self.status = Status.READY
        self.message = "Üç sigorta bul, çıkışa ulaş."
        self.last_noise = None
        self.noise_radius = 0
        self.noise_ticks = 0
        self.tick_count = 0
        self.monster_stun_ticks = 0
        self._reveal_around(self.player, 2)

    def snapshot(self):
        return Snapshot(
            grid=self.grid,
            player=self.player,
            monster=self.monster,
            items=sorted(
                [position for position in self.item_positions if position not in self.collected_items],
                key=lambda position: (position.y, position.x),
            ),
            exit=self.exit_position,
            explored=set(self.explored),
            health=self.health,
            sanity=self.sanity,
            battery=self.battery,
            fuses=len(self.collected_items),
            total_fuses=self.total_fuses,
            flashlight_on=self.flashlight_on,
            running=self.running,
            noise_radius=self.noise_radius,
            status=self.status,
            message=self.message,
            pickups=sorted(
                [position for position in self.pickup_types if position not in self.collected_pickups],
                key=lambda position: (position.y, position.x),
            ),
        )

    def start(self):
        if self.status == Status.READY:
            self.status = Status.PLAYING
            self.message = "Dinleyici sese gelir. Sigortaları topla ve çıkışa git."

    def move(self, dx, dy):
        if self.status != Status.PLAYING:
            return
        if abs(dx) + abs(dy) != 1:
            raise ValueError("Tek hamlede bir kare hareket et")
        target = Position(self.player.x + dx, self.player.y + dy)
        if not self._is_floor(target):
            return
        self.player = target
        self._reveal_around(self.player, 6 if self.flashlight_on else 2)
        if self.player in self.item_positions and self.player not in self.collected_items:
            self.collected_items.add(self.player)
            self.message = f"Sigorta alındı ({len(self.collected_items)}/{self.total_fuses})."
        else:
            self.message = "Koşuyorsun; Dinleyici sesini duydu." if self.running else "Sessizce ilerliyorsun."
        if self.player in self.pickup_types and self.player not in self.collected_pickups:
            self.collected_pickups.add(self.player)
            if self.pickup_types[self.player] == "battery":
                self.battery = min(100, self.battery + 30)
                self.message += " Pil bulduk! (+30)"
            else:
                self.sanity = min(100, self.sanity + 25)
                self.message += " Akıl iksiri bulduk! (+25)"
        self.last_noise = self.player
        self.noise_radius = 7 if self.running else 3
        self.noise_ticks = 8 if self.running else 4

    def toggle_flashlight(self):
        if self.status != Status.PLAYING:
            return
        if not self.flashlight_on and self.battery <= 0:
            self.message = "Fener pili bitti."
            return
        self.flashlight_on = not self.flashlight_on
        self.message = "Fener açık; pil tüketiyor." if self.flashlight_on else "Fener kapalı; karanlık aklı yiyor."

    def toggle_running(self):
        if self.status != Status.PLAYING:
            return
        self.running = not self.running
        self.message = "Koşma modu açık: daha büyük ses." if self.running else "Yürüme moduna dönüldü."

    def interact(self):
        if self.status != Status.PLAYING:
            return
        if self.player == self.exit_position:
            if len(self.collected_items) == self.total_fuses:
                self.status = Status.ESCAPED
                self.message = "Dışarı çıktın. Sessiz Kat seni unuttu."
            else:
                self.message = f"Çıkış kilitli: {self.total_fuses - len(self.collected_items)} sigorta eksik."
        else:
            self.message = "Dinleyici hâlâ sesini takip ediyor." if self.noise_ticks > 0 else "Şimdi sessizsin. Sigortaları ara."

    def tick(self):
        if self.status != Status.PLAYING:
            return
        self.tick_count += 1
        if self.noise_ticks > 0:
            self.noise_ticks -= 1
            if self.noise_ticks == 0:
                self.noise_radius = 0
                self.last_noise = None
        if self.monster_stun_ticks > 0:
            self.monster_stun_ticks -= 1

        if self.tick_count % 4 == 0:
            if self.flashlight_on:
                self.battery = max(0, self.battery - 1)
                if self.battery == 0:
                    self.flashlight_on = False
                    self.message = "Fener söndü. Karanlıkta kalma!"
            else:
                self.sanity = max(0, self.sanity - 1)

        monster_distance = self._distance(self.monster, self.player)
        if monster_distance <= 4 and self.tick_count % 2 == 0:
            self.sanity = max(0, self.sanity - 2)
        if self.flashlight_on and monster_distance > 4 and self.tick_count % 8 == 0:
            self.sanity = min(100, self.sanity + 1)
        if self.sanity <= 0:
            self.status = Status.GAME_OVER
            self.message = "Aklın karanlığa yenik düştü."
            return

        monster_interval = 2 if self.difficulty <= 1 else 1
        if self.tick_count % monster_interval == 0 and self.monster_stun_ticks == 0:
            self._move_monster()

        if self.monster_stun_ticks == 0 and self._distance(self.monster, self.player) <= 1:
            damage = 25 if self.difficulty == 1 else 35 if self.difficulty == 2 else 50
            self.health = max(0, self.health - damage)
            self.sanity = max(0, self.sanity - 5)
            self.message = "Dinleyici sana dokundu!"
            self.monster_stun_ticks = 3
            self._separate_monster()
        if self.health <= 0:
            self.status = Status.GAME_OVER
            self.message = "Dinleyici seni buldu."
            return
        if self.sanity <= 0:
            self.status = Status.GAME_OVER
            self.message = "Aklın karanlığa yenik düştü."
            return
        self._reveal_around(self.player, 6 if self.flashlight_on else 2)

    def _move_monster(self):
        if self.noise_ticks > 0:
            target = self.last_noise
        elif self._distance(self.monster, self.player) <= 3:
            target = self.player
        else:
            target = None
        next_position = self._next_step_toward(self.monster, target) if target is not None else None
        if next_position is None:
            next_position = self._random_floor_neighbor(self.monster)
        if next_position is not None:
            self.monster = next_position

    def _next_step_toward(self, start, target):
        if start == target:
            return None
        queue = deque([start])
        came_from = {start: None}
        while queue:
            current = queue.popleft()
            for next_position in self._neighbors(current):
                if next_position in came_from or not self._is_floor(next_position):
                    continue
                came_from[next_position] = current
                if next_position == target:
                    step = next_position
                    previous = came_from[step]
                    while previous is not None and previous != start:
                        step = previous
                        previous = came_from[step]
                    return step
                queue.append(next_position)
        return None

    def _random_floor_neighbor(self, position):
        options = [neighbor for neighbor in self._neighbors(position) if self._is_floor(neighbor)]
        return self.rng.choice(options) if options else None

    def _separate_monster(self):
        options = [
            neighbor
            for neighbor in self._neighbors(self.monster)
            if self._is_floor(neighbor) and neighbor != self.player
        ]
        if options:
            self.monster = max(options, key=lambda position: self._distance(position, self.player))

    def _neighbors(self, position):
        candidates = [
            Position(position.x, position.y - 1),
            Position(position.x, position.y + 1),
            Position(position.x - 1, position.y),
            Position(position.x + 1, position.y),
        ]
        return [candidate for candidate in candidates if 0 <= candidate.x < self.width and 0 <= candidate.y < self.height]

    def _is_floor(self, position):
        return (
            0 <= position.x < self.width
            and 0 <= position.y < self.height
            and self.grid[position.y][position.x] != Tile.WALL
        )

    @staticmethod
    def _distance(first, second):
        return math.hypot(first.x - second.x, first.y - second.y)

    def _reveal_around(self, center, radius):
        for y in range(max(0, center.y - radius), min(self.height - 1, center.y + radius) + 1):
            for x in range(max(0, center.x - radius), min(self.width - 1, center.x + radius) + 1):
                position = Position(x, y)
                if self._distance(center, position) <= radius:
                    self.explored.add(position)

    @classmethod
    def create_default(cls, seed=13, difficulty=1):
        rng = random.Random(seed)
        width, height = 25, 17
        grid = [[Tile.WALL for _ in range(width)] for _ in range(height)]

        def carve(x, y):
            if 1 <= x < width - 1 and 1 <= y < height - 1:
                grid[y][x] = Tile.FLOOR

        def room(x1, y1, x2, y2):
            for y in range(y1, y2 + 1):
                for x in range(x1, x2 + 1):
                    carve(x, y)

        def corridor(start, target):
            x, y = start.x, start.y
            while x != target.x:
                carve(x, y)
                x += 1 if target.x > x else -1
            carve(x, y)
            while y != target.y:
                carve(x, y)
                y += 1 if target.y > y else -1
            carve(x, y)

        room(1, 1, 7, 5)
        room(17, 1, 23, 5)
        room(1, 11, 7, 15)
        room(17, 11, 23, 15)
        room(10, 6, 14, 10)
        corridor(Position(4, 3), Position(10, 8))
        corridor(Position(20, 3), Position(14, 8))
        corridor(Position(4, 13), Position(10, 8))
        corridor(Position(20, 13), Position(14, 8))
        corridor(Position(4, 3), Position(4, 13))
        corridor(Position(20, 3), Position(20, 13))

        exit_position = Position(12, 6)
        player_start = Position(12, 9)
        grid[exit_position.y][exit_position.x] = Tile.EXIT
        room_options = [
            [Position(3, 2), Position(6, 4)],
            [Position(18, 2), Position(22, 4)],
            [Position(3, 12), Position(6, 14)],
            [Position(18, 12), Position(22, 14)],
        ]
        rng.shuffle(room_options)
        items = [rng.choice(options) for options in room_options[:3]]
        monster_options = [Position(20, 3), Position(4, 13), Position(20, 13), Position(4, 3)]
        monster_start = rng.choice(monster_options)
        reserved = set(items) | {exit_position, player_start, monster_start}
        candidates = [
            Position(x, y)
            for y in range(height)
            for x in range(width)
            if grid[y][x] != Tile.WALL and Position(x, y) not in reserved
        ]
        pickups = rng.sample(candidates, min(2, len(candidates)))
        return cls(grid, player_start, monster_start, items, exit_position, rng, pickups, difficulty)
