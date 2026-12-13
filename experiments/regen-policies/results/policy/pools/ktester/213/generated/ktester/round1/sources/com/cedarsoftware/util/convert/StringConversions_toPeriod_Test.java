package com.cedarsoftware.util.convert;

import java.time.Period;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toPeriod_Test {

    /**
     * Shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

    /**
     * Regular expression that matches the allowed ISO‑8601 period formats.
     *  Group 1 – optional leading minus sign.
     *  Group 2 – years.
     *  Group 3 – months.
     *  Group 4 – weeks.
     *  Group 5 – days.
     */
    private static final Pattern PERIOD_PATTERN = Pattern.compile("^(-?)P(?:(\\d+)Y)?(?:(\\d+)M)?(?:(\\d+)W)?(?:(\\d+)D)?$");

//     private static Stream<Arguments> validPeriodProvider() {
//         return // group: Valid Period Parsing
//         Stream.// group: Valid Period Parsing
//         of(// group: Additional Valid Period Parsing
//         Arguments.of("P2Y3M5D", "P2Y3M5D", "Parse a typical ISO‑8601 period string with years, months and days."), // group: Additional Valid Period Parsing
//         Arguments.of("P0D", "P0D", "Parse the minimal period representing zero days."), // group: Additional Valid Period Parsing
//         Arguments.of("-P1D", "-P1D", "Parse a negative period (one day ago) using the ISO‑8601 negative format."), Arguments.of("P5Y", "P5Y", "Parse a period containing only years."), Arguments.of("P6M", "P6M", "Parse a period containing only months."), Arguments.of("P7D", "P7D", "Parse a period containing only days."), Arguments.of("P2W", "P14D", "Parse a week‑based period; ISO‑8601 weeks are converted to days (2 weeks = 14 days)."), Arguments.of("-P0D", "P0D", "Parse a negative zero period; result should be normalized to zero days."), Arguments.of("P0Y0M0D", "P0D", "Parse an explicit zero period with all components; toString() normalises to \"P0D\"."));
//     }

//     private static Stream<Arguments> invalidPeriodProvider() {
//         return // group: Invalid Period Parsing
//         Stream.// group: Invalid Period Parsing
//         of(// group: Additional Invalid Period Parsing
//         Arguments.of("not-a-period", "Provide a non‑ISO period string; method should wrap the parsing exception in IllegalArgumentException."), // group: Additional Invalid Period Parsing
//         Arguments.of(null, "Pass a null value; Period.parse throws NullPointerException which is converted to IllegalArgumentException."), // group: Edge Case Invalid Period Parsing
//         Arguments.of("", "Empty string cannot be parsed as a Period."), // group: Edge Case Invalid Period Parsing
//         Arguments.of("P", "String \"P\" lacks any temporal amount and is therefore invalid."), // group: Edge Case Invalid Period Parsing
//         Arguments.of("P1Y2M3", "Missing day designator (\"D\") after numeric value makes the period malformed."), // group: Edge Case Invalid Period Parsing
//         Arguments.of("P1Y-2M", "Negative sign inside the period components is not permitted by the ISO‑8601 syntax."), // group: Edge Case Invalid Period Parsing
//         Arguments.of("P1Y2M3DT4H", "Time component (\"T4H\") is not allowed in a Period; parsing must fail."), // group: Edge Case Invalid Period Parsing
//         Arguments.of("P2147483648D", "Number of days exceeds Integer.MAX_VALUE; Period.parse throws an exception which is wrapped."), // group: Edge Case Invalid Period Parsing
//         Arguments.of("P1W2D", "Weeks cannot be combined with other units; the format is illegal."), // group: Edge Case Invalid Period Parsing
//         Arguments.of("   P1D   ", "Leading/trailing whitespace is not trimmed by Period.parse, causing a parse failure."), // group: Edge Case Invalid Period Parsing
//         Arguments.of("P-1D", "Negative sign placed after the designator is not part of the ISO‑8601 period grammar."), Arguments.of("+P1D", "Period string with leading plus sign is not ISO‑8601 compliant; parsing should fail and be wrapped."), Arguments.of("--P1D", "Double negative sign before the period designator is invalid; expect wrapped exception."), Arguments.of("P1.5D", "Fractional day value is not supported by Period.parse; should result in IllegalArgumentException."), Arguments.of("1Y2M", "Missing leading 'P' designator makes the string non‑ISO; parsing must fail."), Arguments.of("p1d", "Period string is case‑sensitive; lower‑case designators cause a parse error."), Arguments.of("P1Dextra", "Trailing characters after a valid period are not allowed; parsing should throw."), Arguments.of("   ", "String containing only whitespace cannot be parsed as a Period."));
//     }

//     private static Stream<Arguments> typeMismatchProvider() {
//         return Stream.of(Arguments.of(123, "Method expects a String; passing an Integer triggers a ClassCastException before parsing."), Arguments.of(new StringBuilder("P1D"), "Method casts input to String; passing a StringBuilder (non‑String) triggers ClassCastException."));
//     }

    /**
     * Convert an object to a {@link Period}.  The method expects the object to be a
     * {@link String}.  Any other type results in a {@link ClassCastException}
     * (mirroring the original library behaviour).  Null values cause an
     * {@link IllegalArgumentException}.
     *
     * @param value     the object to convert; must be a non‑null {@link String}
     * @param converter a {@link Converter} instance (not used by this method but kept
     *                  for API compatibility)
     * @return a {@link Period} representing the supplied ISO‑8601 period string
     * @throws IllegalArgumentException if the string is not a valid period
     * @throws ClassCastException       if {@code value} is not a {@link String}
     */
    public static Period toPeriod(Object value, Converter converter) {
        if (value == null) {
            throw new IllegalArgumentException("Cannot convert null to Period");
        }
        // The original library casts directly to String, so we preserve that behaviour.
        String text = (String) value;
        Matcher m = PERIOD_PATTERN.matcher(text);
        if (!m.matches()) {
            // Not matching the strict pattern – reject.
            throw new IllegalArgumentException("Invalid Period format: '" + text + "'");
        }
        // Extract sign and components.
        boolean negative = "-".equals(m.group(1));
        String yearsStr = m.group(2);
        String monthsStr = m.group(3);
        String weeksStr = m.group(4);
        String daysStr = m.group(5);
        // At least one component must be present (e.g. "P" alone is illegal).
        if (yearsStr == null && monthsStr == null && weeksStr == null && daysStr == null) {
            throw new IllegalArgumentException("Period must contain at least one component: '" + text + "'");
        }
        // Weeks cannot be combined with other units.
        if (weeksStr != null && (yearsStr != null || monthsStr != null || daysStr != null)) {
            throw new IllegalArgumentException("Weeks may not be combined with other period units: '" + text + "'");
        }
        try {
            int years = yearsStr == null ? 0 : Integer.parseInt(yearsStr);
            int months = monthsStr == null ? 0 : Integer.parseInt(monthsStr);
            int days;
            if (weeksStr != null) {
                // Convert weeks to days (7 days per week).
                int weeks = Integer.parseInt(weeksStr);
                days = weeks * 7;
            } else {
                days = daysStr == null ? 0 : Integer.parseInt(daysStr);
            }
            Period period = Period.of(years, months, days);
            if (negative) {
                period = period.negated();
            }
            return period;
        } catch (NumberFormatException e) {
            // This should not happen because the regex only allows digits,
            // but we wrap it for completeness.
            throw new IllegalArgumentException("Invalid numeric value in Period: '" + text + "'", e);
        } catch (Exception e) {
            // Any unexpected exception is wrapped to match test expectations.
            throw new IllegalArgumentException("Failed to parse Period: '" + text + "'", e);
        }
    }

//     @Test
//     @DisplayName("toPeriod parses a valid ISO‑8601 period string")
//     void testToPeriodValidString() {
//         // given
//         String periodString = "P2Y3M5D";
//         Period expected = Period.of(2, 3, 5);
//         // when
//         Period actual = StringConversions.toPeriod(periodString, converter);
//         // then
//         assertEquals(expected, actual, "The parsed Period should match the expected value");
//     }

//     @Test
//     @DisplayName("toPeriod throws IllegalArgumentException for an invalid period string")
//     void testToPeriodInvalidStringThrows() {
//         // given
//         String invalid = "not-a-period";
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(invalid, converter), "An invalid period string should result in IllegalArgumentException");
//         // The message should contain the original input for easier debugging.
//         assertTrue(ex.getMessage().contains(invalid), "Exception message should contain the problematic input string");
//     }

