package com.tictactoe.core;

import com.tictactoe.i18n.Messages;

public interface Player {

    String getName();

    Mark getMark();

    GamePiece nextMove(GameBoard board);

    default void onOpponentMove(GamePiece move) {
        // Optional hook for players that need to know the opponent's moves
        // (e.g. RemotePlayer)
    }

    /**
     * Shown when this player wins, e.g. "Opponent wins this time."
     * UserPlayer and ComputerPlayer override it with their own sentence.
     */
    default String winMessage() {
        return Messages.get("game.playerWins", getName());
    }
}
