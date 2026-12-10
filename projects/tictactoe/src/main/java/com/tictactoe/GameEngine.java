package com.tictactoe;

import com.tictactoe.core.ComputerPlayer;
import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import com.tictactoe.core.Player;
import com.tictactoe.core.UserPlayer;
import com.tictactoe.i18n.Messages;
import com.tictactoe.prefs.GamePreferences;
import com.tictactoe.ui.GameUI;
import java.util.Optional;

public class GameEngine {

    private final GameUI ui;
    private final GamePreferences preferences;
    private int gamesPlayed = 0;

    /** Uses the default preferences file (~/.tictactoe/game.properties). */
    public GameEngine(GameUI ui) {
        this(ui, new GamePreferences());
    }

    /** The preferences are passed in ("dependency injection"), e.g. a test file. */
    public GameEngine(GameUI ui, GamePreferences preferences) {
        this.ui = ui;
        this.preferences = preferences;
    }

    public void start() {
        while (true) {
            if (gamesPlayed > 0 && !ui.promptKeepPlaying()) {
                break;
            }

            GameOptions options = chooseOptions();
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

    /**
     * Offers the saved options first ("Play as X and go first, like last time?").
     * Otherwise asks for new ones and offers to save them. Returns null to quit.
     */
    private GameOptions chooseOptions() {
        Optional<GameOptions> saved = preferences.load();
        if (saved.isPresent() && ui.promptYesNo(sameAsLastTime(saved.get()))) {
            return saved.get();
        }

        GameOptions chosen = ui.promptOptions();
        if (chosen != null && !chosen.equals(saved.orElse(null))
                && ui.promptYesNo(Messages.get("prefs.saveQuestion"))) {
            ui.showMessage(preferences.save(chosen)
                ? Messages.get("prefs.saved")
                : Messages.get("prefs.saveFailed", preferences.getFile()));
        }
        return chosen;
    }

    /**
     * "Play as X and go first, like last time?" or
     * "... let the computer go first ...".
     * Two whole sentences rather than one sentence glued from pieces: word order
     * differs between languages, so each translation needs the full sentence.
     */
    private static String sameAsLastTime(GameOptions options) {
        String key = options.userStarts() ? "prefs.sameGoFirst"
                                          : "prefs.sameComputerFirst";
        return Messages.get(key, options.userMark());
    }

    public boolean play(final GameOptions options) {
        Mark userMark = options.userMark();
        Mark compMark = (userMark == Mark.Nought) ? Mark.Cross : Mark.Nought;

        Player user = new UserPlayer("You", userMark,
                                     ui::promptCell, ui::showMessage);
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
                ui.showMessage(Messages.get("game.invalidMove", current.getName()));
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

        ui.showMessage(Messages.get("game.draw"));
        return true;
    }
}
