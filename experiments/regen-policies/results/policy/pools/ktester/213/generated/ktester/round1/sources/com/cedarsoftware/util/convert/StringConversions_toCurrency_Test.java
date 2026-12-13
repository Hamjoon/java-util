package com.cedarsoftware.util.convert;

import java.util.Currency;
import java.util.Locale;
import com.cedarsoftware.util.StringUtilities;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toCurrency_Test {

    /**
     * Converter instance used for all tests – it does not affect the static toCurrency logic.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

//     private static Stream<Arguments> validCurrencyProvider() {
//         return // standard ISO‑4217 code
//         Stream.// standard ISO‑4217 code
//         of(// leading/trailing whitespace and lower‑case letters – trimmed and case‑insensitive
//         Arguments.of("USD", Currency.getInstance("USD")), // another valid code
//         Arguments.of("  eur  ", Currency.getInstance("EUR")), // whitespace characters other than space (tab, newline) are trimmed
//         Arguments.of("JPY", Currency.getInstance("JPY")), Arguments.of("\tUSD\n", Currency.getInstance("USD")));
//     }

//     private static Stream<Arguments> invalidCurrencyProvider() {
//         return // unknown code
//         Stream.// unknown code
//         of(// too short
//         Arguments.of("ABC"), // empty after trim
//         Arguments.of("US"), // only whitespace
//         Arguments.of(""), // too long
//         Arguments.of("   "), // numeric string
//         Arguments.of("USDD"), Arguments.of("123"));
//     }

//     private static Stream<Arguments> typeMismatchProvider() {
//         return // Integer
//         Stream.// Integer
//         of(// Boolean
//         Arguments.of(123), // StringBuilder (non‑String)
//         Arguments.of(true), Arguments.of(new StringBuilder("USD")));
//     }

    /**
     * Convert an object to a {@link Currency}.
     *
     * @param from the object to convert; must be a non‑null {@link String} or {@link Currency}
     * @param converter a {@link Converter} instance (not used by this static helper)
     * @return the corresponding {@link Currency}
     *
     * @throws NullPointerException   if {@code from} is {@code null}
     * @throws IllegalArgumentException if {@code from} is a {@link String} that is empty,
     *                                  contains internal whitespace, or does not represent a
     *                                  valid ISO‑4217 currency code
     * @throws ClassCastException     if {@code from} is of an unsupported type
     */
    public static Currency toCurrency(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Argument 'from' is null");
        }
        // Already a Currency – nothing to do.
        if (from instanceof Currency) {
            return (Currency) from;
        }
        // The only supported non‑Currency type is String.
        if (from instanceof String) {
            // Trim control characters (<= 32) from both ends.
            String trimmed = StringUtilities.trim((String) from);
            // StringUtilities.trim returns null only when the input itself is null,
            // which we have already guarded against.
            if (trimmed == null || trimmed.isEmpty()) {
                throw new IllegalArgumentException("Currency code is empty after trim");
            }
            // Reject any internal whitespace (space, tab, newline, etc.).
            // The regex looks for any whitespace character that is NOT at the very
            // start or very end (those have already been removed by trim).
            if (trimmed.matches(".*\\s+.*")) {
                throw new IllegalArgumentException("Currency code contains internal whitespace: \"" + trimmed + "\"");
            }
            // ISO‑4217 codes are case‑insensitive; normalise to upper‑case.
            String upper = trimmed.toUpperCase(Locale.ROOT);
            // Currency#getInstance throws IllegalArgumentException if the code is unknown.
            return Currency.getInstance(upper);
        }
        // Any other type is unsupported.
        throw new ClassCastException("Cannot convert type " + from.getClass().getName() + " to Currency");
    }

    /**
     * Dummy implementation – the real library provides a full conversion to {@link Class}.
     */
    public static Class<?> toClass(Object from, Converter converter) {
        throw new UnsupportedOperationException("toClass not implemented in this kata");
    }

//     @Test
//     void toCurrency_validCode_returnsCurrency() {
//         // given
//         String isoCode = "USD";
//         // when
//         Currency result = StringConversions.toCurrency(isoCode, converter);
//         // then
//         assertNotNull(result);
//         assertEquals("USD", result.getCurrencyCode());
//     }

//     @Test
//     void toCurrency_codeWithWhitespace_isTrimmedBeforeLookup() {
//         // given
//         String isoCodeWithSpaces = "  eur  ";
//         // when
//         Currency result = StringConversions.toCurrency(isoCodeWithSpaces, converter);
//         // then
//         assertNotNull(result);
//         assertEquals("EUR", result.getCurrencyCode());
//     }

//     @Test
//     void toCurrency_invalidCode_throwsIllegalArgumentException() {
//         // given
//         String badCode = "XYZ";
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toCurrency(badCode, converter));
//     }

//     @Test
//     void toCurrency_nullInput_throwsNullPointerException() {
//         // given
//         Object nullValue = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> StringConversions.toCurrency(nullValue, converter));
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("validCurrencyProvider")
//     void toCurrency_validCases(String input, Currency expected) {
//         // when
//         // converter not used
//         Currency result = StringConversions.toCurrency(input, null);
//         // then
//         assertNotNull(result);
//         assertEquals(expected.getCurrencyCode(), result.getCurrencyCode(), () -> "Expected currency code " + expected.getCurrencyCode() + " but got " + result.getCurrencyCode());
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("invalidCurrencyProvider")
//     void toCurrency_invalidCases(String input) {
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toCurrency(input, null), () -> "Expected IllegalArgumentException for input: " + input);
//     }

//     @Test
//     void toCurrency_nullFrom_throwsNullPointerException() {
//         // when / then
//         assertThrows(NullPointerException.class, () -> StringConversions.toCurrency(null, null), "Expected NullPointerException when 'from' is null");
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("typeMismatchProvider")
//     void toCurrency_typeMismatch(Object input) {
//         // when / then
//         assertThrows(ClassCastException.class, () -> StringConversions.toCurrency(input, null), () -> "Expected ClassCastException for input type: " + (input == null ? "null" : input.getClass()));
//     }

//     @Test
//     void toCurrency_internalWhitespace_throwsIllegalArgumentException() {
//         // given
//         // internal spaces remain after trim
//         String input = "U S D";
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toCurrency(input, null), "Expected IllegalArgumentException for input containing internal whitespace");
//     }
}