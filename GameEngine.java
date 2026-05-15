
import java.util.Scanner;

class GameOptions {

    char userMark;
    char gameMark;
    char starter;
}

class GameEngine {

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
        char choice = 'N';

        if (gamesPlayed > 0) {

            print("\nKeep playing, (Y, N)?: ");
            choice = scan.next().toUpperCase().charAt(0);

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

        TicTac tic = new TicTac();
        Winner winner = Winner.None;
        int moves = 0;

        tic.setMarks(options.userMark);

        if (options.starter == 'N') {
            tic.play();
            moves++;
        }

        tic.print();

        while (moves < tic.getNumCells()) {

            System.out.print("\nEnter a cell (A1, B2,...): ");
            String cell = scan.next().toUpperCase();

            if (cell.length() > 0 && cell.charAt(0) == 'Q')
                stop();

            if (tic.play(cell)) {
                moves++;
                winner = tic.checkWinner();

                if (winner == Winner.None && moves < tic.getNumCells()) {
                    tic.play();
                    moves++;
                    winner = tic.checkWinner();
                }
                tic.print();

                if (winner == Winner.User) {
                    println("You won !!");
                    return;
                } else if (winner == Winner.Game) {
                    println("Computer won!!");
                    return;
                }
            } else {
                println("You entered an invalid or occupied cell. Try again.");
            }
        }

        println("Draw. Neither won !!");
    } // play

    public void stop() {
        println("Thank you for playing");
        System.exit(0);
    }

}
