package com.tictactoe.ui;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;
import com.tictactoe.core.Mark;
import java.util.Scanner;

public class ConsoleUI implements GameUI {

    private final Scanner scan;

    public ConsoleUI() {
        this(new Scanner(System.in));
    }

    public ConsoleUI(Scanner scan) {
        this.scan = scan;
    }

    @Override
    public boolean promptKeepPlaying() {
        while (true) {
            System.out.print("\nKeep playing, (Y, N)?: ");
            if (!scan.hasNext()) {
                return false;
            }
            char choice = scan.next().toUpperCase().charAt(0);
            if (choice == 'Y') {
                return true;
            }
            if (choice == 'N') {
                return false;
            }
            System.out.println("Invalid input, please try again.");
        }
    }

    @Override
    public GameOptions promptOptions() {
        System.out.println("\nEnter (Q) at any prompt to quit");

        char userMarkChar;
        do {
            System.out.print("Enter a mark (X, O): ");
            if (!scan.hasNext()) {
                return null;
            }
            userMarkChar = scan.next().toUpperCase().charAt(0);
            if (userMarkChar == 'Q') {
                return null;
            }
            if (userMarkChar != 'X' && userMarkChar != 'O') {
                System.out.println("Invalid input, please try again.");
            }
        } while (userMarkChar != 'X' && userMarkChar != 'O');

        char starterChar;
        do {
            System.out.print("Enter (Y) to play first, (N) for computer: ");
            if (!scan.hasNext()) {
                return null;
            }
            starterChar = scan.next().toUpperCase().charAt(0);
            if (starterChar == 'Q') {
                return null;
            }
            if (starterChar != 'Y' && starterChar != 'N') {
                System.out.println("Invalid input, please try again.");
            }
        } while (starterChar != 'Y' && starterChar != 'N');

        Mark userMark = (userMarkChar == 'X') ? Mark.Cross : Mark.Nought;
        return new GameOptions(userMark, starterChar == 'Y');
    }

    @Override
    public String promptCell() {
        System.out.print("\nEnter a cell (A1, B2,...): ");
        if (!scan.hasNext()) {
            return null;
        }
        String cell = scan.next().toUpperCase();
        if (!cell.isEmpty() && cell.charAt(0) == 'Q') {
            return null;
        }
        return cell;
    }

    @Override
    public String promptText(String prompt) {
        System.out.print(prompt);
        if (!scan.hasNext()) {
            return null;
        }
        return scan.next().trim();
    }

    @Override
    public void showBoard(GameBoard board) {
        System.out.print(formatBoard(board));
    }

    private static String formatBoard(GameBoard board) {
        StringBuilder sb = new StringBuilder();
        String divider = "-".repeat(15);

        sb.append(System.lineSeparator());
        for (int c = 0; c < GameBoard.COLS; c++) {
            sb.append("   ").append(board.getColumnName(c));
        }
        sb.append(System.lineSeparator()).append(divider).append(System.lineSeparator());

        for (int r = 0; r < GameBoard.ROWS; r++) {
            sb.append(board.getRowName(r)).append(" | ");
            for (int c = 0; c < GameBoard.COLS; c++) {
                sb.append(board.getMark(r, c)).append(" | ");
            }
            sb.append(System.lineSeparator());
        }
        sb.append(divider).append(System.lineSeparator());
        return sb.toString();
    }

    @Override
    public void showMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void showGoodbye() {
        System.out.println("Thank you for playing");
    }

    @Override
    public void close() {
        scan.close();
    }
}
