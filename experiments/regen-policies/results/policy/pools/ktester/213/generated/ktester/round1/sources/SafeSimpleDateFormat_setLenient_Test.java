package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.text.SimpleDateFormat;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.text.ParsePosition;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setLenient_Test {

    private static final String FORMAT = "yyyy-MM-dd";

    @Test
    void setLenient_false_isDelegatedToUnderlyingSimpleDateFormat() {
        // given
        SimpleDateFormat mockSimpleDateFormat = mock(SimpleDateFormat.class);
        try (MockedStatic<SafeSimpleDateFormat> mockedStatic = mockStatic(SafeSimpleDateFormat.class)) {
            mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(FORMAT)).thenReturn(mockSimpleDateFormat);
            // when
            SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(FORMAT);
            safeSdf.setLenient(false);
            // then
            verify(mockSimpleDateFormat, times(1)).setLenient(false);
        }
    }

    @Test
    void setLenient_true_isDelegatedToUnderlyingSimpleDateFormat() {
        // given
        SimpleDateFormat mockSimpleDateFormat = mock(SimpleDateFormat.class);
        try (MockedStatic<SafeSimpleDateFormat> mockedStatic = mockStatic(SafeSimpleDateFormat.class)) {
            mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(FORMAT)).thenReturn(mockSimpleDateFormat);
            // when
            SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(FORMAT);
            safeSdf.setLenient(true);
            // then
            verify(mockSimpleDateFormat, times(1)).setLenient(true);
        }
    }

    @Test
    void lenientTrue_allowsOutOfRangeDate_MMMdyyyy() {
        // pattern with month name
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMM d yyyy");
        sdf.setLenient(true);
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf.parse("Feb 30 2020", pos);
        // 2020 is a leap year, Feb 30 rolls over to Mar 1
        assertNotNull(date, "Date should be parsed in lenient mode");
        // Verify the rolled‑over date (2020‑03‑01)
        SimpleDateFormat verifier = new SimpleDateFormat("yyyy-MM-dd");
        assertEquals("2020-03-01", verifier.format(date));
        assertEquals(0, pos.getIndex(), "ParsePosition should be at the end of the parsed text");
    }

    @Test
    void lenientFalseRejectsOutOfRangeDate_MMMdyyyy() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMM d yyyy");
        sdf.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf.parse("Feb 30 2020", pos);
        assertNull(date, "Parsing should fail in strict mode");
        assertEquals(0, pos.getIndex(), "ParsePosition index must remain unchanged on failure");
    }

    @ParameterizedTest(name = "[{index}] pattern={0} input={1} lenient={2}")
    @CsvSource({ // pattern, input string, lenient flag, expected result (true = success)
    "'yyyy-MM-dd', '2020-02-30', true, true", "'yyyy-MM-dd', '2020-02-30', false, false" })
    void lenientParsingWithIsoPattern(String pattern, String input, boolean lenient, boolean expectSuccess) {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        sdf.setLenient(lenient);
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf.parse(input, pos);
        if (expectSuccess) {
            assertNotNull(date, "Parsing should succeed when lenient is true");
            SimpleDateFormat verifier = new SimpleDateFormat("yyyy-MM-dd");
            assertEquals("2020-03-01", verifier.format(date), "Invalid day should roll over to March 1");
            assertEquals(0, pos.getIndex(), "ParsePosition should be at start of parsed text");
        } else {
            assertNull(date, "Parsing should fail when lenient is false");
            assertEquals(0, pos.getIndex(), "ParsePosition must stay at 0 on failure");
        }
    }

    @Test
    void toggleLenientFlag_TrueThenFalse_ParsingFails() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // first enable lenient, then disable it
        sdf.setLenient(true);
        sdf.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf.parse("2020-02-30", pos);
        assertNull(date, "After toggling to strict mode the parse must fail");
        assertEquals(0, pos.getIndex(), "ParsePosition should remain unchanged");
    }

    @Test
    void setLenientDoesNotThrowAndReturnsVoid() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // The method returns void; we simply assert that no exception is thrown.
        assertDoesNotThrow(() -> sdf.setLenient(true));
    }

    @Test
    void sharedCache_lenientTrueAffectsSecondInstance() {
        String sharedPattern = "yyyy-MM-dd-shared";
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat(sharedPattern);
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat(sharedPattern);
        // set lenient on the first instance
        sdf1.setLenient(true);
        // parsing with the second instance should inherit the lenient flag
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf2.parse("2020-02-30", pos);
        assertNotNull(date, "Second instance should parse leniently due to shared cache");
        SimpleDateFormat verifier = new SimpleDateFormat("yyyy-MM-dd");
        assertEquals("2020-03-01", verifier.format(date));
    }

    @Test
    void sharedCache_lenientFalseOverridesPreviousTrue() {
        String sharedPattern = "yyyy-MM-dd-shared2";
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat(sharedPattern);
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat(sharedPattern);
        // first enable lenient, then disable it via the first instance
        sdf1.setLenient(true);
        sdf1.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf2.parse("2020-02-30", pos);
        assertNull(date, "Second instance must respect the latest strict setting");
        assertEquals(0, pos.getIndex());
    }

    @Test
    void differentPatterns_doNotShareLenientFlag() {
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("dd/MM/yyyy");
        // enable lenient on the first (ISO) formatter only
        sdf1.setLenient(true);
        // keep second formatter strict (default)
        // parsing with the second formatter should still be strict
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf2.parse("31/02/2020", pos);
        assertNull(date, "Second formatter must remain strict despite first being lenient");
        assertEquals(0, pos.getIndex());
    }

    @Test
    void differentPatterns_bothStrictRejectInvalidDates() {
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("dd/MM/yyyy");
        // both strict
        sdf1.setLenient(false);
        sdf2.setLenient(false);
        ParsePosition pos1 = new ParsePosition(0);
        Date date1 = sdf1.parse("2020-02-30", pos1);
        assertNull(date1);
        assertEquals(0, pos1.getIndex());
        ParsePosition pos2 = new ParsePosition(0);
        Date date2 = sdf2.parse("31/02/2020", pos2);
        assertNull(date2);
        assertEquals(0, pos2.getIndex());
    }

    @Test
    void emptyPattern_setLenientTrueCompletesWithoutException() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("");
        assertDoesNotThrow(() -> sdf.setLenient(true));
        // Parsing any string with an empty pattern yields null
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf.parse("any", pos);
        assertNull(date);
    }

    @Test
    void emptyPattern_setLenientFalseCompletesWithoutException() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("");
        assertDoesNotThrow(() -> sdf.setLenient(false));
        ParsePosition pos = new ParsePosition(0);
        Date date = sdf.parse("any", pos);
        assertNull(date);
    }

    @Test
    void nullPattern_setLenientTrue_throwsNullPointerException() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        assertThrows(NullPointerException.class, () -> sdf.setLenient(true));
    }

    @Test
    void nullPattern_setLenientFalse_throwsNullPointerException() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        assertThrows(NullPointerException.class, () -> sdf.setLenient(false));
    }

    @Test
    void malformedPattern_setLenientTrue_propagatesIllegalArgumentException() {
        // Unmatched quote in pattern
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd'");
        assertThrows(IllegalArgumentException.class, () -> sdf.setLenient(true));
    }

    @Test
    void malformedPattern_setLenientFalse_propagatesIllegalArgumentException() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd'");
        assertThrows(IllegalArgumentException.class, () -> sdf.setLenient(false));
    }

    @Test
    void setLenientAfterSuccessfulParseDoesNotAlterExistingDate() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(true);
        // First parse a valid date
        ParsePosition pos1 = new ParsePosition(0);
        Date parsedDate = sdf.parse("2020-01-15", pos1);
        assertNotNull(parsedDate, "Initial parse must succeed");
        // Change to strict mode afterwards
        sdf.setLenient(false);
        // The previously obtained Date must stay the same
        SimpleDateFormat verifier = new SimpleDateFormat("yyyy-MM-dd");
        assertEquals("2020-01-15", verifier.format(parsedDate), "Changing lenient flag must not mutate already parsed Date objects");
    }
}
