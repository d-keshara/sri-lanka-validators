package com.dkezara.lkvalidators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Every number here is made up and has the serial number 000 or 0000. */
class NicNumberTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private static NicNumber accepted(String text) {
        CheckResult<NicNumber> result = NicNumber.check(text, TODAY);
        assertEquals(Optional.empty(), result.problem());
        return result.value().orElseThrow();
    }

    private static LocalDate birthDate(String text) {
        return accepted(text).birthDate().orElseThrow();
    }

    @ParameterizedTest
    @ValueSource(strings = {"900010001V", "900010001v", "900010001X", "90 001 0001 V", "90-001-0001-x"})
    void readsAnOldNumber(String text) {
        NicNumber nic = accepted(text);
        assertEquals(NicNumber.Format.OLD, nic.format());
        assertEquals("199000100001", nic.twelveDigits());
        assertEquals(1990, nic.birthYear());
        assertEquals(LocalDate.of(1990, 1, 1), nic.birthDate().orElseThrow());
        assertEquals(NicNumber.Gender.MALE, nic.gender());
        assertEquals(List.of(), nic.notes());
    }

    @Test
    void readsANewNumber() {
        NicNumber nic = accepted("1990 532 0000 9");
        assertEquals(NicNumber.Format.NEW, nic.format());
        assertEquals(LocalDate.of(1990, 2, 1), nic.birthDate().orElseThrow());
        assertEquals(NicNumber.Gender.FEMALE, nic.gender());
        assertEquals(List.of(), nic.notes());
    }

    @ParameterizedTest
    @ValueSource(strings = {"199000100001V", "199000100001v", "199000100001X", "1990 001 0000 1 V"})
    void acceptsALetterAfterANewNumberWithANote(String text) {
        NicNumber nic = accepted(text);
        assertEquals(NicNumber.Format.NEW, nic.format());
        assertEquals("199000100001", nic.twelveDigits());
        assertEquals(List.of(Note.LETTER_NOT_NEEDED), nic.notes());
        assertEquals(accepted("199000100001"), nic);
    }

    @Test
    void oldAndNewFormsOfOneNumberAreEqual() {
        assertEquals(accepted("900010001V"), accepted("199000100001"));
        assertEquals(accepted("900010001V").hashCode(), accepted("199000100001").hashCode());
    }

    @ParameterizedTest
    @CsvSource({
            "'',EMPTY",
            "-,EMPTY",
            "900010001,NIC_LETTER_MISSING",
            "900010001A,NIC_LETTER",
            "9000100011,NIC_LENGTH",
            "90001000V,NIC_LENGTH",
            "V900010001,NIC_LENGTH",
            "19900010000,NIC_LENGTH",
            "1990001000011,NIC_LENGTH",
            "199000100001A,NIC_LETTER",
            "2003000000000V,NIC_LENGTH",
            "19900010000V,NIC_LENGTH",
            "1990A0100001V,NIC_LENGTH",
            "HELLO,NIC_LENGTH",
            "90001/0001V,CHARACTER_NOT_ALLOWED",
            "189900100000,NIC_YEAR",
            "202700100000,NIC_YEAR",
            "202636500000,NIC_FUTURE_DATE"})
    void refusesWithTheRightReason(String text, Problem reason) {
        CheckResult<NicNumber> result = NicNumber.check(text, TODAY);
        assertEquals(Optional.of(reason), result.problem());
        assertTrue(result.value().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"000", "367", "499", "500", "867", "999"})
    void refusesImpossibleDays(String day) {
        assertEquals(Optional.of(Problem.NIC_DAY), NicNumber.check("90" + day + "0000V", TODAY).problem());
        assertEquals(Optional.of(Problem.NIC_DAY), NicNumber.check("1990" + day + "00000", TODAY).problem());
    }

    @ParameterizedTest
    @ValueSource(strings = {"001", "366", "501", "866"})
    void acceptsTheFirstAndLastDays(String day) {
        assertTrue(NicNumber.check("1990" + day + "00000", TODAY).isAccepted());
    }

    @Test
    void acceptsEveryYearAndDayInTheNewFormat() {
        for (int year = 1900; year < TODAY.getYear(); year++) {
            for (int day = 1; day <= 366; day++) {
                assertTrue(NicNumber.check(year + String.format("%03d", day) + "00000", TODAY).isAccepted());
                assertTrue(NicNumber.check(year + String.format("%03d", day + 500) + "00000", TODAY).isAccepted());
            }
        }
    }

    @Test
    void countsDaysInALeapYear() {
        assertEquals(LocalDate.of(1988, 2, 29), birthDate("880600001V"));
        assertEquals(LocalDate.of(1988, 3, 1), birthDate("880610000V"));
        assertEquals(LocalDate.of(1988, 12, 31), birthDate("883660000V"));
        assertFalse(accepted("880610000V").notes().contains(Note.BIRTH_DATE_UNCERTAIN));
    }

    @Test
    void countsDaysInANormalYearAsIfItHadALeapDay() {
        assertEquals(LocalDate.of(1990, 2, 28), birthDate("900590000V"));
        assertEquals(LocalDate.of(1990, 3, 1), birthDate("900610009V"));
        assertEquals(LocalDate.of(1990, 12, 31), birthDate("903660000V"));
        assertEquals(List.of(Note.BIRTH_DATE_UNCERTAIN), accepted("900610009V").notes());
    }

    @Test
    void aLeapDayInANormalYearHasNoDateAndANote() {
        NicNumber nic = accepted("900600003V");
        assertEquals(Optional.empty(), nic.birthDate());
        assertEquals(List.of(Note.BIRTH_DATE_UNKNOWN), nic.notes());
    }

    @Test
    void centuryYearsFollowTheLeapYearRule() {
        assertEquals(Optional.empty(), accepted("000600000V").birthDate());
        assertEquals(LocalDate.of(2000, 2, 29), birthDate("200006000000"));
    }

    @Test
    void aWrongCheckDigitGivesANoteButIsNotRefused() {
        assertEquals(List.of(Note.CHECK_DIGIT_DIFFERS), accepted("900010002V").notes());
    }

    @Test
    void aCheckDigitTheFormulaDoesNotCoverIsNeverShownAsChecked() {
        // Born in 2000 or later, and formula results of 10 and 11.
        assertEquals(List.of(Note.CHECK_DIGIT_NOT_CHECKED), accepted("200400100000").notes());
        assertEquals(List.of(Note.CHECK_DIGIT_NOT_CHECKED), accepted("905010000V").notes());
        assertEquals(List.of(Note.CHECK_DIGIT_NOT_CHECKED), accepted("900100000V").notes());
    }

    @Test
    void todayMustBeGiven() {
        assertThrows(NullPointerException.class, () -> NicNumber.check("900010001V", null));
    }
}
