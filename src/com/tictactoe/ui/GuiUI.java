package com.tictactoe.ui;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;

public class GuiUI implements GameUI {

    @Override
    public boolean promptKeepPlaying() {
        // TODO: prompt in GUI dialog
        return false;
    }

    @Override
    public GameOptions promptOptions() {
        // TODO: collect options from GUI
        return null;
    }

    @Override
    public String promptCell() {
        // TODO: return cell clicked in GUI (e.g. "A1")
        return null;
    }

    @Override
    public String promptText(String prompt) {
        // TODO: prompt text input dialog in GUI
        return null;
    }

    @Override
    public void showBoard(GameBoard board) {
        // TODO: render board in GUI
    }

    @Override
    public void showMessage(String message) {
        // TODO: display status message in GUI
    }

    @Override
    public void showGoodbye() {
        // TODO: handle GUI shutdown message
    }

    @Override
    public void close() {
        // TODO: dispose GUI resources
    }
}
