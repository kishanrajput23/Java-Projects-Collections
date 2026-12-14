import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * SudokuGUI - the game window (Swing).
 *
 * Top bar   : difficulty, New Game, Hint, Solve
 * Middle    : the 9x9 grid of cells
 * Bottom bar: timer, mistakes, hints used
 */
public class SudokuGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    // Colours
    private static final Color FIXED_BG = new Color(230, 230, 230);
    private static final Color EMPTY_BG = Color.WHITE;
    private static final Color HIGHLIGHT_BG = new Color(220, 235, 255);
    private static final Color SELECTED_BG = new Color(187, 222, 251);
    private static final Color PLAYER_TEXT = new Color(25, 90, 200);
    private static final Color WRONG_TEXT = new Color(210, 30, 30);
    private static final Color HINT_TEXT = new Color(30, 140, 60);

    private final JTextField[][] cells = new JTextField[9][9];
    private final JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());
    private final JLabel timerLabel = new JLabel("Time: 00:00");
    private final JLabel mistakesLabel = new JLabel("Mistakes: 0");
    private final JLabel hintsLabel = new JLabel("Hints: 0");

    private final SudokuGenerator generator = new SudokuGenerator();
    private Board board;
    private Timer timer;
    private int seconds;
    private int mistakes;
    private int hintsUsed;
    private boolean gameOver;
    private boolean updating; // true while the program (not the player) changes a cell

    public SudokuGUI() {
        super("Sudoku Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 8));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildGrid(), BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);

        timer = new Timer(1000, e -> {
            seconds++;
            timerLabel.setText("Time: " + formatTime(seconds));
        });

        startNewGame();
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // ---------- Building the window ----------

    private JPanel buildTopBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));

        JButton newGameButton = new JButton("New Game");
        JButton hintButton = new JButton("Hint");
        JButton solveButton = new JButton("Solve");

        newGameButton.addActionListener(e -> startNewGame());
        hintButton.addActionListener(e -> giveHint());
        solveButton.addActionListener(e -> solveAll());

        panel.add(new JLabel("Level:"));
        panel.add(difficultyBox);
        panel.add(newGameButton);
        panel.add(hintButton);
        panel.add(solveButton);
        return panel;
    }

    private JPanel buildGrid() {
        JPanel grid = new JPanel(new GridLayout(9, 9));
        grid.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        Font font = new Font("SansSerif", Font.BOLD, 22);

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                JTextField cell = new JTextField();
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                cell.setFont(font);
                cell.setPreferredSize(new java.awt.Dimension(50, 50));
                cell.setBorder(cellBorder(r, c));

                final int row = r;
                final int col = c;
                ((AbstractDocument) cell.getDocument()).setDocumentFilter(new CellFilter(row, col));
                cell.addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        highlight(row, col);
                    }
                });

                cells[r][c] = cell;
                grid.add(cell);
            }
        }
        JPanel wrapper = new JPanel();
        wrapper.add(grid);
        return wrapper;
    }

    private JPanel buildBottomBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 6));
        panel.add(timerLabel);
        panel.add(mistakesLabel);
        panel.add(hintsLabel);
        return panel;
    }

    /** Thicker lines between the 3x3 boxes. */
    private Border cellBorder(int r, int c) {
        int top = (r % 3 == 0) ? 2 : 1;
        int left = (c % 3 == 0) ? 2 : 1;
        int bottom = (r == 8) ? 2 : 0;
        int right = (c == 8) ? 2 : 0;
        return BorderFactory.createMatteBorder(top, left, bottom, right, Color.DARK_GRAY);
    }

    // ---------- Game actions ----------

    private void startNewGame() {
        Difficulty level = (Difficulty) difficultyBox.getSelectedItem();
        board = generator.generate(level);
        seconds = 0;
        mistakes = 0;
        hintsUsed = 0;
        gameOver = false;
        timerLabel.setText("Time: 00:00");
        mistakesLabel.setText("Mistakes: 0");
        hintsLabel.setText("Hints: 0");

        updating = true;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                JTextField cell = cells[r][c];
                int value = board.getValue(r, c);
                cell.setText(value == 0 ? "" : String.valueOf(value));
                cell.setEditable(!board.isFixed(r, c));
                cell.setForeground(board.isFixed(r, c) ? Color.BLACK : PLAYER_TEXT);
            }
        }
        updating = false;
        clearHighlight();
        timer.restart();
    }

    /** Fills one empty or wrong cell with the correct number. */
    private void giveHint() {
        if (gameOver) {
            return;
        }
        int[] cell = board.findHintCell();
        if (cell == null) {
            return;
        }
        int r = cell[0];
        int c = cell[1];
        int answer = board.getSolutionValue(r, c);
        board.setValue(r, c, answer);

        updating = true;
        cells[r][c].setText(String.valueOf(answer));
        cells[r][c].setForeground(HINT_TEXT);
        updating = false;

        hintsUsed++;
        hintsLabel.setText("Hints: " + hintsUsed);
        cells[r][c].requestFocusInWindow();
        checkWin();
    }

    /** Shows the full answer and ends the game. */
    private void solveAll() {
        if (gameOver) {
            return;
        }
        updating = true;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board.getValue(r, c) != board.getSolutionValue(r, c)) {
                    int answer = board.getSolutionValue(r, c);
                    board.setValue(r, c, answer);
                    cells[r][c].setText(String.valueOf(answer));
                    cells[r][c].setForeground(HINT_TEXT);
                }
                cells[r][c].setEditable(false);
            }
        }
        updating = false;
        endGame();
    }

    /** Called whenever the player types or deletes a number. */
    private void onPlayerInput(int r, int c, int value) {
        board.setValue(r, c, value);
        JTextField cell = cells[r][c];
        if (value != 0 && !board.isCorrect(r, c)) {
            cell.setForeground(WRONG_TEXT);
            mistakes++;
            mistakesLabel.setText("Mistakes: " + mistakes);
        } else {
            cell.setForeground(PLAYER_TEXT);
        }
        checkWin();
    }

    private void checkWin() {
        if (!gameOver && board.isSolved()) {
            endGame();
            JOptionPane.showMessageDialog(this,
                    "You solved it!\nTime: " + formatTime(seconds)
                            + "\nMistakes: " + mistakes
                            + "\nHints used: " + hintsUsed,
                    "Well done", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void endGame() {
        gameOver = true;
        timer.stop();
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                cells[r][c].setEditable(false);
            }
        }
    }

    // ---------- Highlighting ----------

    /** Highlights the row, column and box of the selected cell. */
    private void highlight(int row, int col) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                boolean sameBox = r / 3 == row / 3 && c / 3 == col / 3;
                Color bg = board.isFixed(r, c) ? FIXED_BG : EMPTY_BG;
                if (r == row || c == col || sameBox) {
                    bg = HIGHLIGHT_BG;
                }
                if (r == row && c == col) {
                    bg = SELECTED_BG;
                }
                cells[r][c].setBackground(bg);
            }
        }
    }

    private void clearHighlight() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                cells[r][c].setBackground(board.isFixed(r, c) ? FIXED_BG : EMPTY_BG);
            }
        }
    }

    private static String formatTime(int totalSeconds) {
        return String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    // ---------- Input filter ----------

    /**
     * Allows only one digit 1-9 per cell. Typing a new digit replaces the old one.
     * Every change made by the player is passed to onPlayerInput().
     */
    private class CellFilter extends DocumentFilter {
        private final int row;
        private final int col;

        CellFilter(int row, int col) {
            this.row = row;
            this.col = col;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, text, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (updating) {
                super.replace(fb, offset, length, text, attrs);
                return;
            }
            if (text == null || text.isEmpty()) {
                super.replace(fb, offset, length, text, attrs);
                return;
            }
            char ch = text.charAt(text.length() - 1);
            if (ch < '1' || ch > '9') {
                return; // ignore anything that is not 1-9
            }
            fb.replace(0, fb.getDocument().getLength(), String.valueOf(ch), attrs);
            onPlayerInput(row, col, ch - '0');
        }

        @Override
        public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
            super.remove(fb, offset, length);
            if (!updating) {
                onPlayerInput(row, col, 0);
            }
        }
    }
}
