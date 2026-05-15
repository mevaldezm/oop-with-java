
import java.util.Random;
import java.util.ArrayList;
import java.util.List;

enum Winner {
    None,
    Game,
    User,
    Draw;

    @Override
    public String toString() {
        switch (this) {
            case None:
                return "None";
            case Game:
                return "Game";
            case User:
                return "User";
            case Draw:
                return "Draw";
            default:
                return "Unknown";
        }
    }
}

enum Mark {

    Empty(' '),
    Nought('O'),
    Cross('X');

    private char mark;

    private Mark(char mark) {
        this.mark = mark;
    }

    @Override
    public String toString() {

        return String.valueOf(mark);
    }
}

class TicTac {

    private Mark[][] grid;
    private final char[] cols;
    private Mark userMark;
    private Mark gameMark;
    //
    private final int ROWS = 3;
    private final int COLS = 3;

    public final int getNumCells() {
        return ROWS * COLS;
    }

    private final Random rand = new Random();

    //
    public TicTac() {

        grid = new Mark[ROWS][COLS];
        cols = new char[] { 'A', 'B', 'C' };
        reset();
    }

    public String rightPad(String str, char pad, int padLen) {

        StringBuilder sb = new StringBuilder(str);
        //
        for (int index = 0; index < padLen; index++) {
            sb.append(pad);
        }
        return sb.toString();
    }

    private int getCol(char val) {
        int col = Character.toUpperCase(val) - 'A';
        return (col >= 0 && col < COLS) ? col : -1;
    }

    public void play() {

        List<int[]> emptyCells = new ArrayList<>();

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] == Mark.Empty) {
                    emptyCells.add(new int[] { r, c });
                }
            }
        }

        if (!emptyCells.isEmpty()) {
            int[] cell = emptyCells.get(rand.nextInt(emptyCells.size()));
            grid[cell[0]][cell[1]] = gameMark;
        }
    }

    public boolean play(final String cell) {
        if (cell == null || cell.length() < 2)
            return false;

        int col = getCol(cell.charAt(0));
        int row = Integer.parseInt(cell.substring(1)) - 1;

        if (col < 0 || col >= COLS || row < 0 || row >= ROWS)
            return false;

        if (grid[row][col] == Mark.Empty) {
            grid[row][col] = userMark;
            return true;
        }
        return false;
    }

    public void setMarks(char mark) {
        switch (mark) {
            case 'X':
                userMark = Mark.Cross;
                break;
            case 'O':
                userMark = Mark.Nought;
                break;
            default:
                break;
        }
        gameMark = userMark == Mark.Nought ? Mark.Cross : Mark.Nought;
    }

    private Winner markToWinner(Mark mark) {
        return mark == userMark ? Winner.User : Winner.Game;
    }

    public Winner checkWinner() {

        // check rows
        for (short n = 0; n < ROWS; n++)
            if (grid[n][0] != Mark.Empty && grid[n][0] == grid[n][1] && grid[n][0] == grid[n][2])
                return markToWinner(grid[n][0]);

        // check columns
        for (short n = 0; n < COLS; n++)
            if (grid[0][n] != Mark.Empty && grid[0][n] == grid[1][n] && grid[0][n] == grid[2][n])
                return markToWinner(grid[0][n]);

        // check diagonal
        if (grid[0][0] != Mark.Empty && grid[0][0] == grid[1][1] && grid[1][1] == grid[2][2])
            return markToWinner(grid[0][0]);

        if (grid[0][2] != Mark.Empty && grid[0][2] == grid[1][1] && grid[1][1] == grid[2][0])
            return markToWinner(grid[0][2]);

        return Winner.None;
    }

    public void reset() {
        for (short n = 0; n < ROWS; ++n)
            for (short m = 0; m < COLS; ++m)
                grid[n][m] = Mark.Empty;
    }

    boolean placeMark(Mark smark, Mark mark) {
        // Check rows
        for (short n = 0; n < ROWS; n++) {
            if (grid[n][0] == smark && grid[n][1] == smark && grid[n][2] == Mark.Empty) {
                grid[n][2] = mark;
                return true;
            } else if (grid[n][0] == Mark.Empty && grid[n][1] == smark && grid[n][2] == smark) {
                grid[n][0] = mark;
                return true;
            } else if (grid[n][0] == smark && grid[n][1] == Mark.Empty && grid[n][2] == smark) {
                grid[n][1] = mark;
                return true;
            }
        } // for

        // check columns
        for (short n = 0; n < COLS; n++) {
            if (grid[0][n] == smark && grid[1][n] == smark && grid[2][n] == Mark.Empty) {
                grid[2][n] = mark;
                return true;
            } else if (grid[0][n] == Mark.Empty && grid[1][n] == smark && grid[2][n] == smark) {
                grid[0][n] = mark;
                return true;
            } else if (grid[0][n] == smark && grid[1][n] == Mark.Empty && grid[2][n] == smark) {
                grid[1][n] = mark;
                return true;
            }
        } // for

        // check diagonal downward
        if (grid[0][0] == Mark.Empty && grid[1][1] == smark && grid[2][2] == smark) {
            grid[0][0] = mark;
            return true;
        } else if (grid[0][0] == smark && grid[1][1] == Mark.Empty && grid[2][2] == smark) {
            grid[1][1] = mark;
            return true;
        } else if (grid[0][0] == smark && grid[1][1] == smark && grid[2][2] == Mark.Empty) {
            grid[2][2] = mark;
            return true;
        }
        // check diagonal upward
        if (grid[2][0] == Mark.Empty && grid[1][1] == smark && grid[0][2] == smark) {
            grid[2][0] = mark;
            return true;
        } else if (grid[2][0] == smark && grid[1][1] == Mark.Empty && grid[0][2] == smark) {
            grid[1][1] = mark;
            return true;
        } else if (grid[2][0] == smark && grid[1][1] == smark && grid[0][2] == Mark.Empty) {
            grid[0][2] = mark;
            return true;
        }
        return false;
    }

    public void print() {

        String divider = rightPad("-", '-', 14);

        System.out.println();

        for (char c : cols) {
            System.out.printf("   %c", c);
        }
        System.out.println();
        System.out.println(divider);

        for (short r = 0; r < ROWS; ++r) {
            System.out.print((r + 1) + " | ");
            for (short c = 0; c < COLS; ++c)
                System.out.print((grid[r][c]) + " | ");
            System.out.println();
        }
        System.out.println(divider);

    }

}
