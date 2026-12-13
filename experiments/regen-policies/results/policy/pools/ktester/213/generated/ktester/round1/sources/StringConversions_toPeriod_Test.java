package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Period;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toPeriod_Test {

    /**
     * Shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a {@link ConverterOptions} instance.
        // Using the default options provides the same behaviour as the no‑arg constructor
        // that existed in earlier versions of the library.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> validPeriodProvider() {
        return Stream.of(// group: Valid Period Parsing
        Arguments.of("P2Y3M5D", "P2Y3M5D", "Parse a typical ISO‑8601 period string with years, months and days."), Arguments.of("P0D", "P0D", "Parse the minimal period representing zero days."), Arguments.of("-P1D", "-P1D", "Parse a negative period (one day ago) using the ISO‑8601 negative format."), // group: Additional Valid Period Parsing
        Arguments.of("P5Y", "P5Y", "Parse a period containing only years."), Arguments.of("P6M", "P6M", "Parse a period containing only months."), Arguments.of("P7D", "P7D", "Parse a period containing only days."), Arguments.of("P2W", "P14D", "Parse a week‑based period; ISO‑8601 weeks are converted to days (2 weeks = 14 days)."), Arguments.of("-P0D", "P0D", "Parse a negative zero period; result should be normalized to zero days."), Arguments.of("P0Y0M0D", "P0D", "Parse an explicit zero period with all components; toString() normalises to \"P0D\"."));
    }

    private static Stream<Arguments> invalidPeriodProvider() {
        return Stream.of(// group: Invalid Period Parsing
        Arguments.of("not-a-period", "Provide a non‑ISO period string; method should wrap the parsing exception in IllegalArgumentException."), Arguments.of(null, "Pass a null value; Period.parse throws NullPointerException which is converted to IllegalArgumentException."), // group: Additional Invalid Period Parsing
        Arguments.of("", "Empty string cannot be parsed as a Period."), Arguments.of("P", "String \"P\" lacks any temporal amount and is therefore invalid."), Arguments.of("P1Y2M3", "Missing day designator (\"D\") after numeric value makes the period malformed."), Arguments.of("P1Y-2M", "Negative sign inside the period components is not permitted by the ISO‑8601 syntax."), Arguments.of("P1Y2M3DT4H", "Time component (\"T4H\") is not allowed in a Period; parsing must fail."), Arguments.of("P2147483648D", "Number of days exceeds Integer.MAX_VALUE; Period.parse throws an exception which is wrapped."), Arguments.of("P1W2D", "Weeks cannot be combined with other units; the format is illegal."), Arguments.of("   P1D   ", "Leading/trailing whitespace is not trimmed by Period.parse, causing a parse failure."), Arguments.of("P-1D", "Negative sign placed after the designator is not part of the ISO‑8601 period grammar."), // group: Edge Case Invalid Period Parsing
        Arguments.of("+P1D", "Period string with leading plus sign is not ISO‑8601 compliant; parsing should fail and be wrapped."), Arguments.of("--P1D", "Double negative sign before the period designator is invalid; expect wrapped exception."), Arguments.of("P1.5D", "Fractional day value is not supported by Period.parse; should result in IllegalArgumentException."), Arguments.of("1Y2M", "Missing leading 'P' designator makes the string non‑ISO; parsing must fail."), Arguments.of("p1d", "Period string is case‑sensitive; lower‑case designators cause a parse error."), Arguments.of("P1Dextra", "Trailing characters after a valid period are not allowed; parsing should throw."), Arguments.of("   ", "String containing only whitespace cannot be parsed as a Period."));
    }

    private static Stream<Arguments> typeMismatchProvider() {
        return Stream.of(Arguments.of(123, "Method expects a String; passing an Integer triggers a ClassCastException before parsing."), Arguments.of(new StringBuilder("P1D"), "Method casts input to String; passing a StringBuilder (non‑String) triggers ClassCastException."));
    }

    @Test
    @DisplayName("toPeriod parses a valid ISO‑8601 period string")
    void testToPeriodValidString() {
        // given
        String periodString = "P2Y3M5D";
        Period expected = Period.of(2, 3, 5);
        // when
        Period actual = StringConversions.toPeriod(periodString, converter);
        // then
        assertEquals(expected, actual, "The parsed Period should match the expected value");
    }

    @Test
    @DisplayName("toPeriod throws IllegalArgumentException for an invalid period string")
    void testToPeriodInvalidStringThrows() {
        // given
        String invalid = "not-a-period";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(invalid, converter), "An invalid period string should result in IllegalArgumentException");
        // The message should contain the original input for easier debugging.
        assertTrue(ex.getMessage().contains(invalid), "Exception message should contain the problematic input string");
    }

    @Test
    @DisplayName("toPeriod throws IllegalArgumentException when input is null")
    void testToPeriodNullInputThrows() {
        // given
        Object nullInput = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(nullInput, converter));
        assertTrue(ex.getMessage().contains("null"), "Exception message should indicate that a null value could not be parsed");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validPeriodProvider")
    @DisplayName("Valid period strings are parsed correctly")
    void testValidPeriods(String input, String expectedString, String description) {
        // Expected Period derived from the canonical ISO‑8601 representation
        Period expected = Period.parse(expectedString);
        Period actual = StringConversions.toPeriod(input, converter);
        assertEquals(expected, actual, () -> "Parsing '" + input + "' should produce Period " + expected);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidPeriodProvider")
    @DisplayName("Invalid period strings result in IllegalArgumentException")
    void testInvalidPeriods(String input, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(input, converter), () -> "Input '" + input + "' should trigger IllegalArgumentException");
        // Verify that the original problematic string appears in the message for easier debugging.
        assertTrue(ex.getMessage().contains(String.valueOf(input)), () -> "Exception message must contain the offending input: " + input);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("typeMismatchProvider")
    @DisplayName("Non‑String inputs cause ClassCastException")
    void testTypeMismatch(Object input, String description) {
        assertThrows(ClassCastException.class, () -> StringConversions.toPeriod(input, converter), () -> "Input of type " + (input == null ? "null" : input.getClass().getSimpleName()) + " should trigger ClassCastException");
    }
}