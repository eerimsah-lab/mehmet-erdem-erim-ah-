import math
import os
import random

try:
    from .game_engine import HorrorGameEngine, Position, Status, Tile
except ImportError:
    from game_engine import HorrorGameEngine, Position, Status, Tile


class ConsoleGame:
    def __init__(self):
        self.floor = 1
        self.max_floors = 5
        self.engine = HorrorGameEngine.create_default(difficulty=self.floor)

    def clear(self):
        os.system("cls" if os.name == "nt" else "clear")

    def new_engine(self):
        self.engine = HorrorGameEngine.create_default(
            random.randint(0, 2**31 - 1),
            difficulty=self.floor,
        )
        self.engine.start()

    def render(self):
        state = self.engine.snapshot()
        self.clear()
        print("========================================")
        print(f"  SESSIZ KAT - {self.floor}/{self.max_floors}. KAT")
        print("========================================")
        print(
            f"CAN:{state.health}  AKIL:{state.sanity}  PIL:{state.battery}  "
            f"SIGORTA:{state.fuses}/{state.total_fuses}  MOD:{'KOSU' if state.running else 'SESSIZ'}"
        )
        print(state.message)
        print()

        visible_radius = 6 if state.flashlight_on else 2.5
        monster_visible = math.hypot(
            state.monster.x - state.player.x,
            state.monster.y - state.player.y,
        ) <= max(visible_radius, 2)

        for y in range(len(state.grid)):
            row = []
            for x in range(len(state.grid[0])):
                position = Position(x, y)
                if position == state.player:
                    row.append("@")
                    continue
                if position == state.monster and monster_visible:
                    row.append("M")
                    continue
                if position not in state.explored:
                    row.append(" ")
                    continue
                if position in state.items:
                    row.append("*")
                elif position in state.pickups:
                    row.append("+")
                elif state.grid[y][x] == Tile.EXIT:
                    row.append("E")
                elif state.grid[y][x] == Tile.WALL:
                    row.append("#")
                else:
                    row.append(".")
            print("".join(row))

        print()
        print("@ oyuncu  M canavar  * sigorta  + iksir  E çıkış  # duvar")
        print("Komut: w/a/s/d hareket, f fener, r kosu, e etkileşim, q çıkış")

    def next_floor(self):
        self.floor += 1
        self.new_engine()

    def restart(self):
        self.floor = 1
        self.new_engine()

    def run(self):
        self.engine.start()
        while True:
            self.render()
            state = self.engine.snapshot()

            if state.status == Status.GAME_OVER:
                command = input("Yeniden başlamak için y, çıkmak için q: ").strip().lower()
                if command == "y":
                    self.restart()
                    continue
                if command == "q":
                    break
                continue

            if state.status == Status.ESCAPED:
                if self.floor < self.max_floors:
                    input(f"{self.floor}. kat geçildi. Devam etmek için Enter'a bas...")
                    self.next_floor()
                    continue
                print("TÜM KATLARI KAÇTIIN. Sessiz Kat seni unuttu.")
                input("Çıkmak için Enter'a bas...")
                break

            command = input("Komut: ").strip().lower()
            if command == "q":
                break
            elif command == "w":
                self.engine.move(0, -1)
            elif command == "s":
                self.engine.move(0, 1)
            elif command == "a":
                self.engine.move(-1, 0)
            elif command == "d":
                self.engine.move(1, 0)
            elif command == "f":
                self.engine.toggle_flashlight()
            elif command == "r":
                self.engine.toggle_running()
            elif command == "e":
                self.engine.interact()
            else:
                continue
            self.engine.tick()


def main():
    ConsoleGame().run()


if __name__ == "__main__":
    main()
