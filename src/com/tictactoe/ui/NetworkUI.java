package com.tictactoe.ui;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;
import com.tictactoe.core.Mark;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class NetworkUI implements GameUI {

    private final SocketChannel channel;
    private final Scanner in;
    private final PrintWriter out;

    public NetworkUI(SocketChannel channel) {
        this.channel = channel;
        this.in = new Scanner(Channels.newInputStream(channel), StandardCharsets.UTF_8);
        this.out = new PrintWriter(
            new OutputStreamWriter(Channels.newOutputStream(channel), StandardCharsets.UTF_8),
            true
        );
    }

    @Override
    public boolean promptKeepPlaying() {
        out.print("\nKeep playing, (Y, N)?: ");
        out.flush();
        if (!in.hasNext()) {
            return false;
        }
        return in.next().toUpperCase().charAt(0) == 'Y';
    }

    @Override
    public GameOptions promptOptions() {
        out.println("\nEnter (Q) at any prompt to quit");

        char userMarkChar;
        do {
            out.print("Enter a mark (X, O): ");
            out.flush();
            if (!in.hasNext()) {
                return null;
            }
            userMarkChar = in.next().toUpperCase().charAt(0);
            if (userMarkChar == 'Q') {
                return null;
            }
        } while (userMarkChar != 'X' && userMarkChar != 'O');

        char starterChar;
        do {
            out.print("Enter (Y) to play first, (N) for computer: ");
            out.flush();
            if (!in.hasNext()) {
                return null;
            }
            starterChar = in.next().toUpperCase().charAt(0);
            if (starterChar == 'Q') {
                return null;
            }
        } while (starterChar != 'Y' && starterChar != 'N');

        Mark userMark = (userMarkChar == 'X') ? Mark.Cross : Mark.Nought;
        return new GameOptions(userMark, starterChar == 'Y');
    }

    @Override
    public String promptCell() {
        out.print("\nEnter a cell (A1, B2,...): ");
        out.flush();
        if (!in.hasNext()) {
            return null;
        }
        String cell = in.next().toUpperCase();
        if (!cell.isEmpty() && cell.charAt(0) == 'Q') {
            return null;
        }
        return cell;
    }

    @Override
    public void showBoard(GameBoard board) {
        out.print(ConsoleUI.formatBoard(board));
        out.flush();
    }

    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    @Override
    public void showGoodbye() {
        out.println("Thank you for playing");
    }

    @Override
    public void close() {
        in.close();
        out.close();
        try {
            channel.close();
        } catch (IOException ignored) {
            // Closing channel on shutdown
        }
    }
}
