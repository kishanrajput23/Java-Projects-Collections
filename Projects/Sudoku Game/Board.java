/**
 * Board - holds the state of one game.
 *
 * puzzle   : the starting numbers (0 = empty)
 * solution : the full correct answer
 * current  : what the player has filled in so far
 * fixed    : true for starting numbers, which the player cannot change
 */
public class Board {

    private final int[][] solution;
    private final int[][] current;
    private final boolean[][] fixed;

    public Board(int[][] puzzle, int[][] solution) {
        this.solution = SudokuSolver.copy(solution);
        this.current = SudokuSolver.copy(puzzle);
        this.fixed = new boolean[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                fixed[r][c] = puzzle[r][c] != 0;
            }
        }
    }

    public boolean isFixed(int row, int col) {
        return fixed[row][col];
    }

    public int getValue(int row, int col) {
        return current[row][col];
    }

    public int getSolutionValue(int row, int col) {
        return solution[row][col];
    }

    /** Sets a player value (0 clears the cell). Fixed cells are ignored. */
    public void setValue(int row, int col, int value) {
        if (!fixed[row][col]) {
            current[row][col] = value;
        }
    }

    /** True if the cell is empty or holds the correct number. */
    public boolean isCorrect(int row, int col) {
        return current[row][col] == 0 || current[row][col] == solution[row][col];
    }

    /** True when every cell is filled with the correct number. */
    public boolean isSolved() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (current[r][c] != solution[r][c]) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Finds the first empty or wrong cell, or returns null if there is none. */
    public int[] findHintCell() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (current[r][c] != solution[r][c]) {
                    return new int[] {r, c};
                }
            }
        }
        return null;
    }
}
