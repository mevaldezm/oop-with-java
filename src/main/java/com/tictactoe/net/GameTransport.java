package com.tictactoe.net;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;

public interface GameTransport extends AutoCloseable {

    void sendMove(GamePiece piece);

    GamePiece receiveMove(GameBoard board, Mark mark);

    @Override
    void close();
}
