package com.cedarsoftware.util.convert;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toString_Test {

    /**
     * Mocked Converter – the method under test does not actually use it, but the signature requires it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple concrete subclass used only to obtain a non‑null {@link Converter}
     * instance.  The conversion method never invokes any behaviour on it.
     */
//     private static class NoOpConverter extends Converter {
        // No additional behaviour required.
    }

    /**
     * Provides all test scenarios described in the JSON specification.
     *
     * The {@code expected} element can be:
     * <ul>
     *   <li>a {@link String} – the exact ISO‑formatted result expected</li>
     *   <li>a {@link Class}&lt;? extends Throwable&gt; – the exception that must be thrown</li>
     *   <li>a {@link Pattern} – a regex that the result must match (used for the
     *       “matches ISO_LOCAL_DATE_TIME pattern” case)</li>
     * </ul>
     */
    private static Stream<Arguments> provideToStringCases() {
        // reusable non‑null converter instance
        Converter nonNullConverter = dummyConverter();
        // pattern that matches any valid ISO_LOCAL_DATE_TIME string
        Pattern isoPattern = Pattern.compile("^\\d{4,}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\.\\d+)?$");
        return Stream.of(// 1. Standard case
        Arguments.of(LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000), null, "2023-05-17T14:30:45.123", "Standard case: a typical LocalDateTime instance is formatted to ISO_LOCAL_DATE_TIME string."), // 2. Edge case – epoch start
        Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0), null, "1970-01-01T00:00:00", "Edge case: the epoch start (minimum time components) should be formatted without fractional seconds."), // 3. Upper bound case
        Arguments.of(LocalDateTime.of(9999, 12, 31, 23, 59, 59, 999_999_999), null, "9999-12-31T23:59:59.999999999", "Upper bound case: the maximum representable LocalDateTime should retain full nanosecond precision."), // 4. Null input – expect NPE
        Arguments.of(null, null, NullPointerException.class, "Null input: casting null to LocalDateTime yields null and calling format throws NPE."), // 5. Wrong type – expect ClassCastException
        Arguments.of("2023-05-17T14:30:45", null, ClassCastException.class, "Wrong type: passing a String instead of LocalDateTime causes a ClassCastException on cast."), // 6. Non‑null converter – result must match ISO pattern
        Arguments.of(LocalDateTime.now(), nonNullConverter, isoPattern, "Non‑null converter: the method ignores the converter argument, so behavior is identical to the standard case."), // 7. Minimal non‑zero nanosecond fraction
        Arguments.of(LocalDateTime.of(2023, 5, 17, 14, 30, 45, 1), null, "2023-05-17T14:30:45.000000001", "Minimal non‑zero nanosecond fraction: verifies that a single nanosecond is rendered with nine‑digit precision."), // 8. Fraction with trailing zeros
        Arguments.of(LocalDateTime.of(2023, 5, 17, 14, 30, 45, 120_000_000), null, "2023-05-17T14:30:45.12", "Fraction with trailing zeros: 120 ms should be formatted as \".12\" (two decimal places) without unnecessary trailing zeros."), // 9. Year less than four digits (padding)
        Arguments.of(LocalDateTime.of(5, 1, 1, 0, 0, 0, 0), null, "0005-01-01T00:00:00", "Year less than four digits: ISO format must pad the year to four digits."), // 10. Negative year handling
        Arguments.of(LocalDateTime.of(-5, 1, 1, 0, 0, 0, 0), null, "-0005-01-01T00:00:00", "Negative year handling: verifies that a negative year is rendered with a leading minus sign and zero‑padded year field."), // 11. Single‑digit month and day (zero‑padding)
        Arguments.of(LocalDateTime.of(2023, 2, 3, 4, 5, 6, 0), null, "2023-02-03T04:05:06", "Single‑digit month and day: ensures proper zero‑padding of month, day, hour, minute and second fields."), // 12. Non‑null converter that would fail if used (but is ignored)
        Arguments.of(LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_456_789), dummyConverter(), "2023-05-17T14:30:45.123456789", "Non‑null converter that would fail if used: the method should ignore the converter argument, producing the same ISO string."));
    }

    /**
     * Helper that creates a minimal, non‑null {@link Converter} instance.
     * {@link Converter} is {@code final} and requires a {@link ConverterOptions}
     * argument for construction.
     */
    private static Converter dummyConverter() {
        return Mockito.mock(Converter.class);
    }

    @Test
    void toString_returnsIsoLocalDateTimeString() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789);
        String expected = ldt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        // WHEN
        String actual = LocalDateTimeConversions.toString(ldt, mockConverter);
        // THEN
        assertEquals(expected, actual, "LocalDateTimeConversions.toString should format the LocalDateTime using ISO_LOCAL_DATE_TIME");
    }

    @Test
    void toString_throwsClassCastExceptionWhenNotLocalDateTime() {
        // GIVEN
        Object notALocalDateTime = "2023-05-17T13:45:30";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toString(notALocalDateTime, mockConverter), "Expected a ClassCastException when the source object is not a LocalDateTime");
    }

    @Test
    void toString_throwsNullPointerExceptionWhenNullArgument() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toString(nullObject, mockConverter), "Expected a NullPointerException when the source object is null");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideToStringCases")
    void toString_variousScenarios(Object from, Converter converter, Object expected, String description) {
        if (expected instanceof Class) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> LocalDateTimeConversions.toString(from, converter), description);
        } else if (expected instanceof Pattern) {
            // Expected the result to match a regex pattern
            String actual = LocalDateTimeConversions.toString(from, converter);
            assertTrue(((Pattern) expected).matcher(actual).matches(), description + " – actual value: " + actual);
        } else {
            // Expected a concrete string result
            String actual = LocalDateTimeConversions.toString(from, converter);
            assertEquals(expected, actual, description);
        }
    }
}