package com.bookstore.util;

/** Text helpers shared by the whole application (book: section 11, static members). */
public final class StringUtil {

    private StringUtil() {
        // Only static methods: no instances
    }

    public static String toProperCase(String str) {
        if (str == null || str.isBlank()) {
            return str;
        }
        String[] words = str.trim().split("\\s+");
        for (int i = 0; i < words.length; i++) {
            words[i] = words[i].substring(0, 1).toUpperCase()
                     + words[i].substring(1).toLowerCase();
        }
        return String.join(" ", words);
    }

    /** 5555555551 -> 555-555-5551 */
    public static String formatPhoneNumber(String phone) {
        if (phone == null || phone.length() != 10) {
            return phone == null ? "" : phone;
        }
        return phone.substring(0, 3) + "-" + phone.substring(3, 6) + "-" + phone.substring(6);
    }

    /** Fills str on the right with padChar until it is length characters long. */
    public static String rightPad(String str, int length, String padChar) {
        if (str == null || str.length() >= length) {
            return str;
        }
        String pad = (padChar == null || padChar.isEmpty()) ? " " : padChar.substring(0, 1);
        return str + pad.repeat(length - str.length());
    }
}
