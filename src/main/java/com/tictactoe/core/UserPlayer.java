package com.tictactoe.core;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class UserPlayer implements Player {

    private final Mark mark;
    private final String name;
    private final Supplier<String> moveSupplier;
    private final Consumer<String> errorReporter;

    public UserPlayer(String name, Mark mark, Supplier<String> moveSupplier, Consumer<String> errorReporter) {
        this.name = name;
        this.mark = mark;
        this.moveSupplier = moveSupplier;
        this.errorReporter = errorReporter;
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
    public GamePiece nextMove(GameBoard board) {
        if (board == null) {
            return null;
        }

        while (true) {
            String cell = moveSupplier.get();
            if (cell == null) {
                return null;
            }
            if (board.canMarkCell(cell)) {
                return new GamePiece(board.getRow(cell), board.getCol(cell), mark);
            }
            if (errorReporter != null) {
                boolean onBoard = board.getRow(cell) >= 0 && board.getCol(cell) >= 0;
                errorReporter.accept(onBoard
                    ? cell + " is taken. Pick an empty square."
                    : cell + " isn't on the board. Use a letter A-C and a number 1-3, e.g. B2.");
            }
        }
    }

    @Override
    public String winMessage() {
        return "You win!";
    }
}
