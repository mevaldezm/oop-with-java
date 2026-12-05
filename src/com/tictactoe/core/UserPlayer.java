package com.tictactoe.core;

public class UserPlayer implements Player {

    private final Mark mark;
    private final String name;

    public UserPlayer(String name, Mark mark) {
        this.name = name;
        this.mark = mark;
    }

    @Override
    public Mark getMark() {
        return mark;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public GamePiece move(String cell, GameBoard board) {
        if (board == null || !board.canMarkCell(cell)) {
            return null;
        }
        return new GamePiece(board.getRow(cell), board.getCol(cell), mark);
    }
}
