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

    /**
     * Asks a yes/no question, e.g. "Save these settings for next time?".
     * The default answers "no" without asking, for UIs that can't ask questions
     * (like the web page); ConsoleUI and GuiUI override it.
     */
    default boolean promptYesNo(String question) {
        return false;
    }

    @Override
    void close();
}
