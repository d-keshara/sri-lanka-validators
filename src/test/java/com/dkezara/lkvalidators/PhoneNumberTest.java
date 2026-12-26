package com.dkezara.lkvalidators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Every number here is made up and has zeros after the code. */
class PhoneNumberTest {

    private static PhoneNumber accepted(String text) {
        CheckResult<PhoneNumber> result = PhoneNumber.check(text);
        assertEquals(Optional.empty(), result.problem());
        return result.value().orElseThrow();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0710000000", "071 000 0000", "071-000-0000", "(071) 0000000", " 0710000000 ",
            "+94710000000", "+94 71 000 0000", "94710000000", "0094710000000", "0094 71 000 0000"})
    void everyWayOfWritingGivesTheSameNumber(String text) {
        PhoneNumber number = accepted(text);
        assertEquals("+94710000000", number.international());
        assertEquals("0710000000", number.local());
        assertEquals(PhoneNumber.Kind.MOBILE, number.kind());
        assertEquals(Optional.empty(), number.area());
        assertEquals(accepted("0710000000"), number);
        assertEquals(accepted("0710000000").hashCode(), number.hashCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"070", "071", "072", "074", "075", "076", "077", "078"})
    void acceptsMobileCodes(String code) {
        PhoneNumber number = accepted(code + "0000000");
        assertEquals(PhoneNumber.Kind.MOBILE, number.kind());
        assertEquals(List.of(), number.notes());
    }

    @ParameterizedTest
    @ValueSource(strings = {"073", "079"})
    void mobileCodesWithoutASourceGetANote(String code) {
        assertEquals(List.of(Note.MOBILE_CODE_NOT_CONFIRMED), accepted(code + "0000000").notes());
    }

    @ParameterizedTest
    @CsvSource({
            "011,Colombo", "021,Jaffna", "023,Mannar", "024,Vavuniya", "025,Anuradhapura", "026,Trincomalee",
            "027,Polonnaruwa", "031,Negombo", "032,Chilaw", "033,Gampaha", "034,Kalutara", "035,Kegalle",
            "036,Avissawella", "037,Kurunegala", "038,Panadura", "041,Matara", "045,Ratnapura", "047,Hambantota",
            "051,Hatton", "052,Nuwara Eliya", "054,Nawalapitiya", "055,Badulla", "057,Bandarawela", "063,Ampara",
            "065,Batticaloa", "066,Matale", "067,Kalmunai", "081,Kandy", "091,Galle"})
    void acceptsEveryAreaCodeInThePlan(String code, String area) {
        PhoneNumber number = accepted(code + "0000000");
        assertEquals(PhoneNumber.Kind.FIXED, number.kind());
        assertEquals(Optional.of(area), number.area());
    }

    @ParameterizedTest
    @CsvSource({
            "710000000,PHONE_START",
            "5,PHONE_START",
            "+10000000000,PHONE_OTHER_COUNTRY",
            "0010000000000,PHONE_OTHER_COUNTRY",
            "+940710000000,PHONE_ZERO_AFTER_COUNTRY_CODE",
            "+94 (0)71 000 0000,PHONE_ZERO_AFTER_COUNTRY_CODE",
            "119,PHONE_SHORT_CODE",
            "1919,PHONE_SHORT_CODE",
            "071000000,PHONE_TOO_SHORT",
            "0,PHONE_TOO_SHORT",
            "+94,PHONE_TOO_SHORT",
            "+9471000000,PHONE_TOO_SHORT",
            "07100000000,PHONE_TOO_MANY_DIGITS",
            "+947100000000,PHONE_TOO_MANY_DIGITS",
            "0600000000,PHONE_SPECIAL_CODE",
            "0800000000,PHONE_SPECIAL_CODE",
            "0420000000,PHONE_UNKNOWN_CODE",
            "0990000000,PHONE_UNKNOWN_CODE",
            "071+0000000,CHARACTER_NOT_ALLOWED",
            "++94710000000,CHARACTER_NOT_ALLOWED",
            "071.000.0000,CHARACTER_NOT_ALLOWED",
            "071000000O,CHARACTER_NOT_ALLOWED",
            "+,EMPTY",
            "(),EMPTY"})
    void refusesWithTheRightReason(String text, Problem reason) {
        CheckResult<PhoneNumber> result = PhoneNumber.check(text);
        assertEquals(Optional.of(reason), result.problem());
        assertTrue(result.value().isEmpty());
    }

    @Test
    void differentNumbersAreNotEqual() {
        assertNotEquals(accepted("0710000000"), accepted("0720000000"));
    }
}
