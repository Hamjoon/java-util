package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.OffsetTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class StringConversions_toOffsetTime_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance.
        // Using the default options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Supplies the valid offset‑time strings from the JSON specification.
     */
    private static Stream<Arguments> validOffsetTimeProvider() {
        return Stream.of(// Standard ISO_OFFSET_TIME string
        Arguments.of("10:15:30+01:00", "10:15:30+01:00"), // Maximum hour/minute/second with nanosecond precision
        Arguments.of("23:59:59.123456789-05:30", "23:59:59.123456789-05:30"));
    }

    /**
     * Supplies non‑String inputs from the JSON specification.
     */
    private static Stream<Arguments> nonStringInputProvider() {
        return Stream.of(// Integer
        Arguments.of(12345), // Boolean
        Arguments.of(true), // Generic Object
        Arguments.of(new Object()));
    }

    /**
     * Verify that a string that matches {@code DateTimeFormatter.ISO_OFFSET_TIME}
     * is parsed directly.
     */
    @Test
    void parsesValidIsoOffsetTimeString() {
        // "10:15:30+01:00" is a valid ISO‑OFFSET‑TIME representation.
        String input = "10:15:30+01:00";
        OffsetTime result = StringConversions.toOffsetTime(input, converter);
        assertNotNull(result, "Result should not be null for a valid ISO_OFFSET_TIME string");
        assertEquals(OffsetTime.parse(input), result, "Parsed OffsetTime should match the expected value");
    }

    /**
     * Verify that when the string cannot be parsed as an {@code OffsetTime}
     * but can be parsed as an {@code OffsetDateTime}, the method falls back
     * to {@code toOffsetDateTime} and extracts the time component.
     */
    @Test
    void fallsBackToOffsetDateTimeWhenOffsetTimeParseFails() {
        // This string is a valid ISO‑OFFSET‑DATE‑TIME but not a pure ISO‑OFFSET‑TIME.
        String input = "2023-08-01T10:15:30+02:00";
        OffsetTime result = StringConversions.toOffsetTime(input, converter);
        assertNotNull(result, "Result should not be null when fallback conversion succeeds");
        OffsetDateTime expectedDateTime = OffsetDateTime.parse(input);
        assertEquals(expectedDateTime.toOffsetTime(), result, "Result should be the time component of the parsed OffsetDateTime");
    }

    /**
     * Verify that an illegal string causes an {@code IllegalArgumentException}
     * with the original parsing exception as the cause.
     */
    @Test
    void throwsIllegalArgumentExceptionForUnparseableString() {
        String input = "not-a-time";
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetTime(input, converter), "Expected IllegalArgumentException for an unparseable string");
        // The cause should be the original exception from OffsetTime.parse (a DateTimeParseException).
        assertTrue(thrown.getCause() instanceof DateTimeParseException, "Cause of the IllegalArgumentException should be a DateTimeParseException");
        assertTrue(thrown.getMessage().contains(input), "Exception message should contain the original input string");
    }

    /**
     * Parameterized test for strings that are valid {@code ISO_OFFSET_TIME}
     * representations.  The JSON test data expects the method to return an
     * {@link OffsetTime} equal to {@code OffsetTime.parse(input)}.
     *
     * The {@code converter} argument is deliberately passed as {@code null}
     * because the direct parsing path does not use the converter.
     */
    @ParameterizedTest(name = "[{index}] valid ISO_OFFSET_TIME ''{0}''")
    @MethodSource("validOffsetTimeProvider")
    void toOffsetTime_validOffsetTimeStrings(String input, String expected) {
        // Act
        OffsetTime result = StringConversions.toOffsetTime(input, null);
        // Assert
        assertNotNull(result, "Result should never be null for a valid ISO_OFFSET_TIME string");
        assertEquals(OffsetTime.parse(expected), result, () -> "Parsed OffsetTime should match expected value for input: " + input);
    }

    /**
     * Parameterized test that verifies a {@code ClassCastException} is thrown
     * when the supplied {@code from} argument is **not** a {@link String}.
     *
     * According to the implementation, the first operation is a cast to
     * {@code (String)}; therefore any non‑String input triggers the exception
     * before any parsing logic is executed.
     */
    @ParameterizedTest(name = "[{index}] non‑String input ''{0}''")
    @MethodSource("nonStringInputProvider")
    void toOffsetTime_nonStringInput(Object nonStringInput) {
        // Act & Assert
        assertThrows(ClassCastException.class, () -> StringConversions.toOffsetTime(nonStringInput, null), () -> "Expected ClassCastException for input type: " + nonStringInput.getClass());
    }
}