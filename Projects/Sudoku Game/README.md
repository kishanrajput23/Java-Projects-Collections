# Sudoku Game (Java Swing)

A playable Sudoku game with a desktop window. Every game is a new random puzzle.

> The repo already has `JavaCodes/SudokuSolver.java` and `SudokuPuzzle.java`, which solve one fixed board in the console.
> This project is a **playable game**: it generates new puzzles, has difficulty levels, and lets you play in a GUI.

## Features

- **New puzzle every game**: a random full board is built with backtracking, then numbers are removed.
- **Always one answer**: after each removal the generator checks that the puzzle still has exactly one solution.
- **Three levels**: Easy (36 empty cells), Medium (46), Hard (54).
- **Mistake checking**: a wrong number turns red and adds to the mistake count.
- **Locked starting numbers**: the given numbers (grey cells) can't be changed.
- **Row / column / box highlight** for the selected cell.
- **Hint** fills one empty or wrong cell; **Solve** shows the full answer.
- **Timer**, plus a win message showing your time, mistakes and hints used.

## How to run

You need Java 8 or newer.

```bash
cd "Sudoku Game"
javac *.java
java Main
```

## How to play

1. Choose a level and click **New Game**.
2. Click an empty (white) cell and type a number from 1 to 9. Backspace clears it.
3. Each row, each column and each 3x3 box must contain 1-9 exactly once.
4. Fill every cell correctly to win.

## Files

| File | What it does |
|------|--------------|
| `Main.java` | Starts the game |
| `SudokuGUI.java` | The Swing window: grid, buttons, timer, input checking |
| `Board.java` | Game state: starting numbers, player's numbers, the solution |
| `SudokuGenerator.java` | Builds a random full board and removes numbers (keeping one solution) |
| `SudokuSolver.java` | Backtracking: `isSafe`, `solve`, `countSolutions` |
| `Difficulty.java` | Easy / Medium / Hard and how many cells each removes |

## How the generator works

1. **Fill**: go cell by cell, try 1-9 in random order, and keep a number if it doesn't repeat in its row, column or box. If a cell has no valid number, go back one step (backtracking).
2. **Remove**: take the cells in random order and empty them one at a time. After each one, count the solutions (stopping at 2). If there's more than one, put the number back.
