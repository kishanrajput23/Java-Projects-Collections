/**
 * Difficulty levels. Each level decides how many cells are removed
 * from a full board to make the puzzle. More removed = harder.
 */
public enum Difficulty {
    EASY("Easy", 36),
    MEDIUM("Medium", 46),
    HARD("Hard", 54);

    private final String label;
    private final int cellsToRemove;

    Difficulty(String label, int cellsToRemove) {
        this.label = label;
        this.cellsToRemove = cellsToRemove;
    }

    public int getCellsToRemove() {
        return cellsToRemove;
    }

    @Override
    public String toString() {
        return label;
    }
}
