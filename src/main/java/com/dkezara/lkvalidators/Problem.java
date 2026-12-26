package com.dkezara.lkvalidators;

/** Why a value was refused. The messages never contain the value, so they are safe to show and log. */
public enum Problem {

    // Both kinds of number
    EMPTY("Nothing was entered."),
    TOO_LONG("This is too long. Enter one number only."),
    OTHER_DIGITS("Some digits are from another script. Type the digits 0 to 9."),
    CHARACTER_NOT_ALLOWED("There is a character that does not belong in this number. If you cannot see it, "
            + "type the number instead of pasting it."),

    // Phone numbers
    PHONE_START("A Sri Lankan number starts with 0 or +94."),
    PHONE_OTHER_COUNTRY("This number has the code of another country. Sri Lankan numbers use +94."),
    PHONE_ZERO_AFTER_COUNTRY_CODE("Leave out the 0 after 94. Write +94 and then the other 9 digits."),
    PHONE_SHORT_CODE("This looks like a short code, such as an emergency number. Only full phone numbers are checked."),
    PHONE_TOO_SHORT("There are not enough digits. A number has 10 digits with the first 0, or 9 digits after +94."),
    PHONE_TOO_MANY_DIGITS("There are too many digits. A number has 10 digits with the first 0, or 9 digits after +94."),
    PHONE_SPECIAL_CODE("This code is set aside for special services or networks, which are not checked here."),
    PHONE_UNKNOWN_CODE("The first digits are not a mobile code or an area code in the numbering plan."),

    // NIC numbers
    NIC_LENGTH("A new NIC number has 12 digits. An old one has 9 digits and the letter V or X."),
    NIC_LETTER_MISSING("The letter is missing. An old NIC number ends with V or X."),
    NIC_LETTER("The only letters a NIC number can end with are V and X."),
    NIC_YEAR("The first four digits must be a birth year from 1900 to this year."),
    NIC_DAY("The three digits after the year are not a possible day. They must be 001 to 366, or 501 to 866."),
    NIC_FUTURE_DATE("The birth date in this number is in the future.");

    private final String message;

    Problem(String message) {
        this.message = message;
    }

    /** The reason in plain English. */
    public String message() {
        return message;
    }
}
