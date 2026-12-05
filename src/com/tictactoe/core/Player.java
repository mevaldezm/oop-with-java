package com.tictactoe.core;

public interface Player {

    String getName();

    Mark getMark();

    GamePiece nextMove(GameBoard board);

    default void onOpponentMove(GamePiece move) {
        // Optional hook for players that need to be notified of opponent moves (e.g. RemotePlayer)
    }
}
