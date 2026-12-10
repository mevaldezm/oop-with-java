package com.tictactoe.core;

import com.tictactoe.i18n.Messages;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class UserPlayer implements Player {

    private final Mark mark;
    private final String name;
    private final Supplier<String> moveSupplier;
    private final Consumer<String> errorReporter;

    public UserPlayer(String name, Mark mark, Supplier<String> moveSupplier,
                      Consumer<String> errorReporter) {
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
                boolean onBoard = board.getRow(cell) >= 0
                               && board.getCol(cell) >= 0;
                String key = onBoard ? "move.taken" : "move.offBoard";
                errorReporter.accept(Messages.get(key, cell));
            }
        }
    }

    @Override
    public String winMessage() {
        return Messages.get("game.youWin");
    }
}
