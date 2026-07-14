# 🪢 Hangman Game

A Java console-based implementation of the classic Hangman word guessing game.

## Features

- Random word selection from a built-in word list
- 6 guesses and 4 warnings system
- Tracks available (unused) letters
- Detects repeated guesses and invalid inputs
- Win/lose condition with final word reveal

## How to Play

1. The game picks a random secret word
2. You're shown the word as underscores: `_ _ _ _ _`
3. Guess one letter at a time
4. Each wrong guess costs you a guess; repeated/invalid guesses cost a warning
5. Reveal the full word before running out of guesses to win!

## Tech Stack

- **Language:** Java
- **Concepts:** OOP (Player, WordList, HangmanGame classes), StringBuilder, ArrayList, input validation

## Project Structure

```
HangmanGame/
└── src/
    ├── HangmanGame.java   # Main game logic
    ├── Player.java        # Tracks guesses, warnings, guessed letters
    ├── WordList.java      # Word bank and random selection
    └── practice.java      # Practice/scratch file
```

## How to Run

```bash
cd src
javac HangmanGame.java Player.java WordList.java
java HangmanGame
```

## Author

**Muhammad Zaid** — Cybersecurity Student & Software Developer @ UET Lahore  
[LinkedIn](https://www.linkedin.com/in/muhammad-zaid-066169318/) | [GitHub](https://github.com/muhammad-zaid1507)
