
public class GameBoard {

    public static final int ROWS = 3;
    public static final int COLS = 3;
    private final char[] columnNames = { 'A', 'B', 'C' };
    private final char[] rowNames = { '1', '2', '3' };
    private final Mark[][] grid;

    public GameBoard() {
        grid = new Mark[ROWS][COLS];
        reset();
    }

    private String pad(String str, char pad, int padLen) {
        StringBuilder sb = new StringBuilder(str);
        //
        for (int index = 0; index < padLen; index++) {
            sb.append(pad);
        }
        return sb.toString();
    }

    public void show() {
        String divider = pad("-", '-', 14);

        println("");
        for (char col : columnNames) {
            print("   " + col);
        }
        println("");
        println(divider);

        for (int r = 0; r < ROWS; r++) {
            print(rowNames[r] + " | ");
            for (int c = 0; c < COLS; c++) {
                print(grid[r][c] + " | ");
            }
            println("");
        }
        println(divider);
    }

    public boolean canMarkCell(String cell) {
        int row = getRow(cell);
        int col = getCol(cell);

        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return false;
        }

        return grid[row][col] == Mark.Empty;
    }

    public String getCellAsString(String cell) {
        Mark mark = getMark(cell);
        return mark == null ? null : mark.toString();
    }

    public Mark getMark(String cell) {
        int row = getRow(cell);
        int col = getCol(cell);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return null;
        }
        return grid[row][col];
    }

    public boolean markCell(String cell, Mark mark) {
        int row = getRow(cell);
        int col = getCol(cell);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return false;
        }
        grid[row][col] = mark;
        return true;
    }

    public int[] getCell(String cell) {
        int row = getRow(cell);
        int col = getCol(cell);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return null;
        }
        return new int[] { row, col };
    }

    public int[] getCell(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return null;
        }
        return new int[] { row, col };
    }

    public int getRow(String cell) {
        if (cell == null || cell.length() < 2) {
            return -1;
        }
        try {
            int row = Integer.parseInt(cell.substring(1)) - 1;
            return (row >= 0 && row < ROWS) ? row : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public int getCol(String cell) {
        if (cell == null || cell.isEmpty()) {
            return -1;
        }
        return getCol(cell.charAt(0));
    }

    private int getCol(char val) {
        int col = Character.toUpperCase(val) - 'A';
        return (col >= 0 && col < COLS) ? col : -1;
    }

    public Mark getMark(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return null;
        }
        return grid[row][col];
    }

    public boolean placePiece(GamePiece piece) {
        if (piece == null || !piece.isValid()) {
            return false;
        }
        int row = piece.getRow();
        int col = piece.getCol();
        if (grid[row][col] != Mark.Empty) {
            return false;
        }
        grid[row][col] = piece.getMark();
        return true;
    }

    public Mark getWinningMark() {
        for (int r = 0; r < ROWS; r++) {
            if (grid[r][0] != Mark.Empty && grid[r][0] == grid[r][1] && grid[r][0] == grid[r][2]) {
                return grid[r][0];
            }
        }
        for (int c = 0; c < COLS; c++) {
            if (grid[0][c] != Mark.Empty && grid[0][c] == grid[1][c] && grid[0][c] == grid[2][c]) {
                return grid[0][c];
            }
        }
        if (grid[0][0] != Mark.Empty && grid[0][0] == grid[1][1] && grid[1][1] == grid[2][2]) {
            return grid[0][0];
        }
        if (grid[0][2] != Mark.Empty && grid[0][2] == grid[1][1] && grid[1][1] == grid[2][0]) {
            return grid[0][2];
        }
        return Mark.Empty;
    }

    public int getNumCells() {
        return ROWS * COLS;
    }

    public boolean isFull() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] == Mark.Empty)
                    return false;
            }
        }
        return true;
    }

    public final void reset() {
        for (int n = 0; n < ROWS; ++n)
            for (int m = 0; m < COLS; ++m)
                grid[n][m] = Mark.Empty;
    }

    private void println(String string) {
        System.out.println(string);
    }

    private void print(String pad) {
        System.out.print(pad);
    }
}
