package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringConversions_toYear_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options.
        // The Converter class now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------------
     *  Group: Integer parsing from string
     * ------------------------------------------------------------- */
    private static Stream<Arguments> integerParsingProvider() {
        return Stream.of(Arguments.of("2022", Year.of(2022), "plain 4‑digit year"), Arguments.of("  2022  ", Year.of(2022), "year with surrounding whitespace"));
    }

    /* -------------------------------------------------------------
     *  Group: Fallback parsing from ISO date string
     * ------------------------------------------------------------- */
    private static Stream<Arguments> fallbackIsoProvider() {
        return Stream.of(Arguments.of("2022-03-15T10:15:30Z", Year.of(2022), "ISO‑8601 instant"), Arguments.of("03/15/2022 10:15:30", Year.of(2022), "locale‑specific date‑time"));
    }

    /* -------------------------------------------------------------
     *  Group: Parsing from java.util.Date
     * ------------------------------------------------------------- */
    private static Stream<Arguments> dateParsingProvider() {
        return Stream.of(Arguments.of(Date.from(Instant.parse("2025-01-01T00:00:00Z")), Year.of(2025), "Date representing 2025‑01‑01"), Arguments.of(createUtcCalendar(1999, Calendar.JUNE, 30).getTime(), Year.of(1999), "Calendar‑derived Date for 1999‑06‑30"));
    }

    private static Calendar createUtcCalendar(int year, int month, int day) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(year, month, day);
        return cal;
    }

    /* -------------------------------------------------------------
     *  Group: Null and empty string handling
     * ------------------------------------------------------------- */
    private static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(Arguments.of(null, null, "null input"), Arguments.of("   ", null, "string containing only whitespace"));
    }

    /* -------------------------------------------------------------
     *  Group: Invalid non‑numeric string leading to exception
     * ------------------------------------------------------------- */
    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("abcd", "abcd"), Arguments.of("20-20", "20-20"));
    }

    @Test
    void parsesSimpleFourDigitYearString() {
        Year result = StringConversions.toYear("2023", converter);
        assertEquals(Year.of(2023), result);
    }

    @Test
    void trimsAndParsesYearStringWithWhitespace() {
        Year result = StringConversions.toYear("  1999  ", converter);
        assertEquals(Year.of(1999), result);
    }

    @Test
    void fallsBackToZonedDateTimeConversionWhenStringCannotBeParsed() {
        // A java.util.Date can be converted by the Converter to a ZonedDateTime.
        Date date = Date.from(Instant.parse("2015-03-25T12:34:56Z"));
        Year result = StringConversions.toYear(date, converter);
        assertEquals(Year.of(2015), result);
    }

    @Test
    void returnsNullWhenBothParsingAndZonedDateTimeConversionYieldNull() {
        // Passing null should result in a null return (parse fails, conversion returns null).
        Year result = StringConversions.toYear(null, converter);
        assertNull(result);
    }

    @Test
    void throwsIllegalArgumentExceptionWhenParsingAndConversionBothFail() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear("not-a-year", converter));
        // Verify that the message contains the original (un‑trimmed) input.
        assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from 'not-a-year'"), "Exception message should mention the original value");
        // The cause should be the original parsing exception.
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("integerParsingProvider")
    void parsesIntegerString(String input, Year expected, String description) {
        Year result = StringConversions.toYear(input, null);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fallbackIsoProvider")
    void fallsBackToZonedDateTimeWhenStringIsNotAnInt(String input, Year expected, String description) {
        Year result = StringConversions.toYear(input, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("dateParsingProvider")
    void parsesDateOrCalendarViaZonedDateTime(Object input, Year expected, String description) {
        Year result = StringConversions.toYear(input, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nullAndEmptyProvider")
    void returnsNullWhenInputIsNullOrBlank(Object input, Year expected, String description) {
        Year result = StringConversions.toYear(input, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] Invalid string ''{0}''")
    @MethodSource("invalidStringProvider")
    void throwsIllegalArgumentExceptionWhenBothParsingAndFallbackFail(String input, String original) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(input, null));
        assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from '" + original + "'"), "Exception message must contain the original input");
        assertNotNull(ex.getCause(), "Cause should be the original parsing exception");
    }

    /* -------------------------------------------------------------
     *  Group: ClassCastException fallback with non‑string numeric
     * ------------------------------------------------------------- */
    @Test
    void integerInputFallsBackToEpochMilliseconds() {
        // 1234 milliseconds after epoch => year 1970
        Year result = StringConversions.toYear(1234, null);
        assertEquals(Year.of(1970), result);
    }

    /* -------------------------------------------------------------
     *  Group: Out‑of‑range year via fallback ZonedDateTime
     * ------------------------------------------------------------- */
    @Test
    void outOfRangeYearFromZonedDateTimeCausesIllegalArgumentException() {
        String hugeYear = "1000000000-01-01T00:00:00Z";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(hugeYear, null));
        assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from '" + hugeYear + "'"));
    }

    /* -------------------------------------------------------------
     *  Group: ClassCastException with unsupported type
     * ------------------------------------------------------------- */
    @Test
    void booleanInputResultsInIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(true, null));
        assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from 'true'"));
    }

    /* -------------------------------------------------------------
     *  Group: Converter exception during fallback conversion
     * ------------------------------------------------------------- */
    @Test
    void converterExceptionDuringFallbackIsWrappedInIllegalArgumentException() {
        // Mock the static call to StringConversions.toZonedDateTime to throw.
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
            mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenThrow(new RuntimeException("Converter failure"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear("invalid-date", null));
            assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from 'invalid-date'"));
            assertNotNull(ex.getCause(), "The cause should be the RuntimeException from the mocked static method");
        }
    }
}