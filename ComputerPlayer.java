import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ComputerPlayer implements Player {

    private final Mark mark;
    private final String name;
    private final Random rand = new Random();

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
    public GamePiece move(String cell, GameBoard board) {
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

        // 3. Pick a random empty cell
        List<int[]> emptyCells = new ArrayList<>();
        for (int r = 0; r < GameBoard.ROWS; r++) {
            for (int c = 0; c < GameBoard.COLS; c++) {
                if (board.getMark(r, c) == Mark.Empty) {
                    emptyCells.add(new int[] { r, c });
                }
            }
        }

        if (emptyCells.isEmpty()) {
            return null;
        }

        int[] choice = emptyCells.get(rand.nextInt(emptyCells.size()));
        return new GamePiece(choice[0], choice[1], mark);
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
