package com.tictactoe.core;

public enum Mark {

    Empty(' '),
    Nought('O'),
    Cross('X');

    private final char mark;

    Mark(char mark) {
        this.mark = mark;
    }

    @Override
    public String toString() {
        return String.valueOf(mark);
    }
}
