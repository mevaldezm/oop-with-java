package com.tictactoe.core;

public interface Player {

    String getName();

    Mark getMark();

    GamePiece nextMove(GameBoard board);

    default void onOpponentMove(GamePiece move) {
        // Optional hook for players that need to be notified of opponent moves (e.g. RemotePlayer)
    }

    /** Shown when this player wins, e.g. "The computer wins this time." (UserPlayer overrides it) */
    default String winMessage() {
        return "The " + getName().toLowerCase() + " wins this time.";
    }
}
