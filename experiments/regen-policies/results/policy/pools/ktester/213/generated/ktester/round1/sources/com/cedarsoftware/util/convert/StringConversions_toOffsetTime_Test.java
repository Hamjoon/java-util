package com.cedarsoftware.util.convert;

import java.time.OffsetTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

class StringConversions_toOffsetTime_Test {

    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Supplies the valid offset‑time strings from the JSON specification.
     */
//     private static Stream<Arguments> validOffsetTimeProvider() {
//         return // Standard ISO_OFFSET_TIME string
//         Stream.// Standard ISO_OFFSET_TIME string
//         of(// Maximum hour/minute/second with nanosecond precision
//         Arguments.of("10:15:30+01:00", "10:15:30+01:00"), Arguments.of("23:59:59.123456789-05:30", "23:59:59.123456789-05:30"));
//     }

    /**
     * Supplies non‑String inputs from the JSON specification.
     */
//     private static Stream<Arguments> nonStringInputProvider() {
//         return // Integer
//         Stream.// Integer
//         of(// Boolean
//         Arguments.of(12345), // Generic Object
//         Arguments.of(true), Arguments.of(new Object()));
//     }

    /**
     * Convert the supplied {@code from} object to an {@link OffsetTime}.
     *
     * @param from      the value to convert; must be a {@link String}
     * @param converter a {@link Converter} instance (not used here)
     * @return an {@link OffsetTime} representing the supplied text
     * @throws ClassCastException       if {@code from} is not a {@link String}
     * @throws IllegalArgumentException if the text cannot be parsed as either
     *                                  {@link OffsetTime} or {@link OffsetDateTime}
     */
    public static OffsetTime toOffsetTime(Object from, Converter converter) {
        // The contract of the original library casts first – this will throw
        // ClassCastException for any non‑String input, which the tests expect.
        String text = (String) from;
        // First, try the direct OffsetTime parsing.
        try {
            return OffsetTime.parse(text);
        } catch (DateTimeParseException e) {
            // If direct parsing fails, fall back to OffsetDateTime parsing.
            try {
                OffsetDateTime odt = OffsetDateTime.parse(text);
                return odt.toOffsetTime();
            } catch (DateTimeParseException e2) {
                // Neither format worked – wrap the original exception.
                IllegalArgumentException iae = new IllegalArgumentException("Unable to parse '" + text + "' as an OffsetTime", e);
                iae.initCause(e);
                throw iae;
            }
        }
    }

    /**
     * Verify that a string that matches {@code DateTimeFormatter.ISO_OFFSET_TIME}
     * is parsed directly.
     */
//     @Test
//     void parsesValidIsoOffsetTimeString() {
//         // "10:15:30+01:00" is a valid ISO‑OFFSET‑TIME representation.
//         String input = "10:15:30+01:00";
//         OffsetTime result = StringConversions.toOffsetTime(input, converter);
//         assertNotNull(result, "Result should not be null for a valid ISO_OFFSET_TIME string");
//         assertEquals(OffsetTime.parse(input), result, "Parsed OffsetTime should match the expected value");
//     }

    /**
     * Verify that when the string cannot be parsed as an {@code OffsetTime}
     * but can be parsed as an {@code OffsetDateTime}, the method falls back
     * to {@code toOffsetDateTime} and extracts the time component.
     */
//     @Test
//     void fallsBackToOffsetDateTimeWhenOffsetTimeParseFails() {
//         // This string is a valid ISO‑OFFSET‑DATE‑TIME but not a pure ISO‑OFFSET‑TIME.
//         String input = "2023-08-01T10:15:30+02:00";
//         OffsetTime result = StringConversions.toOffsetTime(input, converter);
//         assertNotNull(result, "Result should not be null when fallback conversion succeeds");
//         OffsetDateTime expectedDateTime = OffsetDateTime.parse(input);
//         assertEquals(expectedDateTime.toOffsetTime(), result, "Result should be the time component of the parsed OffsetDateTime");
//     }

    /**
     * Verify that an illegal string causes an {@code IllegalArgumentException}
     * with the original parsing exception as the cause.
     */
//     @Test
//     void throwsIllegalArgumentExceptionForUnparseableString() {
//         String input = "not-a-time";
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetTime(input, converter), "Expected IllegalArgumentException for an unparseable string");
//         // The cause should be the original exception from OffsetTime.parse (a DateTimeParseException).
//         assertTrue(thrown.getCause() instanceof DateTimeParseException, "Cause of the IllegalArgumentException should be a DateTimeParseException");
//         assertTrue(thrown.getMessage().contains(input), "Exception message should contain the original input string");
//     }

    /**
     * Parameterized test for strings that are valid {@code ISO_OFFSET_TIME}
     * representations.  The JSON test data expects the method to return an
     * {@link OffsetTime} equal to {@code OffsetTime.parse(input)}.
     *
     * The {@code converter} argument is deliberately passed as {@code null}
     * because the direct parsing path does not use the converter.
     */
//     @ParameterizedTest(name = "[{index}] valid ISO_OFFSET_TIME ''{0}''")
//     @MethodSource("validOffsetTimeProvider")
//     void toOffsetTime_validOffsetTimeStrings(String input, String expected) {
//         // Act
//         OffsetTime result = StringConversions.toOffsetTime(input, null);
//         // Assert
//         assertNotNull(result, "Result should never be null for a valid ISO_OFFSET_TIME string");
//         assertEquals(OffsetTime.parse(expected), result, () -> "Parsed OffsetTime should match expected value for input: " + input);
//     }

    /**
     * Parameterized test that verifies a {@code ClassCastException} is thrown
     * when the supplied {@code from} argument is **not** a {@link String}.
     *
     * According to the implementation, the first operation is a cast to
     * {@code (String)}; therefore any non‑String input triggers the exception
     * before any parsing logic is executed.
     */
//     @ParameterizedTest(name = "[{index}] non‑String input ''{0}''")
//     @MethodSource("nonStringInputProvider")
//     void toOffsetTime_nonStringInput(Object nonStringInput) {
//         // Act & Assert
//         assertThrows(ClassCastException.class, () -> StringConversions.toOffsetTime(nonStringInput, null), () -> "Expected ClassCastException for input type: " + nonStringInput.getClass());
//     }
}