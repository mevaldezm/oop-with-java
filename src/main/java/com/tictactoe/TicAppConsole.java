package com.tictactoe;

import com.tictactoe.ui.ConsoleUI;

/** Tic-tac-toe in the terminal. */
public class TicAppConsole {

    public static void main(String[] args) {
        // Declared as ConsoleUI (not GameUI) because showBanner() is a console-only extra
        try (ConsoleUI ui = new ConsoleUI()) {
            ui.showBanner();
            TicApp.run(ui, args, true); // no flags: show the text menu
        }
    }
}
