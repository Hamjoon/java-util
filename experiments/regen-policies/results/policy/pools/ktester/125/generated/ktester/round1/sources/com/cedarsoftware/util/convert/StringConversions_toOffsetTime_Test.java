package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import java.time.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class StringConversions_toOffsetTime_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared Converter instance used by most tests (default options are sufficient).
     */
    private static Converter defaultConverter;

    // -----------------------------------------------------------------
    @Mock
    Converter // Mockito will inject a mock
    throwingConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter can be instantiated with its default configuration.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    private static Stream<Arguments> validIsoProvider() {
        return Stream.of(Arguments.of("Standard ISO‑8601 offset‑time with hour‑minute offset", "10:15:30+01:00", OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(1))), Arguments.of("Midnight UTC represented with the 'Z' designator", "00:00Z", OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC)), Arguments.of("Offset‑time containing fractional seconds (nanosecond precision)", "12:30:15.123456789+05:30", OffsetTime.of(12, 30, 15, 123_456_789, ZoneOffset.ofHoursMinutes(5, 30))));
    }

    private static Stream<Arguments> fallbackProvider() {
        return Stream.of(Arguments.of("Full ISO‑8601 date‑time string with positive offset", "2023-08-15T10:15:30+02:00", OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(2))), Arguments.of("Full ISO‑8601 date‑time string with negative offset", "2022-12-31T23:59:59-05:00", OffsetTime.of(23, 59, 59, 0, ZoneOffset.ofHours(-5))));
    }

    @Test
    void shouldParseIsoOffsetTimeDirectly() {
        // GIVEN
        String isoOffsetTime = "10:15:30+01:00";
        // WHEN
        OffsetTime result = StringConversions.toOffsetTime(isoOffsetTime, defaultConverter);
        // THEN
        OffsetTime expected = OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(1));
        assertEquals(expected, result);
    }

    @Test
    void shouldFallbackToOffsetDateTimeWhenIsoOffsetTimeParsingFails() {
        // GIVEN
        // This string is not a plain OffsetTime but can be parsed as an OffsetDateTime.
        String isoOffsetDateTime = "2023-03-25T10:15:30+01:00";
        // WHEN
        OffsetTime result = StringConversions.toOffsetTime(isoOffsetDateTime, converter);
        // THEN
        // The fallback should convert to OffsetDateTime first and then extract the time component.
        OffsetDateTime dateTime = OffsetDateTime.of(2023, 3, 25, 10, 15, 30, 0, ZoneOffset.ofHours(1));
        OffsetTime expected = dateTime.toOffsetTime();
        assertEquals(expected, result);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForUnparseableString() {
        // GIVEN
        String badInput = "not-a-time";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetTime(badInput, defaultConverter));
        // Verify that the exception message contains the original input for easier debugging.
        assertTrue(ex.getMessage().contains(badInput));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validIsoProvider")
    void shouldParseValidIsoOffsetTime(String description, String input, OffsetTime expected) {
        // WHEN
        OffsetTime result = StringConversions.toOffsetTime(input, defaultConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("fallbackProvider")
    void shouldFallbackToOffsetDateTimeWhenDirectParseFails(String description, String input, OffsetTime expected) {
        // WHEN
        OffsetTime result = StringConversions.toOffsetTime(input, defaultConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void shouldReturnNullForEmptyString() {
        // GIVEN
        String empty = "";
        // WHEN
        OffsetTime result = StringConversions.toOffsetTime(empty, defaultConverter);
        // THEN
        assertNull(result, "Empty string should result in null (fallback returns null).");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForNullInput() {
        // GIVEN
        Object nullInput = null;
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetTime(nullInput, defaultConverter));
        assertTrue(ex.getMessage().contains("null"), "Exception message should contain the original input.");
    }

    // -----------------------------------------------------------------
    @Test
    void shouldThrowClassCastExceptionWhenInputIsNotString() {
        // GIVEN
        Integer nonString = 12345;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toOffsetTime(nonString, defaultConverter));
    }

    @Test
    void shouldWrapConverterExceptionInIllegalArgumentException() {
        // GIVEN
        String dateTimeString = "2023-08-15T10:15:30+02:00";
        // Simulate that any conversion attempt via the mock throws a RuntimeException.
        doThrow(new RuntimeException("forced")).when(throwingConverter).convert(any(), any());
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetTime(dateTimeString, throwingConverter));
        // The cause should be the original RuntimeException (or the first parsing exception).
        assertNotNull(ex.getCause(), "Cause should be present.");
        assertTrue(ex.getCause().getMessage().contains("forced") || ex.getCause() instanceof DateTimeParseException, "Cause should reflect the converter failure.");
    }
}