package com.dkezara.lkvalidators;

import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * A Sri Lankan National Identity Card number with a correct format.
 *
 * <pre>
 * Old: 90 001 000 1 V      year, day, serial number, check digit, letter
 * New: 1990 001 0000 1     year, day, serial number, check digit, sometimes written with a letter
 * </pre>
 *
 * For women, 500 is added to the day. The number gives away a birth date and a gender, so treat it
 * as personal data.
 */
public final class NicNumber {

    /** The two ways to write the number. */
    public enum Format { OLD, NEW }

    /** The gender coded in the number. */
    public enum Gender { MALE, FEMALE }

    private static final String SEPARATORS = " -";
    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int FIRST_YEAR = 1900;
    private static final int FEMALE_DAYS = 500;
    private static final int LAST_DAY = 366;
    private static final int LEAP_DAY = 60;
    private static final int[] CHECK_WEIGHTS = {8, 4, 3, 2, 7, 6, 5, 7, 4, 3, 2};

    private final Format format;
    private final String digits;
    private final boolean unneededLetter;

    private NicNumber(Format format, String digits, boolean unneededLetter) {
        this.format = format;
        this.digits = digits;
        this.unneededLetter = unneededLetter;
    }

    /** Checks an old or new NIC number, with or without spaces and hyphens. Never throws, also not for null. */
    public static CheckResult<NicNumber> check(String text) {
        return check(text, LocalDate.now(ZoneId.of("Asia/Colombo")));
    }

    /** The same check with a chosen date for today. Useful in tests. */
    public static CheckResult<NicNumber> check(String text, LocalDate today) {
        Objects.requireNonNull(today, "today");
        Problem problem = Text.findProblem(text, SEPARATORS + LETTERS);
        if (problem != null) {
            return CheckResult.refused(problem);
        }

        String number = Text.remove(text, SEPARATORS).toUpperCase(Locale.ROOT);
        if (number.isEmpty()) {
            return CheckResult.refused(Problem.EMPTY);
        }
        if (number.length() == 9 && Text.allDigits(number)) {
            return CheckResult.refused(Problem.NIC_LETTER_MISSING);
        }


        boolean hasLetter = !Text.isDigit(number.charAt(number.length() - 1));
        String digits = hasLetter ? number.substring(0, number.length() - 1) : number;
        boolean isNew = digits.length() == 12;
        boolean isOld = digits.length() == 9 && hasLetter;
        if (!Text.allDigits(digits) || !isNew && !isOld) {
            return CheckResult.refused(Problem.NIC_LENGTH);
        }
        if (hasLetter && !number.endsWith("V") && !number.endsWith("X")) {
            return CheckResult.refused(Problem.NIC_LETTER);
        }

        NicNumber nic;
        if (isNew) {
            // Many people add the old letter to a new number, so it is accepted and gets a note.
            nic = new NicNumber(Format.NEW, digits, hasLetter);
        } else {
            // The official change to 12 digits: 19 in front and a 0 before the last four digits.
            nic = new NicNumber(Format.OLD, "19" + digits.substring(0, 5) + "0" + digits.substring(5), false);
        }

        if (nic.birthYear() < FIRST_YEAR || nic.birthYear() > today.getYear()) {
            return CheckResult.refused(Problem.NIC_YEAR);
        }
        if (nic.dayOfYear() < 1 || nic.dayOfYear() > LAST_DAY) {
            return CheckResult.refused(Problem.NIC_DAY);
        }
        if (nic.birthDate().filter(date -> date.isAfter(today)).isPresent()) {
            return CheckResult.refused(Problem.NIC_FUTURE_DATE);
        }
        return CheckResult.accepted(nic);
    }

    /** How the number was written. */
    public Format format() {
        return format;
    }

    /** The 12-digit form. For an old number this follows the rule published by the DRP. */
    public String twelveDigits() {
        return digits;
    }

    public int birthYear() {
        return Integer.parseInt(digits.substring(0, 4));
    }

    public Gender gender() {
        return codedDay() > FEMALE_DAYS ? Gender.FEMALE : Gender.MALE;
    }

    /**
     * The birth date coded in the number, or empty for 29 February in a year that had none.
     *
     * <p>Days are counted as if every year had a 29 February. This is common practice, not a rule we
     * could confirm, so look at {@link #notes()} and never use the date as proof of age.
     */
    public Optional<LocalDate> birthDate() {
        int day = dayOfYear();
        if (!Year.isLeap(birthYear())) {
            if (day == LEAP_DAY) {
                return Optional.empty();
            }
            if (day > LEAP_DAY) {
                day--;
            }
        }
        return Optional.of(LocalDate.ofYearDay(birthYear(), day));
    }

    /** Things to know about this number, such as a last digit that does not fit. */
    public List<Note> notes() {
        List<Note> notes = new ArrayList<>();
        if (unneededLetter) {
            notes.add(Note.LETTER_NOT_NEEDED);
        }
        int expected = expectedCheckDigit();
        if (birthYear() > 1999 || expected == 10 || expected == 11) {
            notes.add(Note.CHECK_DIGIT_NOT_CHECKED);
        } else if (expected != digitAt(11)) {
            notes.add(Note.CHECK_DIGIT_DIFFERS);
        }
        if (!Year.isLeap(birthYear())) {
            if (dayOfYear() == LEAP_DAY) {
                notes.add(Note.BIRTH_DATE_UNKNOWN);
            } else if (dayOfYear() > LEAP_DAY && dayOfYear() < LAST_DAY) {
                notes.add(Note.BIRTH_DATE_UNCERTAIN);
            }
        }
        return List.copyOf(notes);
    }

    private int codedDay() {
        return Integer.parseInt(digits.substring(4, 7));
    }

    private int dayOfYear() {
        return codedDay() > FEMALE_DAYS ? codedDay() - FEMALE_DAYS : codedDay();
    }

    /** The formula in the LIFe standard. It can give 10 or 11, which do not fit in one digit. */
    private int expectedCheckDigit() {
        int sum = 0;
        for (int i = 0; i < CHECK_WEIGHTS.length; i++) {
            sum += digitAt(i) * CHECK_WEIGHTS[i];
        }
        return 11 - sum % 11;
    }

    private int digitAt(int index) {
        return digits.charAt(index) - '0';
    }

    /** Two objects are equal when their 12-digit forms are equal, also if one was written in the old way. */
    @Override
    public boolean equals(Object other) {
        return other instanceof NicNumber that && digits.equals(that.digits);
    }

    @Override
    public int hashCode() {
        return digits.hashCode();
    }

    /** Hides the number, so that logging this object by mistake does not leak it. */
    @Override
    public String toString() {
        return "NicNumber[hidden]";
    }
}
