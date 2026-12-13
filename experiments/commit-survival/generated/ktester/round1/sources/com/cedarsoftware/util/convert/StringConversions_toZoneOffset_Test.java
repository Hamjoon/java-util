package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toZoneOffset_Test {

    /**
     * The Converter is not used by {@code toZoneOffset}, but the method signature requires it.
     */
    @Mock
    private Converter converter;

    private static Stream<Arguments> validOffsetProvider() {
        return Stream.of(// null and empty string → null
        Arguments.of(null, null), Arguments.of("", null), // UTC designator
        Arguments.of("Z", "Z"), // standard hour‑minute offsets
        Arguments.of("+02:00", "+02:00"), Arguments.of("-05:30", "-05:30"), // zero‑hour offsets normalised to UTC
        Arguments.of("+00:00", "Z"), Arguments.of("-00:00", "Z"), // maximum allowed offsets
        Arguments.of("+18:00", "+18:00"), Arguments.of("-18:00", "-18:00"), // offsets with seconds (seconds = 0 are omitted in the canonical form)
        Arguments.of("+02:00:00", "+02:00"), Arguments.of("-05:30:15", "-05:30:15"), // compact formats without colon
        Arguments.of("+0200", "+02:00"), Arguments.of("-0530", "-05:30"), // hour‑only format interpreted as full hour offset
        Arguments.of("+02", "+02:00"));
    }

    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(// completely unparsable strings
        Arguments.of("invalid-offset", "Unknown time-zone offset: 'invalid-offset'"), Arguments.of("12345", "Unknown time-zone offset: '12345'"), // leading whitespace – not trimmed by the method
        Arguments.of(" +02:00", "Unknown time-zone offset: ' +02:00'"), // lower‑case UTC designator – not recognised
        Arguments.of("z", "Unknown time-zone offset: 'z'"), // out‑of‑range offset
        Arguments.of("+19:00", "Unknown time-zone offset: '+19:00'"), // malformed offset (missing minutes)
        Arguments.of("+02:", "Unknown time-zone offset: '+02:'"));
    }

    @Test
    void toZoneOffset_validOffsetString_returnsZoneOffset() {
        // GIVEN
        String input = "+02:00";
        // WHEN
        ZoneOffset result = StringConversions.toZoneOffset(input, converter);
        // THEN
        assertNotNull(result);
        assertEquals(ZoneOffset.ofHoursMinutes(2, 0), result);
    }

    @Test
    void toZoneOffset_validUtcDesignator_returnsZeroOffset() {
        // GIVEN
        // UTC designator accepted by ZoneOffset.of
        String input = "Z";
        // WHEN
        ZoneOffset result = StringConversions.toZoneOffset(input, converter);
        // THEN
        assertNotNull(result);
        assertEquals(ZoneOffset.UTC, result);
    }

    @Test
    void toZoneOffset_emptyString_returnsNull() {
        // GIVEN
        String input = "";
        // WHEN
        ZoneOffset result = StringConversions.toZoneOffset(input, converter);
        // THEN
        assertNull(result);
    }

    @Test
    void toZoneOffset_nullInput_returnsNull() {
        // GIVEN
        String input = null;
        // WHEN
        ZoneOffset result = StringConversions.toZoneOffset(input, converter);
        // THEN
        assertNull(result);
    }

    @Test
    void toZoneOffset_invalidOffsetString_throwsIllegalArgumentException() {
        // GIVEN
        String input = "invalid-offset";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toZoneOffset(input, converter));
        assertTrue(ex.getMessage().contains("Unknown time-zone offset"));
    }

    /* -------------------------------------------------------------
     *  Happy‑path (valid inputs) – parameterised test
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expectedId={1}")
    @MethodSource("validOffsetProvider")
    void toZoneOffset_validInputs(Object from, String expectedId) {
        // WHEN
        ZoneOffset result = StringConversions.toZoneOffset(from, converter);
        // THEN
        if (expectedId == null) {
            assertNull(result, "Result should be null for empty or null input");
        } else {
            assertNotNull(result, "Result must not be null for a valid offset string");
            // ZoneOffset.toString() returns the canonical ID (e.g. "+02:00" or "Z")
            assertEquals(expectedId, result.toString(), () -> "Expected ZoneOffset ID '" + expectedId + "' but got '" + result + "'");
        }
    }

    /* -------------------------------------------------------------
     *  Exceptional cases – illegal arguments
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → IllegalArgumentException")
    @MethodSource("illegalArgumentProvider")
    void toZoneOffset_invalidInputs_throwsIllegalArgumentException(Object from, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toZoneOffset(from, converter), "Expected IllegalArgumentException for input: " + from);
        assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message [" + ex.getMessage() + "] does not contain expected fragment [" + expectedMessageFragment + "]");
    }

    /* -------------------------------------------------------------
     *  Non‑String input – ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void toZoneOffset_nonStringInput_throwsClassCastException() {
        // GIVEN a non‑String object
        Object from = Integer.valueOf(42);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toZoneOffset(from, converter), "A non‑String argument should cause a ClassCastException");
    }
}
