package com.tictactoe.net;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import com.tictactoe.core.Player;

public class RemotePlayer implements Player {

    private final String name;
    private final Mark mark;
    private final GameTransport transport;

    public RemotePlayer(String name, Mark mark, GameTransport transport) {
        this.name = name;
        this.mark = mark;
        this.transport = transport;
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
        return transport.receiveMove(board, mark);
    }

    @Override
    public void onOpponentMove(GamePiece move) {
        if (move != null) {
            transport.sendMove(move);
        }
    }
}
