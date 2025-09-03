package org.example.sudoku;

import org.example.sudoku.ui.SudokuFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(SudokuFrame::new);
    }
}