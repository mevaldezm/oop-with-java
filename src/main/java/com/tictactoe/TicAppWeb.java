package com.tictactoe;

import com.tictactoe.ui.GameUI;
import com.tictactoe.ui.WebUI;
import java.io.IOException;

/** Tic-tac-toe in the browser: http://localhost:8080/ (port: -Dweb.port=...). */
public class TicAppWeb {

    private static final int DEFAULT_WEB_PORT = 8080;

    public static void main(String[] args) {
        int port = TicApp.parsePort(System.getProperty("web.port", ""),
                                    DEFAULT_WEB_PORT);
        try (GameUI ui = new WebUI(port)) {
            TicApp.run(ui, args, false); // no flags: straight to vs Computer
            if (args.length > 0) {
                // let the browser pick up the final result before shutting down
                waitForEnter();
            }
        }
    }

    private static void waitForEnter() {
        System.out.println("Game over. Press Enter to stop the web server.");
        try {
            System.in.read();
        } catch (IOException ignored) {
            // No console: just shut down
        }
    }
}
