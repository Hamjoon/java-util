package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.Currency;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCurrency_Test {

    /**
     * Converter instance used for all tests – it does not affect the static toCurrency logic.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> validCurrencyProvider() {
        return Stream.of(// standard ISO‑4217 code
        Arguments.of("USD", Currency.getInstance("USD")), // leading/trailing whitespace and lower‑case letters – trimmed and case‑insensitive
        Arguments.of("  eur  ", Currency.getInstance("EUR")), // another valid code
        Arguments.of("JPY", Currency.getInstance("JPY")), // whitespace characters other than space (tab, newline) are trimmed
        Arguments.of("\tUSD\n", Currency.getInstance("USD")));
    }

    private static Stream<Arguments> invalidCurrencyProvider() {
        return Stream.of(// unknown code
        Arguments.of("ABC"), // too short
        Arguments.of("US"), // empty after trim
        Arguments.of(""), // only whitespace
        Arguments.of("   "), // too long
        Arguments.of("USDD"), // numeric string
        Arguments.of("123"));
    }

    private static Stream<Arguments> typeMismatchProvider() {
        return Stream.of(// Integer
        Arguments.of(123), // Boolean
        Arguments.of(true), // StringBuilder (non‑String)
        Arguments.of(new StringBuilder("USD")));
    }

    @Test
    void toCurrency_validCode_returnsCurrency() {
        // given
        String isoCode = "USD";
        // when
        Currency result = StringConversions.toCurrency(isoCode, converter);
        // then
        assertNotNull(result);
        assertEquals("USD", result.getCurrencyCode());
    }

    @Test
    void toCurrency_codeWithWhitespace_isTrimmedBeforeLookup() {
        // given
        String isoCodeWithSpaces = "  eur  ";
        // when
        Currency result = StringConversions.toCurrency(isoCodeWithSpaces, converter);
        // then
        assertNotNull(result);
        assertEquals("EUR", result.getCurrencyCode());
    }

    @Test
    void toCurrency_invalidCode_throwsIllegalArgumentException() {
        // given
        String badCode = "XYZ";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toCurrency(badCode, converter));
    }

    @Test
    void toCurrency_nullInput_throwsNullPointerException() {
        // given
        Object nullValue = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toCurrency(nullValue, converter));
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("validCurrencyProvider")
    void toCurrency_validCases(String input, Currency expected) {
        // when
        // converter not used
        Currency result = StringConversions.toCurrency(input, null);
        // then
        assertNotNull(result);
        assertEquals(expected.getCurrencyCode(), result.getCurrencyCode(), () -> "Expected currency code " + expected.getCurrencyCode() + " but got " + result.getCurrencyCode());
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("invalidCurrencyProvider")
    void toCurrency_invalidCases(String input) {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toCurrency(input, null), () -> "Expected IllegalArgumentException for input: " + input);
    }

    @Test
    void toCurrency_nullFrom_throwsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toCurrency(null, null), "Expected NullPointerException when 'from' is null");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("typeMismatchProvider")
    void toCurrency_typeMismatch(Object input) {
        // when / then
        assertThrows(ClassCastException.class, () -> StringConversions.toCurrency(input, null), () -> "Expected ClassCastException for input type: " + (input == null ? "null" : input.getClass()));
    }

    @Test
    void toCurrency_internalWhitespace_throwsIllegalArgumentException() {
        // given
        // internal spaces remain after trim
        String input = "U S D";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toCurrency(input, null), "Expected IllegalArgumentException for input containing internal whitespace");
    }
}