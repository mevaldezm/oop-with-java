package com.tictactoe.core;

public class GamePiece {

    private final int row;
    private final int col;
    private final Mark mark;

    public GamePiece(int row, int col, Mark mark) {
        this.row = row;
        this.col = col;
        this.mark = mark;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Mark getMark() {
        return mark;
    }

    public boolean isValid() {
        return row >= 0 && row < GameBoard.ROWS && col >= 0 && col < GameBoard.COLS;
    }
}