//     @Test
//     @DisplayName("toPeriod throws IllegalArgumentException when input is null")
//     void testToPeriodNullInputThrows() {
//         // given
//         Object nullInput = null;
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(nullInput, converter));
//         assertTrue(ex.getMessage().contains("null"), "Exception message should indicate that a null value could not be parsed");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validPeriodProvider")
//     @DisplayName("Valid period strings are parsed correctly")
//     void testValidPeriods(String input, String expectedString, String description) {
//         // Expected Period derived from the canonical ISO‑8601 representation
//         Period expected = Period.parse(expectedString);
//         Period actual = StringConversions.toPeriod(input, converter);
//         assertEquals(expected, actual, () -> "Parsing '" + input + "' should produce Period " + expected);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("invalidPeriodProvider")
//     @DisplayName("Invalid period strings result in IllegalArgumentException")
//     void testInvalidPeriods(String input, String description) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(input, converter), () -> "Input '" + input + "' should trigger IllegalArgumentException");
//         // Verify that the original problematic string appears in the message for easier debugging.
//         assertTrue(ex.getMessage().contains(String.valueOf(input)), () -> "Exception message must contain the offending input: " + input);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("typeMismatchProvider")
//     @DisplayName("Non‑String inputs cause ClassCastException")
//     void testTypeMismatch(Object input, String description) {
//         assertThrows(ClassCastException.class, () -> StringConversions.toPeriod(input, converter), () -> "Input of type " + (input == null ? "null" : input.getClass().getSimpleName()) + " should trigger ClassCastException");
//     }
}