package com.tictactoe;

import com.tictactoe.core.Mark;
import com.tictactoe.core.Player;
import com.tictactoe.core.UserPlayer;
import com.tictactoe.net.GameTransport;
import com.tictactoe.net.RemotePlayer;
import com.tictactoe.net.SocketTransport;
import com.tictactoe.ui.ConsoleUI;
import com.tictactoe.ui.GameUI;
import java.io.IOException;

public class TicApp {

    public static void main(String[] args) {
        // try (GameUI ui = new ConsoleUI()) {
        //     GameEngine game = new GameEngine(ui);
        //     game.start();
        // }
        try (GameUI ui = new ConsoleUI(); GameTransport transport = SocketTransport.listen(5000)) {
            Player local = new UserPlayer("You", Mark.Cross, ui::promptCell, ui::showMessage);
            Player remote = new RemotePlayer("Opponent", Mark.Nought, transport);
            new GameEngine(ui).play(local, remote);
        } catch (IOException e) {
            System.err.println("Network error: " + e.getMessage());
        }
    }
}
