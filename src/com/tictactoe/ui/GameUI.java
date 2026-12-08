package com.tictactoe.ui;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;

public interface GameUI extends AutoCloseable {

    boolean promptKeepPlaying();

    GameOptions promptOptions();

    String promptCell();

    String promptText(String prompt);

    void showBoard(GameBoard board);

    void showMessage(String message);

    void showGoodbye();

    @Override
    void close();
}
