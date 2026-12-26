package com.dkezara.lkvalidators;

/** Text checks that both kinds of number share. */
final class Text {

    /** Longer than any number with normal spacing. Stops very long text before any other work. */
    static final int MAX_LENGTH = 40;

    private Text() {
    }

    /** Finds a problem that makes the text impossible to read, or returns null. */
    static Problem findProblem(String text, String allowedSymbols) {
        if (text == null || text.isEmpty()) {
            return Problem.EMPTY;
        }
        if (text.length() > MAX_LENGTH) {
            return Problem.TOO_LONG;
        }
        if (text.isBlank()) {
            return Problem.EMPTY;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            // Character.isDigit is also true for digits of other scripts, so it cannot be used alone.
            if (!isDigit(c) && allowedSymbols.indexOf(c) < 0) {
                return Character.isDigit(text.codePointAt(i)) ? Problem.OTHER_DIGITS : Problem.CHARACTER_NOT_ALLOWED;
            }
        }
        return null;
    }

    static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    static boolean allDigits(String text) {
        return text.chars().allMatch(c -> isDigit((char) c));
    }

    static String remove(String text, String symbols) {
        StringBuilder kept = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            if (symbols.indexOf(c) < 0) {
                kept.append(c);
            }
        }
        return kept.toString();
    }
}
