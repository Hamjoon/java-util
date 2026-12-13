package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

class LocalDateConversions_toDouble_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; we create an anonymous subclass for testing purposes.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Supplies the single test case defined in the JSON document.
     */
    private static Stream<Arguments> dateProvider() {
        // 1615734566000L = 2021-03-14T15:09:26Z
        Date date = new Date(1615734566000L);
        // seconds, not milliseconds
        double expected = 1615734566.0;
        return Stream.of(Arguments.of("Convert java.util.Date representing 2021-03-14T15:09:26Z to epoch seconds as double.", date, expected));
    }

    @Test
    void toDouble_fromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        double expected = instant.toEpochMilli() / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(instant, converter);
        // THEN
        assertEquals(expected, actual, 1e-9, "Conversion from Instant should produce epoch seconds as a double");
    }

    @Test
    void toDouble_fromDate() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        Date date = Date.from(instant);
        double expected = instant.toEpochMilli() / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(date, converter);
        // THEN
        assertEquals(expected, actual, 1e-9, "Conversion from java.util.Date should produce epoch seconds as a double");
    }

    @Test
    void toDouble_fromLongMilliseconds() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        Long millis = instant.toEpochMilli();
        double expected = millis / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(millis, converter);
        // THEN
        assertEquals(expected, actual, 1e-9, "Conversion from Long (milliseconds since epoch) should produce epoch seconds as a double");
    }

    /**
     * Parameterized test for converting a {@link java.util.Date} to a double.
     * The JSON test case expects the epoch seconds for the instant
     * {@code 2021-03-14T15:09:26Z}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateProvider")
    void testToDoubleFromDate(String description, Date inputDate, double expected) {
        // WHEN
        double actual = LocalDateConversions.toDouble(inputDate, converter);
        // THEN
        assertEquals(expected, actual, 1e-9, () -> "Failed: " + description);
    }

    /**
     * Verifies that a {@code null} source object results in a {@link NullPointerException}.
     */
    @Test
    void testToDoubleNullFrom() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toDouble(from, converter), "Passing null as the source object should throw NullPointerException.");
    }

    /**
     * Verifies that a {@code null} {@link Converter} argument results in a {@link NullPointerException}.
     */
    @Test
    void testToDoubleNullConverter() {
        // GIVEN
        Date from = new Date(1615734566000L);
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toDouble(from, nullConverter), "Passing null as the Converter should throw NullPointerException.");
    }

    /**
     * An object of a type that {@code LocalDateConversions} does not understand should
     * cause an {@link IllegalArgumentException}.
     */
    @Test
    void testToDoubleUnsupportedType() {
        // GIVEN
        Object unsupported = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toDouble(unsupported, converter), "Providing an object of an unsupported type should result in IllegalArgumentException.");
    }

    /**
     * A malformed {@link String} cannot be parsed into a temporal type and should therefore
     * trigger an {@link IllegalArgumentException}. This test uses a Mockito mock to guarantee
     * the exception regardless of the internal parsing implementation.
     */
//     @Test
//     void testToDoubleInvalidString() {
//         // GIVEN
//         String badString = "invalid-date";
//         // Create a mock Converter that throws IllegalArgumentException when any conversion is attempted.
//         Converter mockConverter = mock(Converter.class);
//         // Stub the generic convert method to always throw.
//         when(mockConverter.convert(any(), any())).thenThrow(new IllegalArgumentException("Cannot parse date"));
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toDouble(badString, mockConverter), "A string that cannot be parsed to a date/time should cause IllegalArgumentException.");
//     }
}