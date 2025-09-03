package org.example.sudoku.ui;

import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.example.sudoku.model.SudokuGenerator;
import org.example.sudoku.model.SudokuPuzzle;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class SudokuFrame extends JFrame {

    private static final int GRID_SIZE = 9;
    private static final Font FONT_NUMBERS = new Font("Monospaced", Font.BOLD, 20);
    private static final Font FONT_PREFILLED = new Font("Monospaced", Font.BOLD, 22);
    private static final Color COLOR_PREFILLED = new Color(220, 220, 220);
    private static final Color COLOR_CONFLICT = new Color(255, 105, 105);
    private static final Color COLOR_DEFAULT = Color.BLACK;
    private static final Color COLOR_HIGHLIGHT = new Color(200, 225, 255);
    private static final Color COLOR_GROUP_COMPLETE = new Color(140, 255, 140);
    private static final Color COLOR_CORRECT_GUESS = new Color(0, 150, 0);

    private final PencilMarkCell[][] cells = new PencilMarkCell[GRID_SIZE][GRID_SIZE];
    private SudokuPuzzle puzzle;
    private JComboBox<SudokuGenerator.Difficulty> difficultySelector;
    private javax.swing.Timer gameTimer;
    private long startTime;
    private JLabel timerLabel;
    private JToggleButton pencilModeButton;
    private static final Color COLOR_HINT = Color.BLUE;
    private PencilMarkCell currentFocusedCell = null;
    private Color originalFocusedCellColor = null;

    public SudokuFrame() {
        super("Sudoku");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        timerLabel = new JLabel("Tempo: 00:00");
        timerLabel.setFont(FONT_NUMBERS.deriveFont(Font.PLAIN, 16f));
        statusPanel.add(timerLabel);
        add(statusPanel, BorderLayout.NORTH);

        JPanel boardPanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE));
        add(boardPanel, BorderLayout.CENTER);

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                cells[row][col] = new PencilMarkCell();

                int top = (row % 3 == 0) ? 3 : 1;
                int left = (col % 3 == 0) ? 3 : 1;
                int bottom = (row == GRID_SIZE - 1) ? 3 : 1;
                int right = (col == GRID_SIZE - 1) ? 3 : 1;
                Border border = BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK);
                cells[row][col].setBorder(border);

                cells[row][col].setFocusable(true);
                boardPanel.add(cells[row][col]);

                final int finalRow = row;
                final int finalCol = col;

                cells[row][col].addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        PencilMarkCell newFocusedCell = (PencilMarkCell) e.getSource();

                        if (currentFocusedCell != null && currentFocusedCell != newFocusedCell) {
                            currentFocusedCell.setBackground(originalFocusedCellColor);
                        }

                        if (newFocusedCell.isEditable()) {
                            currentFocusedCell = newFocusedCell;
                            originalFocusedCellColor = newFocusedCell.getBackground();
                            newFocusedCell.setBackground(COLOR_HIGHLIGHT);
                        } else {
                            currentFocusedCell = null;
                            originalFocusedCellColor = null;
                        }
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        if (currentFocusedCell != null && !(e.getOppositeComponent() instanceof PencilMarkCell)) {
                            currentFocusedCell.setBackground(originalFocusedCellColor);
                            currentFocusedCell = null;
                            originalFocusedCellColor = null;
                        }
                    }
                });

                cells[row][col].addKeyListener(new KeyAdapter() {
                    @Override
                    public void keyPressed(KeyEvent e) {
                        handleInput(e, finalRow, finalCol);
                    }
                });

                cells[row][col].addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mousePressed(java.awt.event.MouseEvent e) {
                        ((PencilMarkCell) e.getSource()).requestFocusInWindow();
                    }
                });
            }
        }

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        difficultySelector = new JComboBox<>(SudokuGenerator.Difficulty.values());
        JButton btnNewGame = new JButton("Novo Jogo");
        pencilModeButton = new JToggleButton("Anotação");
        JButton btnReset = new JButton("Resetar");
        JButton btnHint = new JButton("Dica");
        JButton btnCheck = new JButton("Verificar");

        controlPanel.add(new JLabel("Dificuldade:"));
        controlPanel.add(difficultySelector);
        controlPanel.add(pencilModeButton);
        controlPanel.add(btnNewGame);
        controlPanel.add(btnReset);
        controlPanel.add(btnHint);
        controlPanel.add(btnCheck);
        add(controlPanel, BorderLayout.SOUTH);

        gameTimer = new javax.swing.Timer(1000, e -> {
            updateTimer();
            refreshCellColors();
        });

        btnNewGame.addActionListener(e -> startNewGame());
        btnReset.addActionListener(e -> resetBoard());
        btnHint.addActionListener(e -> giveHint());
        btnCheck.addActionListener(e -> checkSolution());

        startNewGame();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void startNewGame() {
        resetTimer();

        SudokuGenerator.Difficulty selectedDifficulty = (SudokuGenerator.Difficulty) difficultySelector.getSelectedItem();
        this.puzzle = SudokuGenerator.generate(selectedDifficulty);

        printSolution();

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                PencilMarkCell cell = cells[row][col];

                int puzzleValue = puzzle.getPuzzleValue(row, col);
                if (puzzleValue != 0) {
                    cell.setEditable(false);
                    cell.setFinalValue(puzzleValue, COLOR_DEFAULT, COLOR_PREFILLED, FONT_PREFILLED);
                } else {
                    cell.setEditable(true);
                    cell.clear(true);
                }
            }
        }

        startTimer();
    }

    private void resetBoard() {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                PencilMarkCell cell = cells[row][col];
                if (cell.isEditable()) {
                    cell.clear(true);
                }
            }
        }
    }

    private void giveHint() {
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                PencilMarkCell cell = cells[r][c];
                if (cell.isEditable() && cell.getFinalValue() == 0) {
                    int singleCandidate = 0;
                    int candidateCount = 0;
                    for (int num = 1; num <= 9; num++) {
                        if (isSafeToPlace(r, c, num)) {
                            candidateCount++;
                            singleCandidate = num;
                        }
                    }

                    if (candidateCount == 1) {
                        cell.setEditable(false);
                        cell.setFinalValue(singleCandidate, COLOR_HINT, COLOR_PREFILLED, FONT_PREFILLED);
                        JOptionPane.showMessageDialog(this, "Dica Lógica: A célula na linha " + (r + 1) + ", coluna " + (c + 1) + " só pode ser " + singleCandidate + "!", "Dica", JOptionPane.INFORMATION_MESSAGE);
                        refreshCellColors();
                        return;
                    }
                }
            }
        }

        java.util.List<Point> emptyCells = IntStream.range(0, GRID_SIZE * GRID_SIZE)
                .filter(i -> cells[i / GRID_SIZE][i % GRID_SIZE].isEditable() && cells[i / GRID_SIZE][i % GRID_SIZE].getFinalValue() == 0)
                .mapToObj(i -> new Point(i % GRID_SIZE, i / GRID_SIZE))
                .collect(Collectors.toList());

        if (!emptyCells.isEmpty()) {
            java.util.Collections.shuffle(emptyCells);
            Point randomCellPos = emptyCells.get(0);
            int r = randomCellPos.y;
            int c = randomCellPos.x;

            PencilMarkCell hintCell = cells[r][c];
            int solutionValue = puzzle.getSolutionValue(r, c);

            hintCell.setEditable(false);
            hintCell.setFinalValue(solutionValue, COLOR_HINT, COLOR_PREFILLED, FONT_PREFILLED);
            JOptionPane.showMessageDialog(this, "Dica: Revelando a resposta para a célula na linha " + (r + 1) + ", coluna " + (c + 1) + ".", "Dica", JOptionPane.INFORMATION_MESSAGE);
            refreshCellColors();
        } else {
            JOptionPane.showMessageDialog(this, "Não há mais dicas disponíveis.", "Dica", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void updateTimer() {
        long elapsed = System.currentTimeMillis() - startTime;
        long seconds = (elapsed / 1000) % 60;
        long minutes = (elapsed / (1000 * 60)) % 60;
        timerLabel.setText(String.format("Tempo: %02d:%02d", minutes, seconds));
    }

    private void startTimer() {
        startTime = System.currentTimeMillis();
        gameTimer.start();
    }

    private void stopTimer() {
        gameTimer.stop();
    }

    private void resetTimer() {
        stopTimer();
        timerLabel.setText("Tempo: 00:00");
    }

    private void handleInput(KeyEvent e, int row, int col) {
        PencilMarkCell cell = cells[row][col];
        if (!cell.isEditable()) {
            handleArrowNavigation(e, row, col);
            return;
        }

        char keyChar = e.getKeyChar();
        if (keyChar >= '1' && keyChar <= '9') {
            int number = Character.getNumericValue(keyChar);
            if (pencilModeButton.isSelected()) {
                cell.togglePencilMark(number);
            } else {
                cell.setFinalValue(number, COLOR_DEFAULT, cell.getBackground(), FONT_NUMBERS);
            }
        } else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE || e.getKeyCode() == KeyEvent.VK_DELETE) {
            cell.clear(false);
        } else {
            handleArrowNavigation(e, row, col);
        }
    }

    private void handleArrowNavigation(KeyEvent e, int row, int col) {
        int newRow = row;
        int newCol = col;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                newRow = (row - 1 + GRID_SIZE) % GRID_SIZE;
                break;
            case KeyEvent.VK_DOWN:
                newRow = (row + 1) % GRID_SIZE;
                break;
            case KeyEvent.VK_LEFT:
                newCol = (col - 1 + GRID_SIZE) % GRID_SIZE;
                break;
            case KeyEvent.VK_RIGHT:
                newCol = (col + 1) % GRID_SIZE;
                break;
            default:
                return;
        }

        cells[newRow][newCol].requestFocusInWindow();
    }

    private void checkSolution() {
        boolean isSolved = true;
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int value = cells[row][col].getFinalValue();
                int solutionValue = puzzle.getSolutionValue(row, col);

                if (value != solutionValue) {
                    isSolved = false;
                    break;
                }
            }
            if (!isSolved) {
                break;
            }
        }

        if (isSolved) {
            stopTimer();
            JOptionPane.showMessageDialog(this, "Parabéns! Você resolveu o Sudoku!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "A solução ainda não está correta. Continue tentando!", "Tente Novamente", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void printSolution() {
        System.out.println("\n--- Gabarito do Sudoku ---");
        for (int row = 0; row < GRID_SIZE; row++) {
            if (row > 0 && row % 3 == 0) {
                System.out.println("---------------------");
            }
            for (int col = 0; col < GRID_SIZE; col++) {
                if (col > 0 && col % 3 == 0) {
                    System.out.print("| ");
                }
                System.out.print(puzzle.getSolutionValue(row, col) + " ");
            }
            System.out.println();
        }
        System.out.println("--------------------------\n");
    }

    private boolean isRowCompleteAndCorrect(int r) {
        return IntStream.range(0, GRID_SIZE)
                .allMatch(c -> cells[r][c].getFinalValue() == puzzle.getSolutionValue(r, c) && cells[r][c].getFinalValue() != 0);
    }

    private boolean isColCompleteAndCorrect(int c) {
        return IntStream.range(0, GRID_SIZE)
                .allMatch(r -> cells[r][c].getFinalValue() == puzzle.getSolutionValue(r, c) && cells[r][c].getFinalValue() != 0);
    }

    private boolean isBlockCompleteAndCorrect(int r, int c) {
        int startRow = r - r % 3;
        int startCol = c - c % 3;
        return IntStream.range(0, 9)
                .allMatch(i -> {
                    int currentRow = startRow + (i / 3);
                    int currentCol = startCol + (i % 3);
                    return cells[currentRow][currentCol].getFinalValue() == puzzle.getSolutionValue(currentRow, currentCol)
                            && cells[currentRow][currentCol].getFinalValue() != 0;
                });
    }

    private void refreshCellColors() {
        boolean[][] isPartOfCorrectGroup = new boolean[GRID_SIZE][GRID_SIZE];
        boolean[] rowIsComplete = new boolean[GRID_SIZE];
        boolean[] colIsComplete = new boolean[GRID_SIZE];
        boolean[][] blockIsComplete = new boolean[3][3];

        for (int r = 0; r < GRID_SIZE; r++) {
            if (isRowCompleteAndCorrect(r)) {
                for (int c = 0; c < GRID_SIZE; c++) isPartOfCorrectGroup[r][c] = true;
            }
        }
        for (int c = 0; c < GRID_SIZE; c++) {
            if (isColCompleteAndCorrect(c)) {
                for (int r = 0; r < GRID_SIZE; r++) isPartOfCorrectGroup[r][c] = true;
            }
        }
        for (int r = 0; r < GRID_SIZE; r += 3) {
            for (int c = 0; c < GRID_SIZE; c += 3) {
                if (isBlockCompleteAndCorrect(r, c)) {
                    for (int i = 0; i < 3; i++) {
                        for (int j = 0; j < 3; j++) isPartOfCorrectGroup[r + i][c + j] = true;
                    }
                }
            }
        }

        for (int i = 0; i < GRID_SIZE; i++) {
            rowIsComplete[i] = getCellsInRow(i).stream().filter(c -> c.getFinalValue() != 0).count() == 9;
            colIsComplete[i] = getCellsInCol(i).stream().filter(c -> c.getFinalValue() != 0).count() == 9;
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                blockIsComplete[r][c] = getCellsInBlock(r * 3, c * 3).stream().filter(cell -> cell.getFinalValue() != 0).count() == 9;
            }
        }

        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                PencilMarkCell cell = cells[r][c];
                if (cell.isEditable()) {
                    int number = cell.getFinalValue();
                    boolean hasConflict = (number != 0) && hasConflict(r, c, number);

                    Color newBg;
                    if (hasConflict) {
                        newBg = COLOR_CONFLICT;
                    } else if (isPartOfCorrectGroup[r][c]) {
                        newBg = COLOR_GROUP_COMPLETE;
                    } else {
                        newBg = Color.WHITE;
                    }

                    if (cell == currentFocusedCell) {
                        originalFocusedCellColor = newBg;
                    } else {
                        cell.setBackground(newBg);
                    }

                    if (number != 0) {
                        boolean cellIsInCompleteGroup = rowIsComplete[r] || colIsComplete[c] || blockIsComplete[r / 3][c / 3];

                        if (cellIsInCompleteGroup) {
                            cell.setFinalValueForeground(COLOR_CORRECT_GUESS);
                        } else {
                            cell.setFinalValueForeground(COLOR_DEFAULT);
                        }
                    }
                }
            }
        }
    }

    private java.util.List<PencilMarkCell> getCellsInRow(int r) {
        java.util.List<PencilMarkCell> group = new java.util.ArrayList<>(GRID_SIZE);
        for (int c = 0; c < GRID_SIZE; c++) {
            group.add(cells[r][c]);
        }
        return group;
    }

    private java.util.List<PencilMarkCell> getCellsInCol(int c) {
        java.util.List<PencilMarkCell> group = new java.util.ArrayList<>(GRID_SIZE);
        for (int r = 0; r < GRID_SIZE; r++) {
            group.add(cells[r][c]);
        }
        return group;
    }

    private java.util.List<PencilMarkCell> getCellsInBlock(int r, int c) {
        java.util.List<PencilMarkCell> group = new java.util.ArrayList<>(GRID_SIZE);
        int startRow = r - r % 3;
        int startCol = c - c % 3;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                group.add(cells[startRow + i][startCol + j]);
            }
        }
        return group;
    }

    private boolean hasConflict(int r, int c, int number) {
        if (IntStream.range(0, GRID_SIZE).anyMatch(col -> col != c && cells[r][col].getFinalValue() == number)) return true;
        if (IntStream.range(0, GRID_SIZE).anyMatch(row -> row != r && cells[row][c].getFinalValue() == number)) return true;

        int startRow = r - r % 3;
        int startCol = c - c % 3;
        return IntStream.range(0, 9).anyMatch(i -> {
            int currentRow = startRow + (i / 3);
            int currentCol = startCol + (i % 3);
            return !(currentRow == r && currentCol == c) && cells[currentRow][currentCol].getFinalValue() == number;
        });
    }

    private boolean isSafeToPlace(int r, int c, int num) {
        if (Arrays.stream(cells[r]).anyMatch(cell -> cell.getFinalValue() == num)) return false;
        if (IntStream.range(0, GRID_SIZE).anyMatch(row -> cells[row][c].getFinalValue() == num)) return false;
        int startRow = r - r % 3;
        int startCol = c - c % 3;
        return !IntStream.range(0, 9).anyMatch(i -> {
            int currentRow = startRow + (i / 3);
            int currentCol = startCol + (i % 3);
            return cells[currentRow][currentCol].getFinalValue() == num;
        });
    }
}