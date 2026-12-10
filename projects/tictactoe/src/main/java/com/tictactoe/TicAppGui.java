package com.tictactoe;

import com.tictactoe.ui.GameUI;
import com.tictactoe.ui.GuiUI;

/** Tic-tac-toe in a desktop window (Swing). */
public class TicAppGui {

    public static void main(String[] args) {
        try (GameUI ui = new GuiUI()) {
            TicApp.run(ui, args, false); // no flags: straight to vs Computer
        }
    }
}
