package com.tictactoe.net;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import com.tictactoe.core.Player;
import java.util.function.Consumer;

public class RemotePlayer implements Player {

    private final String name;
    private final Mark mark;
    private final GameTransport transport;
    private final Consumer<String> statusReporter;

    public RemotePlayer(String name, Mark mark, GameTransport transport) {
        this(name, mark, transport, null);
    }

    public RemotePlayer(String name, Mark mark, GameTransport transport,
                        Consumer<String> statusReporter) {
        this.name = name;
        this.mark = mark;
        this.transport = transport;
        this.statusReporter = statusReporter;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Mark getMark() {
        return mark;
    }

    @Override
    public GamePiece nextMove(GameBoard board) {
        if (statusReporter != null) {
            statusReporter.accept("Waiting for your " + name.toLowerCase()
                                  + "'s move...");
        }
        GamePiece move = transport.receiveMove(board, mark);
        if (move == null && statusReporter != null) {
            statusReporter.accept("Game over: your " + name.toLowerCase()
                                  + " left, timed out or sent an invalid move.");
        }
        return move;
    }

    @Override
    public void onOpponentMove(GamePiece move) {
        if (move != null) {
            transport.sendMove(move);
        }
    }
}
