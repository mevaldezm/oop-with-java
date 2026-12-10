package com.tictactoe.ui;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import com.tictactoe.i18n.Messages;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

/**
 * A GameUI for the terminal.
 *
 * The board is drawn as a "#" grid with line-drawing characters. X and O are
 * colored with ANSI escape codes (blue and red, like the GUI and web versions).
 * Colors are turned off when the NO_COLOR environment variable is set, when
 * there is no console, or with -Dconsole.color=false.
 */
public class ConsoleUI implements GameUI {

    // ANSI escape codes: "ESC[<style>m" changes the text style, "ESC[0m" resets it
    private static final String RESET = "\u001B[0m";
    private static final String BLUE = "\u001B[1;34m"; // bold blue
    private static final String RED = "\u001B[1;31m";  // bold red
    private static final String GREY = "\u001B[90m";
    private static final String HIGHLIGHT = "\u001B[103m"; // bright yellow background

    private static final String INDENT = "  ";
    private static final int CELL_WIDTH = 5;

    private final Scanner scan;
    private final boolean color;

    // The latest board, not yet printed (see showBoard)
    private String pendingBoard;

    public ConsoleUI() {
        this(new Scanner(System.in));
    }

    public ConsoleUI(Scanner scan) {
        this.scan = scan;
        this.color = System.getenv("NO_COLOR") == null
            && System.console() != null
            && !"false".equalsIgnoreCase(System.getProperty("console.color"));
    }

    /** Console-only extra (not part of GameUI): the title shown when the app starts. */
    public void showBanner() {
        String title = "T I C - T A C - T O E";
        String colored = paint(BLUE, "T I C") + " - " + paint(RED, "T A C") + " - T O E";
        int inner = title.length() + 10;
        int left = (inner - title.length()) / 2;
        int right = inner - title.length() - left;

        System.out.println();
        System.out.println(INDENT + "╔" + "═".repeat(inner) + "╗");
        System.out.println(INDENT + "║" + " ".repeat(left) + colored + " ".repeat(right) + "║");
        System.out.println(INDENT + "╚" + "═".repeat(inner) + "╝");
    }

    // ---------------------------------------------------------------- Prompts

    @Override
    public boolean promptKeepPlaying() {
        printPendingBoard();
        System.out.println();
        return promptYesNo(Messages.get("console.playAgain"));
    }

    /** Asks until the answer is yes or no. Q (quit) counts as no. */
    @Override
    public boolean promptYesNo(String question) {
        Boolean answer = askYesNo(question);
        return answer != null && answer;
    }

    /**
     * Asks a yes/no question in the current language: (Y/N) in English, (S/N) in Spanish.
     * Returns true for yes, false for no, or null when the player quits (Q).
     */
    private Boolean askYesNo(String question) {
        printPendingBoard();
        char yes = Messages.get("answer.yes").charAt(0);
        char no = Messages.get("answer.no").charAt(0);
        while (true) {
            System.out.print(INDENT + question + " (" + yes + "/" + no + "): ");
            if (!scan.hasNext()) {
                return null;
            }
            char choice = scan.next().toUpperCase().charAt(0);
            if (choice == yes) {
                return true;
            }
            if (choice == no) {
                return false;
            }
            if (choice == 'Q') {
                return null;
            }
            showInvalidInput(String.valueOf(yes), String.valueOf(no));
        }
    }

    @Override
    public GameOptions promptOptions() {
        System.out.println("\n" + INDENT + paint(GREY, Messages.get("console.tipQuit")));

        char userMarkChar;
        do {
            System.out.print(INDENT + Messages.get("console.chooseMark", paint(BLUE, "X"), paint(RED, "O")) + " ");
            if (!scan.hasNext()) {
                return null;
            }
            userMarkChar = scan.next().toUpperCase().charAt(0);
            if (userMarkChar == 'Q') {
                return null;
            }
            if (userMarkChar != 'X' && userMarkChar != 'O') {
                showInvalidInput("X", "O");
            }
        } while (userMarkChar != 'X' && userMarkChar != 'O');

        Boolean goFirst = askYesNo(Messages.get("console.goFirst"));
        if (goFirst == null) {
            return null;
        }

        Mark userMark = (userMarkChar == 'X') ? Mark.Cross : Mark.Nought;
        return new GameOptions(userMark, goFirst);
    }

