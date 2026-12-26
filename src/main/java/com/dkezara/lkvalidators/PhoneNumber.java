package com.dkezara.lkvalidators;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * A Sri Lankan phone number with a correct format.
 *
 * <p>It does not name an operator. A code such as 077 shows who first received the range, and with
 * number portability a person can keep the number and change the operator.
 */
public final class PhoneNumber {

    /** The kind of number, taken from its code. */
    public enum Kind { MOBILE, FIXED }

    private static final String SEPARATORS = " -()";
    private static final int NATIONAL_LENGTH = 9;

    /** Area codes in Annex 1 of the TRCSL numbering plan, without the first 0. */
    private static final Map<String, String> AREAS = Map.ofEntries(
            Map.entry("11", "Colombo"), Map.entry("21", "Jaffna"), Map.entry("23", "Mannar"),
            Map.entry("24", "Vavuniya"), Map.entry("25", "Anuradhapura"), Map.entry("26", "Trincomalee"),
            Map.entry("27", "Polonnaruwa"), Map.entry("31", "Negombo"), Map.entry("32", "Chilaw"),
            Map.entry("33", "Gampaha"), Map.entry("34", "Kalutara"), Map.entry("35", "Kegalle"),
            Map.entry("36", "Avissawella"), Map.entry("37", "Kurunegala"), Map.entry("38", "Panadura"),
            Map.entry("41", "Matara"), Map.entry("45", "Ratnapura"), Map.entry("47", "Hambantota"),
            Map.entry("51", "Hatton"), Map.entry("52", "Nuwara Eliya"), Map.entry("54", "Nawalapitiya"),
            Map.entry("55", "Badulla"), Map.entry("57", "Bandarawela"), Map.entry("63", "Ampara"),
            Map.entry("65", "Batticaloa"), Map.entry("66", "Matale"), Map.entry("67", "Kalmunai"),
            Map.entry("81", "Kandy"), Map.entry("91", "Galle"));

    /** Reserved, satellite, private and overlay codes in the plan, and the 08 service codes such as 0800. */
    private static final Set<String> SPECIAL_CODES =
            Set.of("12", "17", "19", "60", "80", "82", "83", "84", "85", "86", "87", "88", "89");

    /** 07 codes for which we found no sign of use. */
    private static final Set<String> UNCONFIRMED_MOBILE_CODES = Set.of("73", "79");

    private final String national;

    private PhoneNumber(String national) {
        this.national = national;
    }

    /**
     * Checks a phone number written as 0..., +94..., 94... or 0094..., with or without spaces,
     * hyphens and brackets. Never throws, also not for null.
     */
    public static CheckResult<PhoneNumber> check(String text) {
        Problem problem = Text.findProblem(text, SEPARATORS + "+");
        if (problem != null) {
            return CheckResult.refused(problem);
        }

        String number = Text.remove(text, SEPARATORS);
        if (number.lastIndexOf('+') > 0) {
            return CheckResult.refused(Problem.CHARACTER_NOT_ALLOWED);
        }
        if (Text.remove(number, "+").isEmpty()) {
            return CheckResult.refused(Problem.EMPTY);
        }

        String national;
        if (number.startsWith("+94")) {
            national = number.substring(3);
        } else if (number.startsWith("0094")) {
            national = number.substring(4);
        } else if (number.startsWith("+") || number.startsWith("00")) {
            return CheckResult.refused(Problem.PHONE_OTHER_COUNTRY);
        } else if (number.startsWith("0")) {
            return checkNational(number.substring(1));
        } else if (number.startsWith("94") && number.length() > NATIONAL_LENGTH) {
            national = number.substring(2);
        } else if (number.startsWith("1") && number.length() >= 3 && number.length() <= 5) {
            return CheckResult.refused(Problem.PHONE_SHORT_CODE);
        } else {
            return CheckResult.refused(Problem.PHONE_START);
        }

        if (national.startsWith("0")) {
            return CheckResult.refused(Problem.PHONE_ZERO_AFTER_COUNTRY_CODE);
        }
        return checkNational(national);
    }

    private static CheckResult<PhoneNumber> checkNational(String national) {
        if (national.length() < NATIONAL_LENGTH) {
            return CheckResult.refused(Problem.PHONE_TOO_SHORT);
        }
        if (national.length() > NATIONAL_LENGTH) {
            return CheckResult.refused(Problem.PHONE_TOO_MANY_DIGITS);
        }
        String code = national.substring(0, 2);
        if (SPECIAL_CODES.contains(code)) {
            return CheckResult.refused(Problem.PHONE_SPECIAL_CODE);
        }
        if (!code.startsWith("7") && !AREAS.containsKey(code)) {
            return CheckResult.refused(Problem.PHONE_UNKNOWN_CODE);
        }
        return CheckResult.accepted(new PhoneNumber(national));
    }

    public Kind kind() {
        return national.startsWith("7") ? Kind.MOBILE : Kind.FIXED;
    }

    /** The area of a fixed number, or empty for a mobile number. */
    public Optional<String> area() {
        return Optional.ofNullable(AREAS.get(national.substring(0, 2)));
    }

    /** One standard form for storing and comparing, such as +94710000000. */
    public String international() {
        return "+94" + national;
    }

    /** The form used inside Sri Lanka, such as 0710000000. */
    public String local() {
        return "0" + national;
    }

    /** Things to know about this number. Often empty. */
    public List<Note> notes() {
        return UNCONFIRMED_MOBILE_CODES.contains(national.substring(0, 2))
                ? List.of(Note.MOBILE_CODE_NOT_CONFIRMED)
                : List.of();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PhoneNumber that && national.equals(that.national);
    }

    @Override
    public int hashCode() {
        return national.hashCode();
    }

    /** Hides the number, so that logging this object by mistake does not leak it. */
    @Override
    public String toString() {
        return "PhoneNumber[hidden]";
    }
}
