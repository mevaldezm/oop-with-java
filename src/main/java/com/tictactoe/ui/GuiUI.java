package com.tictactoe.ui;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * A GameUI that shows the game in a desktop window, built with Swing.
 *
 * GameEngine does not know this is a window: it calls the same GameUI methods
 * it calls on ConsoleUI or WebUI (polymorphism).
 *
 * Two threads are involved:
 *   - The game engine runs on the main thread and calls the methods below.
 *     It waits inside promptCell() until the player clicks a square.
 *   - Swing paints the window and handles clicks on its own thread, the
 *     "event dispatch thread" (EDT). Swing components may only be used on
 *     the EDT, so the methods below pass their work to it (runOnEdt / callOnEdt).
 *
 * A click travels from the EDT to the engine through a BlockingQueue:
 * the button's listener puts the cell name ("B2") in, promptCell() takes it out.
 */
public class GuiUI implements GameUI {

    private static final Font MARK_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 48);
    private static final Color X_COLOR = new Color(0x1565C0); // blue
    private static final Color O_COLOR = new Color(0xC62828); // red
    private static final Color HIGHLIGHT = new Color(0xFFF59D); // soft yellow, for the winning line

    private final BlockingQueue<String> clicks = new LinkedBlockingQueue<>();
    private final JButton[][] cells = new JButton[GameBoard.ROWS][GameBoard.COLS];
    private volatile boolean waitingForClick = false;

    private JFrame frame;
    private JLabel status;

    public GuiUI() {
        runOnEdt(this::buildWindow);
    }

    // ------------------------------------------------------------- The window

    private void buildWindow() {
        frame = new JFrame("Tic-Tac-Toe");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel grid = new JPanel(new GridLayout(GameBoard.ROWS, GameBoard.COLS, 4, 4));
        grid.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        for (int r = 0; r < GameBoard.ROWS; r++) {
            for (int c = 0; c < GameBoard.COLS; c++) {
                cells[r][c] = createCellButton(GameBoard.toCellName(r, c));
                grid.add(cells[r][c]);
            }
        }

        status = new JLabel(" ", SwingConstants.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        frame.add(grid, BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null); // center on screen
        frame.setVisible(true);
    }

    private JButton createCellButton(String cellName) {
        JButton button = new JButton();
        button.setFont(MARK_FONT);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(100, 100));
        button.setToolTipText(cellName);

        // The button remembers its cell name; the listener sends it to the engine
        button.setActionCommand(cellName);
        button.addActionListener(event -> {
            if (waitingForClick) {
                clicks.offer(event.getActionCommand());
            }
        });
        return button;
    }

    // ----------------------------------------------------------------- GameUI

    @Override
    public String promptCell() {
        clicks.clear(); // ignore clicks made while it was not our turn
        runOnEdt(() -> {
            if (status.getText().isBlank()) {
                status.setText("Your turn: click a square");
            }
        });
        waitingForClick = true;
        try {
            return clicks.take(); // wait here until a square is clicked
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            waitingForClick = false;
        }
    }

    @Override
    public void showBoard(GameBoard board) {
        // Read the board on the engine thread, then draw it on the EDT
        Mark[][] marks = new Mark[GameBoard.ROWS][GameBoard.COLS];
        boolean anyMoves = false;
        for (int r = 0; r < GameBoard.ROWS; r++) {
            for (int c = 0; c < GameBoard.COLS; c++) {
                marks[r][c] = board.getMark(r, c);
                anyMoves |= marks[r][c] != Mark.Empty;
            }
        }
        boolean clearStatus = anyMoves; // a move was made, so the old status no longer applies

        boolean[][] winning = new boolean[GameBoard.ROWS][GameBoard.COLS];
        for (GamePiece piece : board.getWinningLine()) {
            winning[piece.getRow()][piece.getCol()] = true;
        }

        runOnEdt(() -> {
            for (int r = 0; r < GameBoard.ROWS; r++) {
                for (int c = 0; c < GameBoard.COLS; c++) {
                    Mark mark = marks[r][c];
                    JButton cell = cells[r][c];
                    cell.setText(mark == Mark.Empty ? "" : mark.toString());
                    cell.setForeground(mark == Mark.Cross ? X_COLOR : O_COLOR);
                    highlight(cell, winning[r][c]);
                }
            }
            if (clearStatus) {
                status.setText(" ");
            }
        });
    }

    /** Paints a square with the yellow "highlighter" color, or back to a normal button. */
    private static void highlight(JButton cell, boolean on) {
        // A plain background color only shows once the button stops drawing its own look
        cell.setContentAreaFilled(!on);
        cell.setOpaque(on);
        cell.setBackground(on ? HIGHLIGHT : UIManager.getColor("Button.background"));
    }

    @Override
    public void showMessage(String message) {
        runOnEdt(() -> status.setText(message));
    }

    @Override
    public GameOptions promptOptions() {
        String[] marks = { "X", "O" };
        int markChoice = callOnEdt(() -> JOptionPane.showOptionDialog(frame,
            "Would you like to play as X or O?", "New game",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, marks, marks[0]), -1);
        if (markChoice < 0) {
            return null; // dialog closed: quit
        }

        int startChoice = callOnEdt(() -> JOptionPane.showConfirmDialog(frame,
            "Would you like to go first?", "New game", JOptionPane.YES_NO_OPTION), -1);
        if (startChoice < 0) {
            return null;
        }

        Mark userMark = (markChoice == 0) ? Mark.Cross : Mark.Nought;
        return new GameOptions(userMark, startChoice == JOptionPane.YES_OPTION);
    }

    @Override
    public boolean promptKeepPlaying() {
        int choice = callOnEdt(() -> JOptionPane.showConfirmDialog(frame,
            status.getText() + "\nWould you like to play again?", "Game over", JOptionPane.YES_NO_OPTION), -1);
        return choice == JOptionPane.YES_OPTION;
    }

    @Override
    public boolean promptYesNo(String question) {
        int choice = callOnEdt(() -> JOptionPane.showConfirmDialog(frame,
            question, "Tic-Tac-Toe", JOptionPane.YES_NO_OPTION), -1);
        return choice == JOptionPane.YES_OPTION;
    }

    @Override
    public String promptText(String prompt) {
        return callOnEdt(() -> JOptionPane.showInputDialog(frame, prompt), null);
    }

    @Override
    public void showGoodbye() {
        runOnEdt(() -> {
            String last = status.getText().isBlank() ? "" : status.getText() + "\n";
            JOptionPane.showMessageDialog(frame, last + "Thanks for playing. See you next time!");
        });
    }

    @Override
    public void close() {
        runOnEdt(frame::dispose);
    }

    // ------------------------------------------------------ Thread helpers

    /** Runs a task on the Swing thread and waits for it to finish. */
    private static void runOnEdt(Runnable task) {
        callOnEdt(() -> {
            task.run();
            return null;
        }, null);
    }

    /** Runs a task on the Swing thread, waits, and returns its result (or fallback if interrupted). */
    private static <T> T callOnEdt(Supplier<T> task, T fallback) {
        if (SwingUtilities.isEventDispatchThread()) {
            return task.get();
        }
        AtomicReference<T> result = new AtomicReference<>(fallback);
        try {
            SwingUtilities.invokeAndWait(() -> result.set(task.get()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        }
        return result.get();
    }
}
