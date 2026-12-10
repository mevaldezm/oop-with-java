package com.tictactoe.prefs;

import com.tictactoe.core.GameOptions;
import com.tictactoe.core.Mark;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

/**
 * Remembers the player's game options between runs, in a .properties file:
 *
 *   # Tic-Tac-Toe preferences
 *   mark=X
 *   userStarts=true
 *
 * By default the file is ~/.tictactoe/game.properties (in the user's home folder).
 * Another file can be chosen with -Dtictactoe.prefs=path/to/file.properties.
 */
public class GamePreferences {

    private static final String MARK = "mark";
    private static final String USER_STARTS = "userStarts";

    private final Path file;

    /** Uses the default file, or the one given with -Dtictactoe.prefs=... */
    public GamePreferences() {
        this(defaultFile());
    }

    public GamePreferences(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    /**
     * Reads the saved options. Returns an empty Optional if nothing was saved yet,
     * or if the file can't be read or contains unexpected values.
     */
    public Optional<GameOptions> load() {
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        Properties props = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            props.load(in);
        } catch (IOException e) {
            return Optional.empty();
        }

        String mark = props.getProperty(MARK, "").trim().toUpperCase();
        String userStarts = props.getProperty(USER_STARTS, "").trim().toLowerCase();
        if (!(mark.equals("X") || mark.equals("O")) || !(userStarts.equals("true") || userStarts.equals("false"))) {
            return Optional.empty();
        }
        Mark userMark = mark.equals("X") ? Mark.Cross : Mark.Nought;
        return Optional.of(new GameOptions(userMark, Boolean.parseBoolean(userStarts)));
    }

    /** Saves the options, creating the folder if needed. Returns false if saving failed. */
    public boolean save(GameOptions options) {
        Properties props = new Properties();
        props.setProperty(MARK, options.userMark().toString()); // "X" or "O"
        props.setProperty(USER_STARTS, String.valueOf(options.userStarts()));
        try {
            Path folder = file.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                props.store(out, "Tic-Tac-Toe preferences");
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static Path defaultFile() {
        String custom = System.getProperty("tictactoe.prefs");
        if (custom != null && !custom.isBlank()) {
            return Path.of(custom);
        }
        return Path.of(System.getProperty("user.home"), ".tictactoe", "game.properties");
    }
}
