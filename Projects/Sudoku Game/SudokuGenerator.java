import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * SudokuGenerator - creates a new random puzzle every game.
 *
 * Step 1: Fill an empty 9x9 grid completely, trying numbers in random order.
 * Step 2: Remove cells one by one in random order. After each removal,
 *         check the puzzle still has exactly ONE solution. If not, put the number back.
 */
public class SudokuGenerator {

    private final Random random;

    public SudokuGenerator() {
        this(new Random());
    }

    public SudokuGenerator(Random random) {
        this.random = random;
    }

    /** Builds a new Board (puzzle + solution) for the chosen difficulty. */
    public Board generate(Difficulty difficulty) {
        int[][] solution = new int[SudokuSolver.SIZE][SudokuSolver.SIZE];
        fillRandom(solution);

        int[][] puzzle = SudokuSolver.copy(solution);
        removeCells(puzzle, difficulty.getCellsToRemove());

        return new Board(puzzle, solution);
    }

    /** Step 1: randomized backtracking that fills the whole grid. */
    private boolean fillRandom(int[][] grid) {
        for (int row = 0; row < SudokuSolver.SIZE; row++) {
            for (int col = 0; col < SudokuSolver.SIZE; col++) {
                if (grid[row][col] == 0) {
                    List<Integer> numbers = new ArrayList<>();
                    for (int n = 1; n <= 9; n++) {
                        numbers.add(n);
                    }
                    Collections.shuffle(numbers, random);

                    for (int n : numbers) {
                        if (SudokuSolver.isSafe(grid, row, col, n)) {
                            grid[row][col] = n;
                            if (fillRandom(grid)) {
                                return true;
                            }
                            grid[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    /** Step 2: remove up to 'target' cells while keeping a unique solution. */
    private void removeCells(int[][] grid, int target) {
        List<Integer> cells = new ArrayList<>();
        for (int i = 0; i < 81; i++) {
            cells.add(i);
        }
        Collections.shuffle(cells, random);

        int removed = 0;
        for (int index : cells) {
            if (removed >= target) {
                break;
            }
            int row = index / 9;
            int col = index % 9;
            int backup = grid[row][col];
            grid[row][col] = 0;

            if (SudokuSolver.countSolutions(grid, 2) != 1) {
                grid[row][col] = backup; // more than one answer, so keep this number
            } else {
                removed++;
            }
        }
    }
}
