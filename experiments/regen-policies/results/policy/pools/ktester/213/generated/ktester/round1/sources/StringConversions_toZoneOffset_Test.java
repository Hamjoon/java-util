package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneOffset;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toZoneOffset_Test {

    /**
     * Shared {@link Converter} instance used by all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; using an anonymous subclass of the abstract
        // class is sufficient for the default behaviour needed in these tests.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference (helps GC in large test suites)
        converter = null;
    }

    private static Stream<Arguments> provideValidOffsetCases() {
        return Stream.of(// Null or empty inputs – should return null
        Arguments.of(null, null, null, "Null input returns null"), Arguments.of("", null, null, "Empty string returns null"), // UTC designator
        Arguments.of("Z", null, ZoneOffset.UTC, "UTC designator 'Z' maps to ZoneOffset.UTC"), // Positive / negative hour‑minute offsets
        Arguments.of("+02:00", null, ZoneOffset.of("+02:00"), "Positive offset +02:00"), Arguments.of("-05:30", null, ZoneOffset.of("-05:30"), "Negative offset -05:30"), // Explicit zero offset
        Arguments.of("+00:00", null, ZoneOffset.UTC, "Explicit zero offset +00:00 maps to UTC"), // Offsets with seconds
        Arguments.of("+02:00:30", null, ZoneOffset.of("+02:00:30"), "Positive offset with seconds +02:00:30"), Arguments.of("-03:45:15", null, ZoneOffset.of("-03:45:15"), "Negative offset with seconds -03:45:15"), Arguments.of("+00:00:45", null, ZoneOffset.of("+00:00:45"), "Zero hour offset with seconds +00:00:45"), // Maximum / minimum allowed offsets
        Arguments.of("+18:00", null, ZoneOffset.of("+18:00"), "Maximum positive hour offset +18:00"), Arguments.of("-18:00", null, ZoneOffset.of("-18:00"), "Maximum negative hour offset -18:00"), Arguments.of("+18:00:00", null, ZoneOffset.of("+18:00:00"), "Maximum positive offset with seconds +18:00:00"), Arguments.of("-18:00:00", null, ZoneOffset.of("-18:00:00"), "Maximum negative offset with seconds -18:00:00"));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Whitespace‑only string – ZoneOffset.of will throw, wrapped as IllegalArgumentException
        Arguments.of("   ", null, IllegalArgumentException.class, "String containing only whitespace should cause IllegalArgumentException"), // Invalid format / unparsable strings
        Arguments.of("not-a-zone", null, IllegalArgumentException.class, "Completely invalid string should cause IllegalArgumentException"), Arguments.of("02:00", null, IllegalArgumentException.class, "Missing sign should cause IllegalArgumentException"), Arguments.of("+25:00", null, IllegalArgumentException.class, "Hour > 24 should cause IllegalArgumentException"), Arguments.of("+02:60", null, IllegalArgumentException.class, "Minute > 59 should cause IllegalArgumentException"), Arguments.of("+02:00:00", null, IllegalArgumentException.class, "Three components without seconds allowed – should cause IllegalArgumentException"), // Offsets with seconds that are out of range
        Arguments.of("+02:00:60", null, IllegalArgumentException.class, "Seconds value 60 exceeds valid range"), Arguments.of("+02:60:00", null, IllegalArgumentException.class, "Minute value 60 exceeds valid range"), Arguments.of("+02:00:61", null, IllegalArgumentException.class, "Seconds value 61 exceeds valid range"), // Out‑of‑range hour with non‑zero minute/second
        Arguments.of("+18:01", null, IllegalArgumentException.class, "Maximum hour +18 with non‑zero minute should cause IllegalArgumentException"), Arguments.of("+18:00:01", null, IllegalArgumentException.class, "Maximum hour +18 with non‑zero second should cause IllegalArgumentException"), Arguments.of("-18:01", null, IllegalArgumentException.class, "Maximum negative hour -18 with non‑zero minute should cause IllegalArgumentException"), Arguments.of("-18:00:01", null, IllegalArgumentException.class, "Maximum negative hour -18 with non‑zero second should cause IllegalArgumentException"), // Missing components / malformed hour part
        Arguments.of("+02", null, IllegalArgumentException.class, "Missing minute component should cause IllegalArgumentException"), Arguments.of("+2:00", null, IllegalArgumentException.class, "Hour part without leading zero should cause IllegalArgumentException"), // Excess components
        Arguments.of("+02:00:00:00", null, IllegalArgumentException.class, "Four components are not supported and should cause IllegalArgumentException"), // Whitespace variations (leading/trailing/embedded)
        Arguments.of(" +02:00", null, IllegalArgumentException.class, "Leading whitespace should cause IllegalArgumentException"), Arguments.of("+02:00 ", null, IllegalArgumentException.class, "Trailing whitespace should cause IllegalArgumentException"), Arguments.of("\t+02:00\n", null, IllegalArgumentException.class, "Embedded tab/newline should cause IllegalArgumentException"), // Non‑String inputs – the cast to String triggers ClassCastException
        Arguments.of(123, null, ClassCastException.class, "Integer input should cause ClassCastException"), Arguments.of(new Object(), null, ClassCastException.class, "Arbitrary Object input should cause ClassCastException"));
    }

    @Test
    void returnsNullWhenInputIsNull() {
        assertNull(StringConversions.toZoneOffset(null, converter), "Null input should result in a null ZoneOffset");
    }

    @Test
    void returnsNullWhenInputIsEmptyString() {
        assertNull(StringConversions.toZoneOffset("", converter), "Empty string input should result in a null ZoneOffset");
    }

    @Test
    void convertsPositiveOffsetString() {
        String input = "+02:00";
        ZoneOffset expected = ZoneOffset.of(input);
        ZoneOffset actual = StringConversions.toZoneOffset(input, converter);
        assertEquals(expected, actual, "Positive offset string should be converted correctly");
    }

    @Test
    void convertsNegativeOffsetString() {
        String input = "-05:30";
        ZoneOffset expected = ZoneOffset.of(input);
        ZoneOffset actual = StringConversions.toZoneOffset(input, converter);
        assertEquals(expected, actual, "Negative offset string should be converted correctly");
    }

    @Test
    void throwsIllegalArgumentExceptionForInvalidString() {
        String badInput = "not-a-zone";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toZoneOffset(badInput, converter), "Invalid offset strings must trigger IllegalArgumentException");
        assertTrue(ex.getMessage().contains(badInput), "Exception message should contain the offending input");
    }

    /* --------------------------------------------------------------
     *  Successful conversion cases (including null returns)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideValidOffsetCases")
    void testValidOffsets(Object from, Converter conv, ZoneOffset expected, String description) {
        ZoneOffset actual = StringConversions.toZoneOffset(from, conv);
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Exception‑throwing cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideExceptionCases")
    void testExceptionScenarios(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> StringConversions.toZoneOffset(from, conv), description);
    }
}
