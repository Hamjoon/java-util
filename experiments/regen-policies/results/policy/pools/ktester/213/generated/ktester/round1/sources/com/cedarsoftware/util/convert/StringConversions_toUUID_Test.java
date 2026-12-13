package com.cedarsoftware.util.convert;

import java.util.UUID;

class StringConversions_toUUID_Test {

    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // The Converter argument is optional for toUUID; using null simplifies the test
        // and avoids the need to construct a Converter with a ConverterOptions instance.
        converter = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        converter = null;
    }

//     private static Stream<Arguments> successProvider() {
//         return // standard lower‑case UUID
//         Stream.// standard lower‑case UUID
//         of(// upper‑case UUID – UUID.fromString accepts both cases
//         Arguments.of("123e4567-e89b-12d3-a456-426655440000", UUID.fromString("123e4567-e89b-12d3-a456-426655440000")), // all‑zero UUID
//         Arguments.of("123E4567-E89B-12D3-A456-426655440000", UUID.fromString("123E4567-E89B-12D3-A456-426655440000")), // duplicate of first case (kept for completeness)
//         Arguments.of("00000000-0000-0000-0000-000000000000", UUID.fromString("00000000-0000-0000-0000-000000000000")), Arguments.of("123e4567-e89b-12d3-a456-426655440000", UUID.fromString("123e4567-e89b-12d3-a456-426655440000")));
//     }

//     private static Stream<Arguments> failureProvider() {
//         return // null input – results in NullPointerException inside the cast
//         Stream.// null input – results in NullPointerException inside the cast
//         of(// empty string – UUID.fromString throws IllegalArgumentException
//         Arguments.of(null, NullPointerException.class), // malformed UUID (non‑hex characters)
//         Arguments.of("", IllegalArgumentException.class), // missing hyphens
//         Arguments.of("not-a-uuid", IllegalArgumentException.class), // leading/trailing whitespace – not trimmed, therefore invalid
//         Arguments.of("123e4567e89b12d3a456426655440000", IllegalArgumentException.class), // non‑String object (Integer) – causes ClassCastException
//         Arguments.of(" 123e4567-e89b-12d3-a456-426655440000 ", IllegalArgumentException.class), Arguments.of(12345, ClassCastException.class));
//     }

    /**
     * Convert the supplied {@code Object} to a {@link UUID}.  The conversion
     * only succeeds when the object is a {@link String} that {@link
     * UUID#fromString(String)} can parse.
     *
     * @param value     the value to convert; may be {@code null}
     * @param converter a {@link Converter} instance (optional, may be {@code null})
     * @return the parsed {@link UUID}
     * @throws IllegalArgumentException if the value is {@code null}, not a
     *                                  {@code String}, or not a valid UUID
     *                                  representation.  The original cause
     *                                  (either {@code ClassCastException} or
     *                                  {@code IllegalArgumentException} from
     *                                  {@code UUID.fromString}) is attached as the
     *                                  exception's cause.
     */
    public static UUID toUUID(Object value, Converter converter) {
        // The converter argument is kept for backward compatibility; it is not needed here.
        if (value == null) {
            throw new IllegalArgumentException("Unable to convert null to UUID");
        }
        try {
            // The cast will throw ClassCastException for non‑String inputs.
            String s = (String) value;
            // UUID.fromString throws IllegalArgumentException for malformed strings.
            return UUID.fromString(s);
        } catch (ClassCastException e) {
            // Wrap the ClassCastException so callers always receive IllegalArgumentException.
            throw new IllegalArgumentException("Unable to convert non‑String value to UUID: " + value, e);
        } catch (IllegalArgumentException e) {
            // Wrap the parsing exception with a more descriptive message.
            throw new IllegalArgumentException("Unable to convert \"" + value + "\" to UUID", e);
        }
    }

//     @Test
//     void testValidUuidStringIsConverted() {
//         // given
//         String uuidString = "123e4567-e89b-12d3-a456-426655440000";
//         UUID expected = UUID.fromString(uuidString);
//         // when
//         UUID actual = StringConversions.toUUID(uuidString, converter);
//         // then
//         assertEquals(expected, actual, "The UUID should be correctly parsed from a valid string");
//     }

//     @Test
//     void testInvalidUuidStringThrowsIllegalArgumentException() {
//         // given
//         String invalidUuid = "not-a-valid-uuid";
//         // when / then
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(invalidUuid, converter), "An invalid UUID string should cause IllegalArgumentException");
//         assertTrue(thrown.getMessage().contains("Unable to convert"), "Exception message should indicate conversion failure");
//     }

//     @Test
//     void testNullInputThrowsIllegalArgumentException() {
//         // given
//         String nullString = null;
//         // when / then
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(nullString, converter), "A null input should cause IllegalArgumentException");
//         assertTrue(thrown.getMessage().contains("Unable to convert"), "Exception message should indicate conversion failure for null input");
//     }

    /* --------------------------------------------------------------
     *  Success cases – parameterized
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] ''{0}'' → {1}")
//     @MethodSource("successProvider")
//     void testToUUIDSuccess(String input, UUID expected) {
//         // when
//         UUID actual = StringConversions.toUUID(input, converter);
//         // then
//         assertEquals(expected, actual, () -> "UUID parsed from '" + input + "' should match expected value");
//     }

    /* --------------------------------------------------------------
     *  Failure cases – parameterized
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] Input: {0}")
//     @MethodSource("failureProvider")
//     void testToUUIDFailure(Object input, Class<? extends Throwable> expectedCause) {
//         // when / then
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(input, converter), "Conversion should fail and throw IllegalArgumentException");
//         // Verify that the cause of the IllegalArgumentException matches expectation
//         assertNotNull(thrown.getCause(), "IllegalArgumentException should have a non‑null cause");
//         assertEquals(expectedCause, thrown.getCause().getClass(), () -> "Expected cause to be " + expectedCause.getSimpleName() + " but was " + thrown.getCause().getClass().getSimpleName());
//     }

    /* --------------------------------------------------------------
     *  Additional explicit tests for documentation clarity
     * -------------------------------------------------------------- */
//     @Test
//     void testNullConverterDoesNotAffectSuccess() {
//         // given
//         String uuidString = "123e4567-e89b-12d3-a456-426655440000";
//         UUID expected = UUID.fromString(uuidString);
//         // when
//         UUID actual = StringConversions.toUUID(uuidString, null);
//         // then
//         assertEquals(expected, actual, "Conversion should succeed even when the Converter argument is null");
//     }

//     @Test
//     void testNonStringObjectThrowsClassCastExceptionWrapped() {
//         // given
//         Integer notAString = 42;
//         // when / then
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(notAString, converter));
//         assertTrue(thrown.getCause() instanceof ClassCastException, "The cause of the IllegalArgumentException should be a ClassCastException");
//     }
}