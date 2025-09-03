package org.example.sudoku.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.IntStream;
import java.util.List;

public class SudokuGenerator {

    private static final int SIZE = 9;

    public enum Difficulty {
        EASY(40),
        MEDIUM(50),
        HARD(60);

        private final int cellsToRemove;

        Difficulty(int cellsToRemove) {
            this.cellsToRemove = cellsToRemove;
        }

        public int getCellsToRemove() {
            return cellsToRemove;
        }
    }

    public static SudokuPuzzle generate(Difficulty difficulty) {
        int[][] solution = new int[SIZE][SIZE];
        fillBoard(solution);

        int[][] puzzle = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            System.arraycopy(solution[i], 0, puzzle[i], 0, SIZE);
        }

        removeDigits(puzzle, difficulty.getCellsToRemove());

        return new SudokuPuzzle(puzzle, solution);
    }

    private static boolean fillBoard(int[][] board) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == 0) {
                    List<Integer> numbers = new ArrayList<>();
                    for (int i = 1; i <= SIZE; i++) {
                        numbers.add(i);
                    }
                    Collections.shuffle(numbers);

                    for (int num : numbers) {
                        if (isSafe(board, row, col, num)) {
                            board[row][col] = num;
                            if (fillBoard(board)) {
                                return true;
                            } else {
                                board[row][col] = 0;
                            }
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isSafe(int[][] board, int row, int col, int num) {
        if (IntStream.range(0, SIZE).anyMatch(i -> board[row][i] == num || board[i][col] == num)) return false;

        int startRow = row - row % 3;
        int startCol = col - col % 3;
        return !IntStream.range(0, 9).anyMatch(i -> {
            int currentRow = startRow + (i / 3);
            int currentCol = startCol + (i % 3);
            return board[currentRow][currentCol] == num;
        });
    }

    private static void removeDigits(int[][] board, int count) {
        while (count > 0) {
            int row = (int) (Math.random() * SIZE);
            int col = (int) (Math.random() * SIZE);
            if (board[row][col] != 0) {
                board[row][col] = 0;
                count--;
            }
        }
    }
}