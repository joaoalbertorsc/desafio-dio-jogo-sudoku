package org.example.sudoku.model;

public class SudokuPuzzle {

    private final int[][] puzzle;
    private final int[][] solution;

    public SudokuPuzzle(int[][] puzzle, int[][] solution) {
        this.puzzle = puzzle;
        this.solution = solution;
    }

    public int getPuzzleValue(int row, int col) {
        return puzzle[row][col];
    }

    public int getSolutionValue(int row, int col) {
        return solution[row][col];
    }
}