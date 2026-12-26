package com.dkezara.lkvalidators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Input that is empty, very long, damaged or written to cause trouble, and the promise not to leak it. */
class HostileInputTest {

    private static void bothRefuse(String text, Problem reason) {
        assertEquals(Optional.of(reason), PhoneNumber.check(text).problem());
        assertEquals(Optional.of(reason), NicNumber.check(text).problem());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "      ", "- -"})
    void nothingToRead(String text) {
        bothRefuse(text, Problem.EMPTY);
    }

    @Test
    void veryLongText() {
        bothRefuse("0".repeat(5_000_000), Problem.TOO_LONG);
        bothRefuse(" ".repeat(41), Problem.TOO_LONG);
        bothRefuse("0710000000" + " ".repeat(31), Problem.TOO_LONG);
    }

    @Test
    void digitsFromOtherScripts() {
        String arabicZero = "\u0660";
        String sinhalaZero = "\u0DE6";
        String wideZero = "\uFF10";
        String mathZero = "\uD835\uDFCE";
        for (String zero : new String[] {arabicZero, sinhalaZero, wideZero, mathZero}) {
            bothRefuse("071000000" + zero, Problem.OTHER_DIGITS);
            bothRefuse(zero.repeat(10), Problem.OTHER_DIGITS);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0710000000\n", "0710000000\r\nadmin", "071\t0000000", "071\u00000000000", "071\u00A00000000",
            "\u202A0710000000", "071\u200B0000000", "071\u20110000000", "071\uD8350000000", "<b>071</b>", "0' OR '1'='1"})
    void hiddenAndUnexpectedCharacters(String text) {
        bothRefuse(text, Problem.CHARACTER_NOT_ALLOWED);
    }

    @Test
    void lettersThatOnlyLookLikeVAreRefused() {
        assertEquals(Optional.of(Problem.CHARACTER_NOT_ALLOWED), NicNumber.check("900010001\u0475").problem());
        assertEquals(Optional.of(Problem.CHARACTER_NOT_ALLOWED), NicNumber.check("900010001\u2164").problem());
    }

    @Test
    void randomTextNeverThrows() {
        Random random = new Random(7);
        String characters = "0123456789+-() vVxX\u0660\u202A\uD835\n";
        for (int i = 0; i < 200_000; i++) {
            StringBuilder text = new StringBuilder();
            for (int length = random.nextInt(16); length > 0; length--) {
                text.append(characters.charAt(random.nextInt(characters.length())));
            }
            CheckResult<PhoneNumber> phone = PhoneNumber.check(text.toString());
            CheckResult<NicNumber> nic = NicNumber.check(text.toString());
            assertFalse(phone.isAccepted() && nic.isAccepted());
            assertTrue(phone.isAccepted() ? phone.problem().isEmpty() : phone.value().isEmpty());
            phone.value().ifPresent(number -> assertNotNull(number.notes()));
            nic.value().ifPresent(number -> assertNotNull(number.notes()));
        }
    }

    @Test
    void textFormsNeverContainTheNumber() {
        CheckResult<PhoneNumber> phone = PhoneNumber.check("0710000000");
        CheckResult<NicNumber> nic = NicNumber.check("900010001V");
        assertEquals("CheckResult[accepted]", phone.toString());
        assertEquals("CheckResult[accepted]", nic.toString());
        assertEquals("PhoneNumber[hidden]", phone.value().orElseThrow().toString());
        assertEquals("NicNumber[hidden]", nic.value().orElseThrow().toString());
        assertEquals("CheckResult[refused: PHONE_TOO_SHORT]", PhoneNumber.check("071000").toString());
    }

    @ParameterizedTest
    @EnumSource(Problem.class)
    void everyProblemHasAMessage(Problem problem) {
        assertTrue(problem.message().endsWith("."));
    }

    @ParameterizedTest
    @EnumSource(Note.class)
    void everyNoteHasAMessage(Note note) {
        assertFalse(note.message().isBlank());
        assertTrue(note.message().endsWith("."));
    }
}
