package com.tictactoe;

import com.tictactoe.core.ComputerPlayer;
import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import com.tictactoe.core.Player;
import com.tictactoe.core.UserPlayer;
import com.tictactoe.core.Winner;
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
        GameBoard board = new GameBoard();
        Mark userMark = options.userMark();
        Mark compMark = (userMark == Mark.Nought) ? Mark.Cross : Mark.Nought;

        Player user = new UserPlayer("You", userMark);
        Player computer = new ComputerPlayer("Computer", compMark);

        if (!options.userStarts()) {
            board.placePiece(computer.move(null, board));
        }

        ui.showBoard(board);

        while (!board.isFull()) {
            String cell = ui.promptCell();
            if (cell == null) {
                return false;
            }

            GamePiece userMove = user.move(cell, board);
            if (userMove != null && board.placePiece(userMove)) {
                Winner winner = checkWinner(board, userMark);

                if (winner == Winner.None && !board.isFull()) {
                    board.placePiece(computer.move(null, board));
                    winner = checkWinner(board, userMark);
                }
                ui.showBoard(board);

                if (winner == Winner.User) {
                    ui.showMessage(user.getName() + " won !!");
                    return true;
                } else if (winner == Winner.Game) {
                    ui.showMessage(computer.getName() + " won!!");
                    return true;
                }
            } else {
                ui.showMessage("You entered an invalid or occupied cell. Try again.");
            }
        }

        ui.showMessage("Draw. Neither won !!");
        return true;
    }

    private Winner checkWinner(GameBoard board, Mark userMark) {
        Mark winningMark = board.getWinningMark();
        if (winningMark == Mark.Empty) {
            return Winner.None;
        }
        return winningMark == userMark ? Winner.User : Winner.Game;
    }
}
