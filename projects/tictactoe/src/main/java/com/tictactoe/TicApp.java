package com.tictactoe;

import com.tictactoe.core.Mark;
import com.tictactoe.core.Player;
import com.tictactoe.core.UserPlayer;
import com.tictactoe.i18n.Messages;
import com.tictactoe.net.GameTransport;
import com.tictactoe.net.RemotePlayer;
import com.tictactoe.net.SocketTransport;
import com.tictactoe.ui.GameUI;
import java.io.IOException;
import java.util.Arrays;

/**
 * Game modes shared by every front end (vs Computer, host, join).
 *
 * The code below only talks to the GameUI interface, so it works the same
 * whether the GameUI is a console, a browser or a desktop window. Each front
 * end has its own small launcher that picks the GameUI:
 *
 *   TicAppConsole -> ConsoleUI
 *   TicAppWeb     -> WebUI
 *   TicAppGui     -> GuiUI
 */
public class TicApp {

    static final int DEFAULT_PORT = 5000;
    static final String DEFAULT_HOST = "localhost";

    /** Default entry point: "--web" or "--gui" pick a front end, otherwise the console. */
    public static void main(String[] args) {
        String first = args.length > 0 ? args[0].toLowerCase() : "";
        String[] rest = args.length > 0 ? Arrays.copyOfRange(args, 1, args.length) : args;
        switch (first) {
            case "--web" -> TicAppWeb.main(rest);
            case "--gui" -> TicAppGui.main(rest);
            default -> TicAppConsole.main(args);
        }
    }

    /**
     * Runs a game on the given UI.
     *
     * @param ui      where the game is shown and moves come from
     * @param args    optional mode flags: --ai | --host [port] | --join [host] [port]
     * @param useMenu with no flags, show the text menu (console) or go straight to vs Computer
     */
    static void run(GameUI ui, String[] args, boolean useMenu) {
        if (args.length > 0) {
            runFromArgs(ui, args);
        } else if (useMenu) {
            runMenu(ui);
        } else {
            new GameEngine(ui).start();
        }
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
            default -> ui.showMessage("Usage: [--ai | --host [port] | --join [host] [port]]");
        }
    }

    private static void runMenu(GameUI ui) {
        ui.showMessage("");
        ui.showMessage(Messages.get("menu.title"));
        ui.showMessage("");
        ui.showMessage("  1  " + Messages.get("menu.vsComputer"));
        ui.showMessage("  2  " + Messages.get("menu.host"));
        ui.showMessage("  3  " + Messages.get("menu.join"));
        ui.showMessage("  Q  " + Messages.get("menu.quit"));
        ui.showMessage("");

        while (true) {
            String choice = ui.promptText(Messages.get("menu.choice") + " ");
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
                    String portInput = ui.promptText("Port number (e.g. " + DEFAULT_PORT + "): ");
                    if (portInput == null || portInput.equalsIgnoreCase("Q")) {
                        ui.showGoodbye();
                        return;
                    }
                    runHost(ui, parsePort(portInput, DEFAULT_PORT));
                    return;
                }
                case "3" -> {
                    String host = ui.promptText("Host computer's name or IP address (e.g. " + DEFAULT_HOST + "): ");
                    if (host == null || host.equalsIgnoreCase("Q")) {
                        ui.showGoodbye();
                        return;
                    }
                    String portInput = ui.promptText("Port number (e.g. " + DEFAULT_PORT + "): ");
                    if (portInput == null || portInput.equalsIgnoreCase("Q")) {
                        ui.showGoodbye();
                        return;
                    }
                    runClient(ui, host, parsePort(portInput, DEFAULT_PORT));
                    return;
                }
                default -> ui.showMessage(Messages.get("menu.invalid"));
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
        } catch (IOException e) {
            ui.showMessage("Couldn't connect: " + e.getMessage());
        }
        ui.showGoodbye();
    }

    private static void runClient(GameUI ui, String host, int port) {
        ui.showMessage("Connecting to " + host + ":" + port + "...");
        try (GameTransport transport = SocketTransport.connect(host, port)) {
            ui.showMessage("Connected! You are O. Your opponent goes first.");
            Player remote = new RemotePlayer("Opponent", Mark.Cross, transport, ui::showMessage);
            Player local = new UserPlayer("You", Mark.Nought, ui::promptCell, ui::showMessage);
            new GameEngine(ui).play(remote, local);
        } catch (IOException e) {
            ui.showMessage("Couldn't connect: " + e.getMessage());
        }
        ui.showGoodbye();
    }

    static int parsePort(String text, int fallback) {
        try {
            int port = Integer.parseInt(text.trim());
            return (port > 0 && port <= 65535) ? port : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
