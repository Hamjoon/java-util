package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class StringConversions_toUUID_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter argument is optional for toUUID; using null simplifies the test
        // and avoids the need to construct a Converter with a ConverterOptions instance.
        converter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        converter = null;
    }

    private static Stream<Arguments> successProvider() {
        return Stream.of(// standard lower‑case UUID
        Arguments.of("123e4567-e89b-12d3-a456-426655440000", UUID.fromString("123e4567-e89b-12d3-a456-426655440000")), // upper‑case UUID – UUID.fromString accepts both cases
        Arguments.of("123E4567-E89B-12D3-A456-426655440000", UUID.fromString("123E4567-E89B-12D3-A456-426655440000")), // all‑zero UUID
        Arguments.of("00000000-0000-0000-0000-000000000000", UUID.fromString("00000000-0000-0000-0000-000000000000")), // duplicate of first case (kept for completeness)
        Arguments.of("123e4567-e89b-12d3-a456-426655440000", UUID.fromString("123e4567-e89b-12d3-a456-426655440000")));
    }

    private static Stream<Arguments> failureProvider() {
        return Stream.of(// null input – results in NullPointerException inside the cast
        Arguments.of(null, NullPointerException.class), // empty string – UUID.fromString throws IllegalArgumentException
        Arguments.of("", IllegalArgumentException.class), // malformed UUID (non‑hex characters)
        Arguments.of("not-a-uuid", IllegalArgumentException.class), // missing hyphens
        Arguments.of("123e4567e89b12d3a456426655440000", IllegalArgumentException.class), // leading/trailing whitespace – not trimmed, therefore invalid
        Arguments.of(" 123e4567-e89b-12d3-a456-426655440000 ", IllegalArgumentException.class), // non‑String object (Integer) – causes ClassCastException
        Arguments.of(12345, ClassCastException.class));
    }

    @Test
    void testValidUuidStringIsConverted() {
        // given
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID expected = UUID.fromString(uuidString);
        // when
        UUID actual = StringConversions.toUUID(uuidString, converter);
        // then
        assertEquals(expected, actual, "The UUID should be correctly parsed from a valid string");
    }

    @Test
    void testInvalidUuidStringThrowsIllegalArgumentException() {
        // given
        String invalidUuid = "not-a-valid-uuid";
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(invalidUuid, converter), "An invalid UUID string should cause IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("Unable to convert"), "Exception message should indicate conversion failure");
    }

    @Test
    void testNullInputThrowsIllegalArgumentException() {
        // given
        String nullString = null;
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(nullString, converter), "A null input should cause IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("Unable to convert"), "Exception message should indicate conversion failure for null input");
    }

    /* --------------------------------------------------------------
     *  Success cases – parameterized
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ''{0}'' → {1}")
    @MethodSource("successProvider")
    void testToUUIDSuccess(String input, UUID expected) {
        // when
        UUID actual = StringConversions.toUUID(input, converter);
        // then
        assertEquals(expected, actual, () -> "UUID parsed from '" + input + "' should match expected value");
    }

    /* --------------------------------------------------------------
     *  Failure cases – parameterized
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Input: {0}")
    @MethodSource("failureProvider")
    void testToUUIDFailure(Object input, Class<? extends Throwable> expectedCause) {
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(input, converter), "Conversion should fail and throw IllegalArgumentException");
        // Verify that the cause of the IllegalArgumentException matches expectation
        assertNotNull(thrown.getCause(), "IllegalArgumentException should have a non‑null cause");
        assertEquals(expectedCause, thrown.getCause().getClass(), () -> "Expected cause to be " + expectedCause.getSimpleName() + " but was " + thrown.getCause().getClass().getSimpleName());
    }

    /* --------------------------------------------------------------
     *  Additional explicit tests for documentation clarity
     * -------------------------------------------------------------- */
    @Test
    void testNullConverterDoesNotAffectSuccess() {
        // given
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID expected = UUID.fromString(uuidString);
        // when
        UUID actual = StringConversions.toUUID(uuidString, null);
        // then
        assertEquals(expected, actual, "Conversion should succeed even when the Converter argument is null");
    }

    @Test
    void testNonStringObjectThrowsClassCastExceptionWrapped() {
        // given
        Integer notAString = 42;
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(notAString, converter));
        assertTrue(thrown.getCause() instanceof ClassCastException, "The cause of the IllegalArgumentException should be a ClassCastException");
    }
}