    @Override
    public String promptCell() {
        printPendingBoard();
        System.out.print(INDENT + Messages.get("console.yourMove") + " ");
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
        System.out.print(INDENT + prompt);
        if (!scan.hasNext()) {
            return null;
        }
        return scan.next().trim();
    }

    /** Tells the player what a valid answer looks like, e.g. "Please type X or O." */
    private void showInvalidInput(String first, String second) {
        System.out.println(INDENT + paint(RED, Messages.get("console.typeEither", first, second)));
    }

    // ------------------------------------------------------------------ Board

    /**
     * The engine calls this after every move. Printing it each time would show the
     * board twice per round (after your move and after the opponent's), so we only
     * remember it here and print it when the player's attention is needed next:
     * before a prompt or a message (see printPendingBoard).
     */
    @Override
    public void showBoard(GameBoard board) {
        pendingBoard = formatBoard(board);
    }

    private void printPendingBoard() {
        if (pendingBoard != null) {
            System.out.print(pendingBoard);
            pendingBoard = null;
        }
    }

    /**
     * Draws the board like a "#":
     *
     *          A     B     C
     *
     *    1     X  │     │  O
     *        ─────┼─────┼─────
     *    2        │  O  │
     *        ─────┼─────┼─────
     *    3     X  │     │  X
     */
    private String formatBoard(GameBoard board) {
        String nl = System.lineSeparator();
        String rowIndent = INDENT + "    ";
        StringBuilder sb = new StringBuilder(nl);

        // Column names, centered over each cell
        sb.append(rowIndent);
        for (int c = 0; c < GameBoard.COLS; c++) {
            sb.append(center(paint(GREY, String.valueOf(board.getColumnName(c))), 1));
            if (c < GameBoard.COLS - 1) {
                sb.append(' ');
            }
        }
        sb.append(nl).append(nl);

        // Line between rows: ─────┼─────┼─────
        String divider = String.join("┼", java.util.Collections.nCopies(GameBoard.COLS, "─".repeat(CELL_WIDTH)));

        // Cells of the winning line (if any), e.g. "0,0" "1,1" "2,2"
        Set<String> winning = new HashSet<>();
        for (GamePiece piece : board.getWinningLine()) {
            winning.add(piece.getRow() + "," + piece.getCol());
        }

        for (int r = 0; r < GameBoard.ROWS; r++) {
            sb.append(INDENT).append(' ').append(paint(GREY, String.valueOf(board.getRowName(r)))).append("  ");
            for (int c = 0; c < GameBoard.COLS; c++) {
                Mark mark = board.getMark(r, c);
                if (winning.contains(r + "," + c)) {
                    sb.append(center(winningMarkText(mark), 3));
                } else {
                    sb.append(center(markText(mark), 1));
                }
                if (c < GameBoard.COLS - 1) {
                    sb.append('│');
                }
            }
            sb.append(nl);
            if (r < GameBoard.ROWS - 1) {
                sb.append(rowIndent).append(divider).append(nl);
            }
        }
        return sb.append(nl).toString();
    }

    /** "X" in blue, "O" in red, or a blank for an empty cell. */
    private String markText(Mark mark) {
        return switch (mark) {
            case Cross -> paint(BLUE, "X");
            case Nought -> paint(RED, "O");
            default -> " ";
        };
    }

    /**
     * A mark on the winning line, 3 characters wide: " X " on a yellow
     * "highlighter" background, or "[X]" when colors are off.
     */
    private String winningMarkText(Mark mark) {
        if (!color) {
            return "[" + mark + "]";
        }
        String markColor = (mark == Mark.Cross) ? BLUE : RED;
        return markColor + HIGHLIGHT + " " + mark + " " + RESET;
    }

    /** Centers text that is {@code visibleLength} characters wide (color codes take no space). */
    private static String center(String text, int visibleLength) {
        int left = (CELL_WIDTH - visibleLength) / 2;
        int right = CELL_WIDTH - visibleLength - left;
        return " ".repeat(left) + text + " ".repeat(right);
    }

    /** Wraps text in a color, if colors are on. */
    private String paint(String style, String text) {
        return color ? style + text + RESET : text;
    }

    // --------------------------------------------------------------- Messages

    @Override
    public void showMessage(String message) {
        printPendingBoard(); // e.g. show the final board before "You won!!"
        System.out.println(INDENT + message);
    }

    @Override
    public void showGoodbye() {
        printPendingBoard();
        System.out.println("\n" + INDENT + Messages.get("console.goodbye"));
    }

    @Override
    public void close() {
        scan.close();
    }
}
