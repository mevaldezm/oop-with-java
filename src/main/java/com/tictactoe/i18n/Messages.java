package com.tictactoe.i18n;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Translated text for the game (internationalization, "i18n").
 *
 * All text lives in src/main/resources/i18n/:
 *
 *   messages.properties      English (used when no translation exists)
 *   messages_es.properties   Spanish
 *
 * Code asks for a message by key and fills in the {0}, {1}... placeholders:
 *
 *   Messages.get("game.draw")              -> "It's a draw. Nobody wins."
 *   Messages.get("move.taken", "B2")       -> "B2 is taken. Pick an empty square."
 *
 * The language is the computer's default (Locale.getDefault()), or the one
 * given with -Dtictactoe.lang=es (or en, ...).
 */
public final class Messages {

    private static final String BUNDLE = "i18n.messages";

    private static final ResourceBundle bundle = ResourceBundle.getBundle(
        BUNDLE,
        chooseLocale(),
        // Missing language -> English (messages.properties), not the computer's language
        ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));

    private Messages() {
        // only static methods
    }

    /**
     * The text for {@code key}, with {0}, {1}... replaced by {@code args}.
     * A missing key shows as "!key!" so it is easy to spot on screen.
     */
    public static String get(String key, Object... args) {
        String pattern;
        try {
            pattern = bundle.getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";
        }
        // MessageFormat fills in the placeholders. Note: in the .properties files
        // an apostrophe must be written twice ('') because ' is MessageFormat's quote.
        return new MessageFormat(pattern, bundle.getLocale()).format(args);
    }

    private static Locale chooseLocale() {
        String lang = System.getProperty("tictactoe.lang");
        return (lang != null && !lang.isBlank()) ? Locale.forLanguageTag(lang.trim()) : Locale.getDefault();
    }
}
