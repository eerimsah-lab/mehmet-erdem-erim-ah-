import math
import random
import tkinter as tk

try:
    import winsound
except ImportError:
    winsound = None

try:
    from .game_engine import HorrorGameEngine, Position, Status, Tile
except ImportError:
    from game_engine import HorrorGameEngine, Position, Status, Tile


BACKGROUND = "#050508"
PANEL = "#0A0A0F"
BUTTON = "#26262E"
TEXT = "#ECEFF1"
MUTED = "#B0BEC5"
RED = "#EF5350"
GREEN = "#69F0AE"
YELLOW = "#FFD54F"
PALE_YELLOW = "#FFF9C4"
PURPLE = "#B388FF"
CYAN = "#80D8FF"
ORANGE = "#FF8A65"


class HorrorGameApp:
    def __init__(self, root):
        self.root = root
        self.root.title("Sessiz Kat")
        self.root.geometry("1100x700")
        self.root.minsize(900, 600)
        self.root.configure(bg=BACKGROUND)
        self.floor = 1
        self.max_floors = 5
        self.engine = HorrorGameEngine.create_default(difficulty=self.floor)
        self.after_id = None
        self.root.protocol("WM_DELETE_WINDOW", self.on_close)
        self.root.bind("<Key>", self.on_key)
        self.show_start()

    def clear(self):
        if self.after_id is not None:
            self.root.after_cancel(self.after_id)
            self.after_id = None
        for widget in self.root.winfo_children():
            widget.destroy()

    def show_start(self):
        self.clear()
        frame = tk.Frame(self.root, bg=BACKGROUND)
        frame.pack(expand=True, fill="both")
        tk.Label(frame, text="SESSİZ KAT", font=("Arial", 36, "bold"), fg=RED, bg=BACKGROUND).pack(pady=(80, 20))
        tk.Label(
            frame,
            text="Dinleyici kördür; seni sesinle bulur.",
            font=("Arial", 16),
            fg=TEXT,
            bg=BACKGROUND,
        ).pack(pady=6)
        tk.Label(
            frame,
            text="5 katı geç. Her katta üç sigorta topla; pil ve iksir ara.",
            font=("Arial", 14),
            fg=MUTED,
            bg=BACKGROUND,
        ).pack(pady=6)
        tk.Label(
            frame,
            text="WASD / ok tuşları: hareket  •  F: fener  •  R: koş  •  E: etkileşim",
            font=("Arial", 12),
            fg=CYAN,
            bg=BACKGROUND,
        ).pack(pady=18)
        tk.Button(
            frame,
            text="BAŞLA",
            command=self.start_game,
            bg=BUTTON,
            fg=TEXT,
            activebackground="#3A3A46",
            activeforeground=TEXT,
            relief="flat",
            font=("Arial", 14, "bold"),
            width=16,
        ).pack(pady=20)

    def start_game(self):
        self.engine.start()
        self.play_sound(440)
        self.show_game()

    def show_game(self):
        self.clear()
        self.hud_labels = {}
        hud = tk.Frame(self.root, bg=PANEL)
        hud.pack(fill="x", padx=8, pady=8)
        for key, label, color in [
            ("health", "CAN", RED),
            ("sanity", "AKIL", PURPLE),
            ("battery", "PİL", YELLOW),
            ("fuses", "SİGORTA", GREEN),
            ("floor", "KAT", CYAN),
            ("mode", "MOD", CYAN),
        ]:
            cell = tk.Frame(hud, bg=PANEL)
            cell.pack(side="left", padx=12)
            tk.Label(cell, text=label, font=("Arial", 9), fg="gray", bg=PANEL).pack()
            value = tk.Label(cell, text="", font=("Arial", 12, "bold"), fg=color, bg=PANEL)
            value.pack()
            self.hud_labels[key] = value

        self.message_label = tk.Label(self.root, text="", font=("Arial", 12), fg=PALE_YELLOW, bg=BACKGROUND)
        self.message_label.pack(pady=4)
        self.canvas = tk.Canvas(self.root, bg=BACKGROUND, highlightthickness=0)
        self.canvas.pack(fill="both", expand=True)

        controls = tk.Frame(self.root, bg=BACKGROUND)
        controls.pack(fill="x", pady=8)
        move_pad = tk.Frame(controls, bg=BACKGROUND)
        move_pad.pack(side="left", padx=12)
        self.make_button(move_pad, "↑", lambda: self.move(0, -1)).pack()
        row = tk.Frame(move_pad, bg=BACKGROUND)
        row.pack()
        for text, dx, dy in [("←", -1, 0), ("↓", 0, 1), ("→", 1, 0)]:
            self.make_button(row, text, lambda dx=dx, dy=dy: self.move(dx, dy)).pack(side="left")

        actions = tk.Frame(controls, bg=BACKGROUND)
        actions.pack(side="right", padx=12)
        self.flashlight_button = self.make_button(actions, "", self.toggle_flashlight)
        self.flashlight_button.pack(fill="x", pady=2)
        self.running_button = self.make_button(actions, "", self.toggle_running)
        self.running_button.pack(fill="x", pady=2)
        self.make_button(actions, "ETKİLEŞİM", self.interact).pack(fill="x", pady=2)

        self.render()
        self.schedule_tick()

    def make_button(self, parent, text, command):
        return tk.Button(
            parent,
            text=text,
            command=command,
            bg=BUTTON,
            fg=TEXT,
            activebackground="#3A3A46",
            activeforeground=TEXT,
            relief="flat",
            font=("Arial", 11, "bold"),
            width=12,
        )

    def schedule_tick(self):
        if self.engine.status == Status.PLAYING:
            self.after_id = self.root.after(300, self.game_tick)

    def game_tick(self):
        self.after_id = None
        if self.engine.status != Status.PLAYING:
            return
        previous_health = self.engine.health
        self.engine.tick()
        if self.engine.health < previous_health:
            self.play_sound(100)
        if self.engine.status == Status.ESCAPED and self.floor < self.max_floors:
            self.show_floor_clear()
            return
        if self.engine.status in (Status.GAME_OVER, Status.ESCAPED):
            self.show_end()
            return
        self.render()
        self.schedule_tick()

    def render(self):
        state = self.engine.snapshot()
        self.hud_labels["health"].config(text=str(state.health))
        self.hud_labels["sanity"].config(text=str(state.sanity))
        self.hud_labels["battery"].config(text=str(state.battery))
        self.hud_labels["fuses"].config(text=f"{state.fuses}/{state.total_fuses}")
        self.hud_labels["floor"].config(text=f"{self.floor}/{self.max_floors}")
        self.hud_labels["mode"].config(text="KOŞU" if state.running else "SESSİZ")
        self.message_label.config(text=state.message)
        self.flashlight_button.config(text="FENERİ KAPAT" if state.flashlight_on else "FENERİ AÇ")
        self.running_button.config(text="SESSİZ YÜRÜ" if state.running else "KOŞ")
        self.draw_map(state)

    def draw_map(self, state):
        self.canvas.update_idletasks()
        width = max(self.canvas.winfo_width(), 1)
        height = max(self.canvas.winfo_height(), 1)
        columns = len(state.grid[0])
        rows = len(state.grid)
        tile_size = height / 9
        map_width = columns * tile_size
        map_height = rows * tile_size
        desired_camera_x = (state.player.x + 0.5) * tile_size - width / 2
        desired_camera_y = (state.player.y + 0.5) * tile_size - height / 2
        if map_width > width:
            camera_x = min(max(desired_camera_x, 0), map_width - width)
        else:
            camera_x = (width - map_width) / 2
        if map_height > height:
            camera_y = min(max(desired_camera_y, 0), map_height - height)
        else:
            camera_y = (height - map_height) / 2
        visible_radius = 6 if state.flashlight_on else 2.5
        self.canvas.delete("all")

        for y in range(rows):
            for x in range(columns):
                position = Position(x, y)
                if position not in state.explored:
                    continue
                screen_x = x * tile_size - camera_x
                screen_y = y * tile_size - camera_y
                if screen_x < -tile_size or screen_y < -tile_size or screen_x > width or screen_y > height:
                    continue
                visible = math.hypot(x - state.player.x, y - state.player.y) <= visible_radius
                tile = state.grid[y][x]
                if tile == Tile.WALL:
                    color = "#17171D" if visible else "#0D0D12"
                elif tile == Tile.FLOOR:
                    color = "#24242C" if visible else "#121216"
                elif state.fuses == state.total_fuses:
                    color = "#1B5E20" if visible else "#0D2818"
                else:
                    color = "#4A1515" if visible else "#210A0A"
                self.canvas.create_rectangle(
                    screen_x,
                    screen_y,
                    screen_x + tile_size,
                    screen_y + tile_size,
                    fill=color,
                    outline="",
                )
                if tile == Tile.EXIT:
                    self.canvas.create_rectangle(
                        screen_x + 2,
                        screen_y + 2,
                        screen_x + tile_size - 2,
                        screen_y + tile_size - 2,
                        outline=GREEN if state.fuses == state.total_fuses else RED,
                        width=2,
                    )

        def center(position):
            return (
                (position.x + 0.5) * tile_size - camera_x,
                (position.y + 0.5) * tile_size - camera_y,
            )

        player_center = center(state.player)
        if state.noise_radius > 0:
            radius = state.noise_radius * tile_size
            self.canvas.create_oval(
                player_center[0] - radius,
                player_center[1] - radius,
                player_center[0] + radius,
                player_center[1] + radius,
                outline="#665500",
                width=2,
            )

        for item in state.items:
            if item in state.explored:
                item_center = center(item)
                radius = tile_size * 0.18
                self.canvas.create_oval(
                    item_center[0] - radius,
                    item_center[1] - radius,
                    item_center[0] + radius,
                    item_center[1] + radius,
                    fill=YELLOW,
                    outline="",
                )

        for pickup in state.pickups:
            if pickup in state.explored:
                pickup_center = center(pickup)
                radius = tile_size * 0.16
                self.canvas.create_oval(
                    pickup_center[0] - radius,
                    pickup_center[1] - radius,
                    pickup_center[0] + radius,
                    pickup_center[1] + radius,
                    fill=CYAN,
                    outline="",
                )
                inner_radius = tile_size * 0.07
                self.canvas.create_oval(
                    pickup_center[0] - inner_radius,
                    pickup_center[1] - inner_radius,
                    pickup_center[0] + inner_radius,
                    pickup_center[1] + inner_radius,
                    fill=TEXT,
                    outline="",
                )

        monster_distance = math.hypot(state.monster.x - state.player.x, state.monster.y - state.player.y)
        if monster_distance <= visible_radius or monster_distance <= 2:
            monster_center = center(state.monster)
            radius = tile_size * 0.36
            self.canvas.create_oval(
                monster_center[0] - radius,
                monster_center[1] - radius,
                monster_center[0] + radius,
                monster_center[1] + radius,
                fill="#B71C1C",
                outline="",
            )
            for offset in (-0.12, 0.12):
                eye_x = monster_center[0] + offset * tile_size
                eye_y = monster_center[1] - 0.08 * tile_size
                eye_radius = tile_size * 0.06
                self.canvas.create_oval(
                    eye_x - eye_radius,
                    eye_y - eye_radius,
                    eye_x + eye_radius,
                    eye_y + eye_radius,
                    fill="#FFEA00",
                    outline="",
                )

        player_radius = tile_size * 0.28
        self.canvas.create_oval(
            player_center[0] - player_radius,
            player_center[1] - player_radius,
            player_center[0] + player_radius,
            player_center[1] + player_radius,
            fill=TEXT,
            outline="",
        )
        inner_radius = tile_size * 0.12
        self.canvas.create_oval(
            player_center[0] - inner_radius,
            player_center[1] - inner_radius,
            player_center[0] + inner_radius,
            player_center[1] + inner_radius,
            fill="#37474F",
            outline="",
        )

    def move(self, dx, dy):
        if self.engine.status != Status.PLAYING:
            return
        self.engine.move(dx, dy)
        self.render()

    def toggle_flashlight(self):
        if self.engine.status != Status.PLAYING:
            return
        self.engine.toggle_flashlight()
        self.play_sound(600)
        self.render()

    def toggle_running(self):
        if self.engine.status != Status.PLAYING:
            return
        self.engine.toggle_running()
        self.render()

    def interact(self):
        if self.engine.status != Status.PLAYING:
            return
        self.engine.interact()
        if self.engine.status == Status.ESCAPED:
            self.play_sound(880)
            if self.floor < self.max_floors:
                self.show_floor_clear()
            else:
                self.show_end()
        else:
            self.render()

    def show_floor_clear(self):
        self.clear()
        frame = tk.Frame(self.root, bg=BACKGROUND)
        frame.pack(expand=True, fill="both")
        tk.Label(
            frame,
            text=f"{self.floor}. KAT GEÇİLDİ",
            font=("Arial", 34, "bold"),
            fg=GREEN,
            bg=BACKGROUND,
        ).pack(pady=(100, 20))
        tk.Label(
            frame,
            text="Sonraki kat daha tehlikeli. Pil ve iksirlerini topla.",
            font=("Arial", 16),
            fg=TEXT,
            bg=BACKGROUND,
        ).pack(pady=10)
        tk.Button(
            frame,
            text="SONRAKİ KAT",
            command=self.next_floor,
            bg=BUTTON,
            fg=TEXT,
            activebackground="#3A3A46",
            activeforeground=TEXT,
            relief="flat",
            font=("Arial", 14, "bold"),
            width=18,
        ).pack(pady=20)

    def next_floor(self):
        self.floor += 1
        self.engine = HorrorGameEngine.create_default(
            random.randint(0, 2**31 - 1),
            difficulty=self.floor,
        )
        self.engine.start()
        self.show_game()

    def show_end(self):
        self.clear()
        escaped = self.engine.status == Status.ESCAPED
        frame = tk.Frame(self.root, bg=BACKGROUND)
        frame.pack(expand=True, fill="both")
        tk.Label(
            frame,
            text="TÜM KATLARI KAÇTIIN" if escaped else "OYUN BİTTİ",
            font=("Arial", 34, "bold"),
            fg=GREEN if escaped else RED,
            bg=BACKGROUND,
        ).pack(pady=(100, 20))
        tk.Label(frame, text=self.engine.message, font=("Arial", 16), fg=TEXT, bg=BACKGROUND).pack(pady=10)
        tk.Button(
            frame,
            text="YENİDEN BAŞLA",
            command=self.restart,
            bg=BUTTON,
            fg=TEXT,
            activebackground="#3A3A46",
            activeforeground=TEXT,
            relief="flat",
            font=("Arial", 14, "bold"),
            width=18,
        ).pack(pady=20)

    def restart(self):
        self.floor = 1
        self.engine = HorrorGameEngine.create_default(
            random.randint(0, 2**31 - 1),
            difficulty=self.floor,
        )
        self.engine.start()
        self.show_game()

    def on_key(self, event):
        key = event.keysym
        if key in ("Up", "w", "W"):
            self.move(0, -1)
        elif key in ("Down", "s", "S"):
            self.move(0, 1)
        elif key in ("Left", "a", "A"):
            self.move(-1, 0)
        elif key in ("Right", "d", "D"):
            self.move(1, 0)
        elif key in ("f", "F"):
            self.toggle_flashlight()
        elif key in ("r", "R"):
            self.toggle_running()
        elif key in ("e", "E"):
            self.interact()
        elif key == "Return":
            if self.engine.status == Status.READY:
                self.start_game()
            elif self.engine.status == Status.GAME_OVER:
                self.restart()
            elif self.engine.status == Status.ESCAPED:
                if self.floor < self.max_floors:
                    self.next_floor()
                else:
                    self.restart()

    def play_sound(self, frequency):
        if winsound is not None:
            try:
                winsound.Beep(frequency, 120)
            except Exception:
                pass

    def on_close(self):
        if self.after_id is not None:
            self.root.after_cancel(self.after_id)
        self.root.destroy()


def main():
    root = tk.Tk()
    HorrorGameApp(root)
    root.mainloop()


if __name__ == "__main__":
    main()
