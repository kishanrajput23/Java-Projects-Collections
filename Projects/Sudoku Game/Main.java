import javax.swing.SwingUtilities;

/**
 * Starts the Sudoku game.
 *
 * Compile: javac *.java
 * Run    : java Main
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SudokuGUI().setVisible(true));
    }
}
