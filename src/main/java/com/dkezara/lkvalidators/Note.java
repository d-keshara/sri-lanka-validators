package com.dkezara.lkvalidators;

/** Something to know about an accepted number. A note does not mean that the number is wrong. */
public enum Note {

    MOBILE_CODE_NOT_CONFIRMED("The numbering plan sets aside every 07 code for mobile phones, but we found no "
            + "source that shows this code in use."),
    LETTER_NOT_NEEDED("A new NIC number officially has 12 digits and no letter, so the letter was left out."),
    CHECK_DIGIT_DIFFERS("The last digit is not the one that the published formula gives. It may be a typing "
            + "mistake, so compare it with the card."),
    CHECK_DIGIT_NOT_CHECKED("The last digit was not checked, because the published formula does not cover this number."),
    BIRTH_DATE_UNCERTAIN("The birth date may be one day later. We found no official rule for counting the days "
            + "after February in this year."),
    BIRTH_DATE_UNKNOWN("The day number is for 29 February, but this year had no such day. Ask for the birth date.");

    private final String message;

    Note(String message) {
        this.message = message;
    }

    /** The note in plain English. */
    public String message() {
        return message;
    }
}
