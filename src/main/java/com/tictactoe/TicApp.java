package com.tictactoe;

import com.tictactoe.core.Mark;
import com.tictactoe.core.Player;
import com.tictactoe.core.UserPlayer;
import com.tictactoe.net.GameTransport;
import com.tictactoe.net.RemotePlayer;
import com.tictactoe.net.SocketTransport;
import com.tictactoe.ui.ConsoleUI;
import com.tictactoe.ui.GameUI;
import com.tictactoe.ui.WebUI;
import java.io.IOException;
import java.util.Arrays;

public class TicApp {

    private static final int DEFAULT_PORT = 5000;
    private static final String DEFAULT_HOST = "localhost";

    // Override with -Dweb.port=...
    private static final int DEFAULT_WEB_PORT = 8080;

    public static void main(String[] args) {
        // "--web" swaps the console for the browser; any remaining flags work as usual
        boolean web = args.length > 0 && args[0].equalsIgnoreCase("--web");
        if (web) {
            args = Arrays.copyOfRange(args, 1, args.length);
        }

        try (GameUI ui = web ? createWebUI() : new ConsoleUI()) {
            if (args.length > 0) {
                runFromArgs(ui, args);
                if (web) {
                    waitForEnter(); // let the browser pick up the final result before shutting down
                }
            } else if (web) {
                new GameEngine(ui).start(); // the browser has no menu: default to vs Computer
            } else {
                runMenu(ui);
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

    private static GameUI createWebUI() {
        int port = parsePort(System.getProperty("web.port", ""), DEFAULT_WEB_PORT);
        return new WebUI(port);
    }

    private static void runFromArgs(GameUI ui, String[] args) {
        switch (args[0].toLowerCase()) {
            case "--host" -> {
                int port = (args.length > 1) ? parsePort(args[1], DEFAULT_PORT) : DEFAULT_PORT;
                runHost(ui, port);
            }
            case "--join" -> {
                String host = (args.length > 1) ? args[1] : DEFAULT_HOST;
                int port = (args.length > 2) ? parsePort(args[2], DEFAULT_PORT) : DEFAULT_PORT;
                runClient(ui, host, port);
            }
            case "--ai" -> new GameEngine(ui).start();
            default -> ui.showMessage("Usage: TicApp [--web] [--ai | --host [port] | --join [host] [port]]");
        }
    }

    private static void runMenu(GameUI ui) {
        ui.showMessage("Select game mode:");
        ui.showMessage("  1) Play vs Computer");
        ui.showMessage("  2) Host network game");
        ui.showMessage("  3) Join network game");
        ui.showMessage("  Q) Quit");

        while (true) {
            String choice = ui.promptText("Choice (1, 2, 3, Q): ");
            if (choice == null || choice.equalsIgnoreCase("Q")) {
                ui.showGoodbye();
                return;
            }
            switch (choice) {
                case "1" -> {
                    new GameEngine(ui).start();
                    return;
                }
                case "2" -> {
                    String portInput = ui.promptText("Port (e.g. " + DEFAULT_PORT + "): ");
                    if (portInput == null || portInput.equalsIgnoreCase("Q")) {
                        ui.showGoodbye();
                        return;
                    }
                    runHost(ui, parsePort(portInput, DEFAULT_PORT));
                    return;
                }
                case "3" -> {
                    String host = ui.promptText("Host (e.g. " + DEFAULT_HOST + "): ");
                    if (host == null || host.equalsIgnoreCase("Q")) {
                        ui.showGoodbye();
                        return;
                    }
                    String portInput = ui.promptText("Port (e.g. " + DEFAULT_PORT + "): ");
                    if (portInput == null || portInput.equalsIgnoreCase("Q")) {
                        ui.showGoodbye();
                        return;
                    }
                    runClient(ui, host, parsePort(portInput, DEFAULT_PORT));
                    return;
                }
                default -> ui.showMessage("Invalid choice. Enter 1, 2, 3, or Q.");
            }
        }
    }

    private static void runHost(GameUI ui, int port) {
        ui.showMessage("Waiting for opponent to connect on port " + port + "...");
        try (GameTransport transport = SocketTransport.listen(port)) {
            ui.showMessage("Opponent connected! You are X and go first.");
            Player local = new UserPlayer("You", Mark.Cross, ui::promptCell, ui::showMessage);
            Player remote = new RemotePlayer("Opponent", Mark.Nought, transport, ui::showMessage);
            new GameEngine(ui).play(local, remote);
            ui.showGoodbye();
        } catch (IOException e) {
            ui.showMessage("Network error: " + e.getMessage());
        }
    }

    private static void runClient(GameUI ui, String host, int port) {
        ui.showMessage("Connecting to " + host + ":" + port + "...");
        try (GameTransport transport = SocketTransport.connect(host, port)) {
            ui.showMessage("Connected! You are O (opponent goes first).");
            Player remote = new RemotePlayer("Opponent", Mark.Cross, transport, ui::showMessage);
            Player local = new UserPlayer("You", Mark.Nought, ui::promptCell, ui::showMessage);
            new GameEngine(ui).play(remote, local);
            ui.showGoodbye();
        } catch (IOException e) {
            ui.showMessage("Network error: " + e.getMessage());
        }
    }

    private static int parsePort(String text, int fallback) {
        try {
            int port = Integer.parseInt(text.trim());
            return (port > 0 && port <= 65535) ? port : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
