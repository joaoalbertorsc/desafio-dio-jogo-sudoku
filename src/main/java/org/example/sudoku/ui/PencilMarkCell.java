package org.example.sudoku.ui;

import javax.swing.*;
import java.awt.*;

public class PencilMarkCell extends JPanel {

    private static final String FINAL_VALUE_CARD = "FINAL_VALUE";
    private static final String PENCIL_MARKS_CARD = "PENCIL_MARKS";

    private final CardLayout cardLayout = new CardLayout();
    private final JLabel finalValueLabel = new JLabel();
    private final JPanel pencilMarksPanel = new JPanel(new GridLayout(3, 3, 0, 0));
    private final JLabel[] pencilMarkLabels = new JLabel[10];

    private boolean isEditable = false;
    private int finalValue = 0;

    public PencilMarkCell() {
        super();
        setLayout(cardLayout);

        finalValueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        finalValueLabel.setOpaque(true);
        add(finalValueLabel, FINAL_VALUE_CARD);

        for (int i = 1; i <= 9; i++) {
            pencilMarkLabels[i] = new JLabel(String.valueOf(i));
            pencilMarkLabels[i].setHorizontalAlignment(SwingConstants.CENTER);
            pencilMarkLabels[i].setFont(new Font("Monospaced", Font.PLAIN, 9));
            pencilMarkLabels[i].setVisible(false);
            pencilMarksPanel.add(pencilMarkLabels[i]);
        }
        pencilMarksPanel.setOpaque(false);
        add(pencilMarksPanel, PENCIL_MARKS_CARD);

        cardLayout.show(this, PENCIL_MARKS_CARD);
    }

    public void setFinalValue(int value, Color foreground, Color background, Font font) {
        this.finalValue = value;
        finalValueLabel.setText(value == 0 ? "" : String.valueOf(value));
        finalValueLabel.setForeground(foreground);
        finalValueLabel.setFont(font);
        setBackground(background);
        cardLayout.show(this, FINAL_VALUE_CARD);
    }

    public void togglePencilMark(int number) {
        if (isEditable && finalValue == 0 && number >= 1 && number <= 9) {
            pencilMarkLabels[number].setVisible(!pencilMarkLabels[number].isVisible());
        }
    }

    public void clear(boolean clearPencilMarks) {
        if (isEditable) {
            this.finalValue = 0;
            finalValueLabel.setText("");
            if (clearPencilMarks) {
                for (int i = 1; i <= 9; i++) {
                    pencilMarkLabels[i].setVisible(false);
                }
            }
            cardLayout.show(this, PENCIL_MARKS_CARD);
            setBackground(Color.WHITE);
        }
    }

    public int getFinalValue() {
        return finalValue;
    }

    public void setFinalValueForeground(Color color) {
        finalValueLabel.setForeground(color);
    }

    @Override
    public void setBackground(Color bg) {
        super.setBackground(bg);
        if (finalValueLabel != null) {
            finalValueLabel.setBackground(bg);
        }
        if (pencilMarksPanel != null) {
            pencilMarksPanel.setBackground(bg);
        }
    }

    public boolean isEditable() {
        return isEditable;
    }

    public void setEditable(boolean editable) {
        isEditable = editable;
    }
}