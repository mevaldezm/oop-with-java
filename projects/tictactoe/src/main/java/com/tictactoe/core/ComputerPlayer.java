package com.tictactoe.core;

import com.tictactoe.i18n.Messages;

public class ComputerPlayer implements Player {

    private final Mark mark;
    private final String name;

    public ComputerPlayer(String name, Mark mark) {
        this.name = name;
        this.mark = mark;
    }

    @Override
    public Mark getMark() {
        return mark;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String winMessage() {
        return Messages.get("game.computerWins");
    }

    @Override
    public GamePiece nextMove(GameBoard board) {
        if (board == null) {
            return null;
        }

        // 1. Try to win
        GamePiece winningMove = findCompletingMove(board, mark);
        if (winningMove != null) {
            return winningMove;
        }

        // 2. Block opponent from winning
        Mark opponentMark = (mark == Mark.Cross) ? Mark.Nought : Mark.Cross;
        GamePiece blockingMove = findCompletingMove(board, opponentMark);
        if (blockingMove != null) {
            return blockingMove;
        }

        // 3. Pick Center, Corners, Sides in that order
        if (board.getMark(1, 1) == Mark.Empty) {
            return new GamePiece(1, 1, mark);
        }

        int[][] corners = { { 0, 0 }, { 0, 2 }, { 2, 0 }, { 2, 2 } };
        for (int[] corner : corners) {
            if (board.getMark(corner[0], corner[1]) == Mark.Empty) {
                return new GamePiece(corner[0], corner[1], mark);
            }
        }

        int[][] sides = { { 0, 1 }, { 1, 0 }, { 1, 2 }, { 2, 1 } };
        for (int[] side : sides) {
            if (board.getMark(side[0], side[1]) == Mark.Empty) {
                return new GamePiece(side[0], side[1], mark);
            }
        }

        return null;
    }

    private GamePiece findCompletingMove(GameBoard board, Mark targetMark) {
        int[][][] lines = {
            // Rows
            { { 0, 0 }, { 0, 1 }, { 0, 2 } },
            { { 1, 0 }, { 1, 1 }, { 1, 2 } },
            { { 2, 0 }, { 2, 1 }, { 2, 2 } },
            // Columns
            { { 0, 0 }, { 1, 0 }, { 2, 0 } },
            { { 0, 1 }, { 1, 1 }, { 2, 1 } },
            { { 0, 2 }, { 1, 2 }, { 2, 2 } },
            // Diagonals
            { { 0, 0 }, { 1, 1 }, { 2, 2 } },
            { { 2, 0 }, { 1, 1 }, { 0, 2 } }
        };

        for (int[][] line : lines) {
            int targetCount = 0;
            int emptyRow = -1;
            int emptyCol = -1;

            for (int[] pos : line) {
                Mark current = board.getMark(pos[0], pos[1]);
                if (current == targetMark) {
                    targetCount++;
                } else if (current == Mark.Empty) {
                    emptyRow = pos[0];
                    emptyCol = pos[1];
                }
            }

            if (targetCount == 2 && emptyRow != -1) {
                return new GamePiece(emptyRow, emptyCol, mark);
            }
        }

        return null;
    }
}
