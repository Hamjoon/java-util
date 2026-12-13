package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toBigDecimal_Test {

    /**
     * A mock {@link Converter}. The method under test does not use it, but it must be supplied.
     */
    @Mock
    Converter mockConverter;

    private static Stream<Arguments> validNumericProvider() {
        return Stream.of(// normal decimal
        Arguments.of("123.45", new BigDecimal("123.45")), // zero
        Arguments.of("0", new BigDecimal("0")), // scientific notation (lower‑case e)
        Arguments.of("1e-2", new BigDecimal("0.01")), // negative number
        Arguments.of("-987.65", new BigDecimal("-987.65")), // leading plus sign
        Arguments.of("+42", new BigDecimal("42")), // zero with trailing scale (scale must be preserved)
        Arguments.of("0.0000", new BigDecimal("0.0000")), // very large integer
        Arguments.of("9999999999999999999999999999", new BigDecimal("9999999999999999999999999999")), // decimal without leading zero
        Arguments.of(".5", new BigDecimal("0.5")), // scientific notation with explicit plus exponent
        Arguments.of("1E+3", new BigDecimal("1E+3")));
    }

    private static Stream<Arguments> invalidNumericProvider() {
        return Stream.of(Arguments.of("abc"), Arguments.of("123,456"), Arguments.of("NaN"), Arguments.of("+"), Arguments.of("-"), Arguments.of("1.2.3"), Arguments.of("1e"), Arguments.of(" 123"), Arguments.of("123 "), Arguments.of("\n123"));
    }

    @Test
    void toBigDecimal_WithNullString_ReturnsZero() {
        // given
        // casting null to String yields null inside the method
        Object source = null;
        // when
        BigDecimal result = StringConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(BigDecimal.ZERO, result, "Null input should be treated as empty and converted to BigDecimal.ZERO");
    }

    @Test
    void toBigDecimal_WithEmptyString_ReturnsZero() {
        // given
        Object source = "";
        // when
        BigDecimal result = StringConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(BigDecimal.ZERO, result, "Empty string should be converted to BigDecimal.ZERO");
    }

    @Test
    void toBigDecimal_WithValidNumericString_ReturnsParsedValue() {
        // given
        Object source = "12345.6789";
        // when
        BigDecimal result = StringConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(new BigDecimal("12345.6789"), result, "String representation of a number should be parsed correctly");
    }

    @Test
    void toBigDecimal_WithNegativeNumberString_ReturnsParsedValue() {
        // given
        Object source = "-42";
        // when
        BigDecimal result = StringConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(new BigDecimal("-42"), result, "Negative numeric strings should be parsed correctly");
    }

    @Test
    void toBigDecimal_WithInvalidNumericString_ThrowsIllegalArgumentException() {
        // given
        Object source = "not-a-number";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toBigDecimal(source, mockConverter), "Non‑numeric strings should cause IllegalArgumentException");
        // Verify that the cause is a NumberFormatException and that the message contains the original value
        assertTrue(ex.getCause() instanceof NumberFormatException, "Cause of the exception should be NumberFormatException");
        assertTrue(ex.getMessage().contains("not-a-number"), "Exception message should contain the original, unparsable value");
    }

    @Test
    void toBigDecimal_WithWhitespaceString_ReturnsZero() {
        // given
        Object source = "   ";
        // when
        BigDecimal result = StringConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(BigDecimal.ZERO, result, "String containing only whitespace should be considered empty and return BigDecimal.ZERO");
    }

    @Test
    void toBigDecimal_WithNonStringObject_ThrowsClassCastException() {
        // given
        Object source = new StringBuilder("123");
        // when / then
        assertThrows(ClassCastException.class, () -> StringConversions.toBigDecimal(source, mockConverter), "Providing a non‑String object should result in ClassCastException");
    }
}
