package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toBigInteger_Test {

    /**
     * The Converter is required by the signature but not used by the implementation.
     *  A mock is sufficient and keeps the test focused on the conversion logic.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Empty and null handling
        Arguments.of(null, "0"), Arguments.of("", "0"), // Valid integer strings
        Arguments.of("12345", "12345"), Arguments.of("-9876", "-9876"), Arguments.of("+42", "42"), Arguments.of("000123", "123"), // Decimal truncation
        Arguments.of("123.987", "123"), Arguments.of("-45.67", "-45"), Arguments.of("0.999", "0"), // Scientific notation
        Arguments.of("1e3", "1000"), Arguments.of("-2E4", "-20000"), Arguments.of("5.6e2", "560"), // Very large number
        Arguments.of("1234567890123456789012345678901234567890", "1234567890123456789012345678901234567890"));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Invalid formats
        Arguments.of("abc", IllegalArgumentException.class), Arguments.of("12.34.56", IllegalArgumentException.class), Arguments.of("1,000", IllegalArgumentException.class), // Whitespace handling (BigDecimal does not trim)
        Arguments.of(" 123 ", IllegalArgumentException.class), // Sign‑only strings
        Arguments.of("+", IllegalArgumentException.class), Arguments.of("-", IllegalArgumentException.class), // Non‑String input – triggers ClassCastException on the cast
        Arguments.of(12345, ClassCastException.class));
    }

    @Test
    @DisplayName("Empty string returns BigInteger.ZERO")
    void emptyStringReturnsZero() {
        // given
        String input = "";
        // when
        BigInteger result = StringConversions.toBigInteger(input, mockConverter);
        // then
        assertEquals(BigInteger.ZERO, result, "Empty string should be converted to BigInteger.ZERO");
    }

    @Test
    @DisplayName("Valid integer string is converted correctly")
    void validIntegerString() {
        // given
        String input = "9876543210";
        // when
        BigInteger result = StringConversions.toBigInteger(input, mockConverter);
        // then
        assertEquals(new BigInteger("9876543210"), result);
    }

    @Test
    @DisplayName("Decimal string is truncated to integral part")
    void decimalStringIsTruncated() {
        // given
        String input = "12345.678";
        // when
        BigInteger result = StringConversions.toBigInteger(input, mockConverter);
        // then
        // BigDecimal("12345.678").toBigInteger() discards the fractional part → 12345
        assertEquals(new BigInteger("12345"), result);
    }

    @Test
    @DisplayName("Non‑numeric string throws IllegalArgumentException")
    void nonNumericStringThrows() {
        // given
        String input = "not-a-number";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toBigInteger(input, mockConverter));
        assertTrue(ex.getMessage().contains("not parseable as a BigInteger"), "Exception message should indicate parsing failure");
        assertNotNull(ex.getCause(), "The thrown IllegalArgumentException should wrap the original parsing exception");
    }

    @ParameterizedTest(name = "[{index}] toBigInteger(''{0}'') = {1}")
    @MethodSource("successfulConversionProvider")
    void successfulConversions(Object input, String expected) {
        // when
        BigInteger result = StringConversions.toBigInteger(input, mockConverter);
        // then
        assertEquals(new BigInteger(expected), result, () -> "Input: " + input + " should convert to " + expected);
    }

    @ParameterizedTest(name = "[{index}] toBigInteger(''{0}'') throws {1}")
    @MethodSource("exceptionConversionProvider")
    void exceptionConversions(Object input, Class<? extends Throwable> expectedException) {
        // when / then
        Throwable thrown = assertThrows(expectedException, () -> StringConversions.toBigInteger(input, mockConverter));
        // For IllegalArgumentException we also verify that a cause is present
        if (expectedException == IllegalArgumentException.class) {
            assertNotNull(thrown.getCause(), "IllegalArgumentException should wrap the original parsing exception");
        }
    }
}
