# 🧟 Zombie Survival — Pygame Shooter

A 2D top-down zombie survival shooter built with Python and Pygame. Survive as long as you can — aim with your mouse, shoot zombies, and watch your health.

## Gameplay

- Move your character with **WASD / Arrow keys**
- **Aim with the mouse** — the player rotates to face your cursor
- **Click to shoot** — fire bullets at incoming zombies
- Zombies spawn every 2 seconds and chase the player
- Each zombie killed = +1 score
- Each zombie that reaches you = -1 health
- **10 health points** — game over when they run out
- Press **R** to restart after game over

## Features

- 🎮 Mouse-aimed shooting with directional player rotation
- 🧟 Zombie AI that tracks and chases the player
- 🔫 Bullet physics with off-screen cleanup
- 💥 Collision detection (bullet vs zombie, zombie vs player)
- 🎵 Background music + gunshot sound effects
- 📊 Live score and health display
- 🔄 Restart without closing the window

## Tech Stack

| | |
|---|---|
| Language | Python |
| Library | Pygame |
| Graphics | Custom sprites (PNG assets) |
| Audio | WAV sound effects + BGM |
| Architecture | OOP (Player, Zombie, Bullet classes) |

## Project Structure

```
ZombieSurvival/
├── main.py          # Game loop, spawning, collision, score
├── player.py        # Player movement and rotation logic
├── zombie.py        # Zombie AI and movement
├── bullet.py        # Bullet physics
└── assets/
    ├── bg/          # Background image
    ├── player/      # Player sprite
    ├── zombie/      # Zombie sprite
    ├── sounds/      # Gunshot SFX
    └── sfx/         # Background music
```

## How to Run

### Prerequisites
```bash
pip install pygame
```

### Run
```bash
python main.py
```

## Author

**Muhammad Zaid** — Cybersecurity Student & Software Developer @ UET Lahore  
[LinkedIn](https://www.linkedin.com/in/muhammad-zaid-066169318/) | [GitHub](https://github.com/muhammad-zaid1507)
