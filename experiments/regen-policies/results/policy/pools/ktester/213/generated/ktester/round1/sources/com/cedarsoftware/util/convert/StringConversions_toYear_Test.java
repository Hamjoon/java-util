package com.cedarsoftware.util.convert;

import java.time.Year;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringConversions_toYear_Test {

    /**
     * Shared Converter instance used by the tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract, so we create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy.
        converter = null;
    }

    /**
     * Numeric year parsing – simple 4‑digit strings (with optional whitespace).
     */
    private static Stream<Arguments> numericYearProvider() {
        return Stream.of(Arguments.of("2023", Year.of(2023), "plain 4‑digit year"), Arguments.of("   2022   ", Year.of(2022), "year string with leading/trailing spaces"));
    }

    /**
     * Null or empty input handling – should return {@code null}.
     */
    private static Stream<Arguments> nullOrEmptyProvider() {
        return Stream.of(Arguments.of(null, null, "null reference"), Arguments.of("   ", null, "whitespace‑only string"));
    }

    /**
     * Fallback to {@code ZonedDateTime} parsing – ISO‑8601 strings.
     */
    private static Stream<Arguments> zonedDateTimeFallbackProvider() {
        return Stream.of(Arguments.of("2021-05-10T12:34:56Z", Year.of(2021), "full ISO‑8601 timestamp with Zulu zone"), Arguments.of("2020-12-31", Year.of(2020), "date‑only ISO string (default zone)"));
    }

    /**
     * Cases where {@code toZonedDateTime} returns {@code null} – method should return {@code null}.
     */
    private static Stream<Arguments> zonedDateTimeReturnsNullProvider() {
        return Stream.of(Arguments.of("not-a-date", null, "unrecognizable date string"));
    }

    /**
     * Invalid format – both integer parsing and ZonedDateTime conversion fail.
     */
    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(Arguments.of("abcXYZ", "Unable to parse 4-digit year from 'abcXYZ'"));
    }

    /**
     * Non‑String inputs – should raise {@link ClassCastException}.
     */
    private static Stream<Arguments> nonStringProvider() {
        return Stream.of(Arguments.of(123, "Integer input"), Arguments.of(new Object(), "generic Object input"));
    }

    @Test
    void toYear_ParsesSimpleFourDigitString() {
        Object source = "2023";
        Year result = StringConversions.toYear(source, converter);
        assertEquals(Year.of(2023), result);
    }

    @Test
    void toYear_TrimsWhitespaceBeforeParsing() {
        Object source = "   1998   ";
        Year result = StringConversions.toYear(source, converter);
        assertEquals(Year.of(1998), result);
    }

    @Test
    void toYear_FallsBackToZonedDateTimeParsing() {
        // ISO‑8601 format that StringConversions.toZonedDateTime understands.
        Object source = "2005-12-31T23:59:59Z";
        Year result = StringConversions.toYear(source, converter);
        assertEquals(Year.of(2005), result);
    }

    @Test
    void toYear_NullSource_ThrowsNullPointerException() {
        Object source = null;
        assertThrows(NullPointerException.class, () -> StringConversions.toYear(source, converter));
    }

    @Test
    void toYear_UnparsableString_ThrowsIllegalArgumentException() {
        Object source = "not-a-year-or-date";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(source, converter));
        // The original implementation wraps the parsing exception and includes the original
        // string value in the message.
        assertTrue(ex.getMessage().contains("Unable to parse 4-digit year from"));
        assertTrue(ex.getMessage().contains("not-a-year-or-date"));
        // The cause should be the first parsing exception (NumberFormatException or DateTimeParseException)
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "numeric parsing – {2}")
    @MethodSource("numericYearProvider")
    void toYear_ParsesNumericYear(String input, Year expected, String _description) {
        Year result = StringConversions.toYear(input, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "null/empty handling – {2}")
    @MethodSource("nullOrEmptyProvider")
    void toYear_NullOrEmptyInput_ReturnsNull(String input, Year expected, String _description) {
        Year result = StringConversions.toYear(input, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "fallback via ZonedDateTime – {2}")
    @MethodSource("zonedDateTimeFallbackProvider")
    void toYear_FallbackToZonedDateTime(String input, Year expected, String _description) {
        Year result = StringConversions.toYear(input, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "ZonedDateTime conversion returns null – {2}")
    @MethodSource("zonedDateTimeReturnsNullProvider")
    void toYear_ZonedDateTimeReturnsNull(String input, Year expected, String _description) {
        // Force toZonedDateTime to return null irrespective of its real implementation.
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> StringConversions.toZonedDateTime(input, converter)).thenReturn(null);
            Year result = StringConversions.toYear(input, converter);
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "invalid format – expects IllegalArgumentException – {0}")
    @MethodSource("illegalArgumentProvider")
    void toYear_InvalidFormat_ThrowsIllegalArgumentException(String input, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(input, converter));
        // Verify that the message contains the trimmed original string.
        assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message [" + ex.getMessage() + "] should contain [" + expectedMessageFragment + "]");
        // The cause should be the original parsing exception (NumberFormatException or DateTimeParseException).
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "non‑String input – expects ClassCastException – {1}")
    @MethodSource("nonStringProvider")
    void toYear_NonStringInput_ThrowsClassCastException(Object input, String _description) {
        assertThrows(ClassCastException.class, () -> StringConversions.toYear(input, converter));
    }
}
