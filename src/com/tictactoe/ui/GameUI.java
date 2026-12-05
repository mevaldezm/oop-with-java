package com.tictactoe.ui;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;

public interface GameUI extends AutoCloseable {

    boolean promptKeepPlaying();

    GameOptions promptOptions();

    String promptCell();

    void showBoard(GameBoard board);

    void showMessage(String message);

    void showGoodbye();

    @Override
    void close();
}
