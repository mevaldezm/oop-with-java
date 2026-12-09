package com.tictactoe;

import com.tictactoe.core.ComputerPlayer;
import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import com.tictactoe.core.Player;
import com.tictactoe.core.UserPlayer;
import com.tictactoe.ui.GameUI;

public class GameEngine {

    private final GameUI ui;
    private int gamesPlayed = 0;

    public GameEngine(GameUI ui) {
        this.ui = ui;
    }

    public void start() {
        while (true) {
            if (gamesPlayed > 0 && !ui.promptKeepPlaying()) {
                break;
            }

            GameOptions options = ui.promptOptions();
            if (options == null) {
                break;
            }

            gamesPlayed++;
            if (!play(options)) {
                break;
            }
        }
        ui.showGoodbye();
    }

    public boolean play(final GameOptions options) {
        Mark userMark = options.userMark();
        Mark compMark = (userMark == Mark.Nought) ? Mark.Cross : Mark.Nought;

        Player user = new UserPlayer("You", userMark, ui::promptCell, ui::showMessage);
        Player computer = new ComputerPlayer("Computer", compMark);

        return options.userStarts() ? play(user, computer) : play(computer, user);
    }

    public boolean play(Player first, Player second) {
        GameBoard board = new GameBoard();
        Player current = first;
        Player other = second;

        ui.showBoard(board);

        while (!board.isFull()) {
            GamePiece move = current.nextMove(board);
            if (move == null) {
                return false;
            }

            if (!board.placePiece(move)) {
                ui.showMessage(current.getName() + " made an invalid move. Game over.");
                return false;
            }

            other.onOpponentMove(move);
            ui.showBoard(board);

            if (board.getWinningMark() != Mark.Empty) {
                ui.showMessage(current.winMessage());
                return true;
            }

            Player next = other;
            other = current;
            current = next;
        }

        ui.showMessage("It's a draw. Nobody wins.");
        return true;
    }
}
