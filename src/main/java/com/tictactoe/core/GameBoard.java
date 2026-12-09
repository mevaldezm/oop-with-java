package com.tictactoe.core;

import java.util.ArrayList;
import java.util.List;

public class GameBoard {

    public static final int ROWS = 3;
    public static final int COLS = 3;

    private static final char[] COLUMN_NAMES = { 'A', 'B', 'C' };
    private static final char[] ROW_NAMES = { '1', '2', '3' };

    /** The 8 ways to win, each as three {row, col} cells. */
    private static final int[][][] LINES = {
        { { 0, 0 }, { 0, 1 }, { 0, 2 } }, // rows
        { { 1, 0 }, { 1, 1 }, { 1, 2 } },
        { { 2, 0 }, { 2, 1 }, { 2, 2 } },
        { { 0, 0 }, { 1, 0 }, { 2, 0 } }, // columns
        { { 0, 1 }, { 1, 1 }, { 2, 1 } },
        { { 0, 2 }, { 1, 2 }, { 2, 2 } },
        { { 0, 0 }, { 1, 1 }, { 2, 2 } }, // diagonals
        { { 0, 2 }, { 1, 1 }, { 2, 0 } },
    };

    private final Mark[][] grid;

    public GameBoard() {
        grid = new Mark[ROWS][COLS];
        reset();
    }

    public char getColumnName(int col) {
        return COLUMN_NAMES[col];
    }

    public char getRowName(int row) {
        return ROW_NAMES[row];
    }

    public static String toCellName(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return null;
        }
        return "" + COLUMN_NAMES[col] + ROW_NAMES[row];
    }

    public boolean canMarkCell(String cell) {
        int row = getRow(cell);
        int col = getCol(cell);

        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return false;
        }

        return grid[row][col] == Mark.Empty;
    }

    public String getCellAsString(String cell) {
        Mark mark = getMark(cell);
        return mark == null ? null : mark.toString();
    }

    public Mark getMark(String cell) {
        int row = getRow(cell);
        int col = getCol(cell);
        return getMark(row, col);
    }

    public Mark getMark(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return null;
        }
        return grid[row][col];
    }

    public boolean markCell(String cell, Mark mark) {
        int row = getRow(cell);
        int col = getCol(cell);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return false;
        }
        grid[row][col] = mark;
        return true;
    }

    public boolean placePiece(GamePiece piece) {
        if (piece == null || !piece.isValid()) {
            return false;
        }
        int row = piece.getRow();
        int col = piece.getCol();
        if (grid[row][col] != Mark.Empty) {
            return false;
        }
        grid[row][col] = piece.getMark();
        return true;
    }

    /** The mark of the winner (Cross or Nought), or Mark.Empty if nobody has won yet. */
    public Mark getWinningMark() {
        List<GamePiece> line = getWinningLine();
        return line.isEmpty() ? Mark.Empty : line.get(0).getMark();
    }

    /**
     * The three pieces that make the winning line, or an empty list if nobody
     * has won yet. The UIs use this to highlight the line.
     */
    public List<GamePiece> getWinningLine() {
        for (int[][] line : LINES) {
            Mark first = grid[line[0][0]][line[0][1]];
            if (first != Mark.Empty
                    && first == grid[line[1][0]][line[1][1]]
                    && first == grid[line[2][0]][line[2][1]]) {
                List<GamePiece> pieces = new ArrayList<>();
                for (int[] cell : line) {
                    pieces.add(new GamePiece(cell[0], cell[1], first));
                }
                return pieces;
            }
        }
        return List.of();
    }

    public int[] getCell(String cell) {
        int row = getRow(cell);
        int col = getCol(cell);
        return getCell(row, col);
    }

    public int[] getCell(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return null;
        }
        return new int[] { row, col };
    }

    public int getRow(String cell) {
        if (cell == null || cell.length() < 2) {
            return -1;
        }
        try {
            int row = Integer.parseInt(cell.substring(1)) - 1;
            return (row >= 0 && row < ROWS) ? row : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public int getCol(String cell) {
        if (cell == null || cell.isEmpty()) {
            return -1;
        }
        return getCol(cell.charAt(0));
    }

    private int getCol(char val) {
        int col = Character.toUpperCase(val) - 'A';
        return (col >= 0 && col < COLS) ? col : -1;
    }

    public int getNumCells() {
        return ROWS * COLS;
    }

    public boolean isFull() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] == Mark.Empty) {
                    return false;
                }
            }
        }
        return true;
    }

    public final void reset() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = Mark.Empty;
            }
        }
    }
}
