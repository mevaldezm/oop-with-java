import java.util.Scanner;

class TicTacToe {

    static int game_count = 0;
    private static final Scanner scan = new Scanner(System.in);

    public static void main(String[] args) {

        GameOptions options = new GameOptions();

        while (true) {
            menu(options);
            play(options);
        }
    }

    public static final void println(Object obj) {
        System.out.println(obj);
    }

    public static final void print(Object obj) {
        System.out.print(obj);
    }

    public static void menu(GameOptions options) {
        char choice = 'N';

        if (game_count > 0) {

            print("\nKeep playing, (Y, N)?: ");
            choice = scan.next().toUpperCase().charAt(0);

            if (choice != 'Y')
                bye();
        }

        game_count++;
        println("Enter (Q) at any prompt to quit");

        do {
            print("Enter a mark (X, O): ");
            options.userMark = scan.next().toUpperCase().charAt(0);

            if (options.userMark == 'Q') {
                bye();
            }

        } while (options.userMark != 'X' && options.userMark != 'O');
        
        do {
            print("Enter (Y) to play first, (N) for computer: ");
            options.starter = scan.next().toUpperCase().charAt(0);

            if (options.starter == 'Q') {
                bye();
            }

        } while (options.starter != 'Y' && options.starter != 'N');

    } // menu

    public static void play(final GameOptions options) {

        TicTac tic = new TicTac();
        Winner winner = Winner.NONE;
        int moves = 0;

        tic.setMarks(options.userMark);

        if (options.starter == 'N') {
            tic.play();
            moves++;
        }

        tic.print();

        while (moves < TicTac.CELLS) {

            System.out.print("\nEnter a cell (A1, B2,...): ");
            String cell = scan.next().toUpperCase();

            if (cell.length() > 0 && cell.charAt(0) == 'Q')
                bye();

            if (tic.play(cell)) {
                moves++;
                winner = tic.checkWinner();

                if (winner == Winner.NONE && moves < TicTac.CELLS) {
                    tic.play();
                    moves++;
                    winner = tic.checkWinner();
                }
                tic.print();

                if (winner == Winner.USER) {
                    println("You won !!");
                    return;
                } else if (winner == Winner.GAME) {
                    println("Computer won!!");
                    return;
                }
            } else {
                println("You entered an invalid or occupied cell. Try again.");
            }
        }
        
        println("Draw. Neither won !!");
    } // play

    public static void bye() {
        println("Thank you for playing");
        System.exit(0);
    }

}
