package com.tictactoe;

import com.tictactoe.ui.ConsoleUI;
import com.tictactoe.ui.GameUI;

/** Tic-tac-toe in the terminal. */
public class TicAppConsole {

    public static void main(String[] args) {
        try (GameUI ui = new ConsoleUI()) {
            TicApp.run(ui, args, true); // no flags: show the text menu
        }
    }
}
