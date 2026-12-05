package com.tictactoe;

import com.tictactoe.ui.ConsoleUI;
import com.tictactoe.ui.GameUI;

public class TicApp {

    public static void main(String[] args) {
        try (GameUI ui = new ConsoleUI()) {
            GameEngine game = new GameEngine(ui);
            game.start();
        }
    }
}
