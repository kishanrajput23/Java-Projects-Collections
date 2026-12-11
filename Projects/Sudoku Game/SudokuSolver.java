/**
 * SudokuSolver - solves a Sudoku grid using backtracking.
 *
 * A grid is a 9x9 int array. 0 means an empty cell.
 * This class is used by the generator (to build and check puzzles)
 * and by the game (for the Hint and Solve buttons).
 */
public class SudokuSolver {

    public static final int SIZE = 9;

    /** Returns true if number n can be placed at (row, col) without breaking the rules. */
    public static boolean isSafe(int[][] grid, int row, int col, int n) {
        for (int i = 0; i < SIZE; i++) {
            // Same row or same column already has n
            if (grid[row][i] == n || grid[i][col] == n) {
                return false;
            }
        }
        // Same 3x3 box already has n
        int boxRow = row - row % 3;
        int boxCol = col - col % 3;
        for (int r = boxRow; r < boxRow + 3; r++) {
            for (int c = boxCol; c < boxCol + 3; c++) {
                if (grid[r][c] == n) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Fills the grid in place. Returns true if a solution was found. */
    public static boolean solve(int[][] grid) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (grid[row][col] == 0) {
                    for (int n = 1; n <= 9; n++) {
                        if (isSafe(grid, row, col, n)) {
                            grid[row][col] = n;
                            if (solve(grid)) {
                                return true;
                            }
                            grid[row][col] = 0; // undo (backtrack)
                        }
                    }
                    return false; // no number fits here
                }
            }
        }
        return true; // no empty cells left
    }

    /**
     * Counts solutions of the grid, stopping early once 'limit' is reached.
     * The generator uses this with limit = 2 to make sure a puzzle has exactly one answer.
     */
    public static int countSolutions(int[][] grid, int limit) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (grid[row][col] == 0) {
                    int count = 0;
                    for (int n = 1; n <= 9 && count < limit; n++) {
                        if (isSafe(grid, row, col, n)) {
                            grid[row][col] = n;
                            count += countSolutions(grid, limit - count);
                            grid[row][col] = 0;
                        }
                    }
                    return count;
                }
            }
        }
        return 1; // grid is full, so this is one complete solution
    }

    /** Returns a deep copy of a grid. */
    public static int[][] copy(int[][] grid) {
        int[][] result = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            result[r] = grid[r].clone();
        }
        return result;
    }
}
