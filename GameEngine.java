
import java.util.Scanner;

public class GameEngine {

    private int gamesPlayed = 0;
    private final Scanner scan = new Scanner(System.in);

    public void start() {

        GameOptions options = new GameOptions();

        while (true) {
            menu(options);
            play(options);
        }
    }

    public final void println(Object obj) {
        System.out.println(obj);
    }

    public final void print(Object obj) {
        System.out.print(obj);
    }

    public void menu(GameOptions options) {
        if (gamesPlayed > 0) {

            print("\nKeep playing, (Y, N)?: ");
            char choice = scan.next().toUpperCase().charAt(0);

            if (choice != 'Y')
                stop();
        }

        gamesPlayed++;
        println("\nEnter (Q) at any prompt to quit");

        do {
            print("Enter a mark (X, O): ");
            options.userMark = scan.next().toUpperCase().charAt(0);

            if (options.userMark == 'Q') {
                stop();
            }

        } while (options.userMark != 'X' && options.userMark != 'O');

        do {
            print("Enter (Y) to play first, (N) for computer: ");
            options.starter = scan.next().toUpperCase().charAt(0);

            if (options.starter == 'Q') {
                stop();
            }

        } while (options.starter != 'Y' && options.starter != 'N');

    } // menu

    public void play(final GameOptions options) {

        GameBoard board = new GameBoard();
        Mark userMark = options.userMark == 'X' ? Mark.Cross : Mark.Nought;
        Mark compMark = userMark == Mark.Nought ? Mark.Cross : Mark.Nought;

        Player user = new UserPlayer("You", userMark);
        Player computer = new ComputerPlayer("Computer", compMark);

        if (options.starter == 'N') {
            board.placePiece(computer.move(null, board));
        }

        board.show();

        while (!board.isFull()) {

            print("\nEnter a cell (A1, B2,...): ");
            String cell = scan.next().toUpperCase();

            if (!cell.isEmpty() && cell.charAt(0) == 'Q')
                stop();

            GamePiece userMove = user.move(cell, board);
            if (userMove != null && board.placePiece(userMove)) {
                Winner winner = checkWinner(board, userMark);

                if (winner == Winner.None && !board.isFull()) {
                    board.placePiece(computer.move(null, board));
                    winner = checkWinner(board, userMark);
                }
                board.show();

                if (winner == Winner.User) {
                    println(user.getName() + " won !!");
                    return;
                } else if (winner == Winner.Game) {
                    println(computer.getName() + " won!!");
                    return;
                }
            } else {
                println("You entered an invalid or occupied cell. Try again.");
            }
        }

        println("Draw. Neither won !!");
    } // play

    private Winner checkWinner(GameBoard board, Mark userMark) {
        Mark winningMark = board.getWinningMark();
        if (winningMark == Mark.Empty) {
            return Winner.None;
        }
        return winningMark == userMark ? Winner.User : Winner.Game;
    }

    public void stop() {
        try (scan) {
            println("Thank you for playing");
        }
        System.exit(0);
    }

}
