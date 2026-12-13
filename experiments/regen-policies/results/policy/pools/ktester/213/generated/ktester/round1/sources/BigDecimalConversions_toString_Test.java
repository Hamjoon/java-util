package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toString_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by signature
    mockConverter;

    private static Stream<Arguments> validInputsProvider() {
        return Stream.of(// trailing zeros removed
        Arguments.of("BigDecimal with trailing zeros", new BigDecimal("123.4500"), null, "123.45"), // already clean
        Arguments.of("BigDecimal without trailing zeros", new BigDecimal("123.45"), null, "123.45"), // integer value
        Arguments.of("Integer‑valued BigDecimal", new BigDecimal("1000"), null, "1000"), // zero
        Arguments.of("Zero value", BigDecimal.ZERO, null, "0"), // negative with trailing zeros
        Arguments.of("Negative number with trailing zeros", new BigDecimal("-0.00100"), null, "-0.001"), // scientific notation (negative exponent)
        Arguments.of("Scientific notation – negative exponent", new BigDecimal("1E-10"), null, "0.0000000001"), // zero with scale
        Arguments.of("Zero represented with a scale", new BigDecimal("0.00"), null, "0"), // many leading zeros + trailing zeros
        Arguments.of("Small fraction with many leading zeros", new BigDecimal("0.0000012300"), null, "0.00000123"), // scientific notation (positive exponent)
        Arguments.of("Scientific notation – positive exponent", new BigDecimal("1E+5"), null, "100000"), // scientific notation – large negative exponent
        Arguments.of("Scientific notation – large negative exponent", new BigDecimal("1E-20"), null, "0.00000000000000000001"), // large integer part with trailing zeros after decimal point
        Arguments.of("Very large integer with trailing zeros", new BigDecimal("12345678901234567890.0000"), null, "12345678901234567890"), // extremely large number with fractional part and trailing zeros
        Arguments.of("Extremely large decimal with fraction", new BigDecimal("123456789012345678901234567890.12345000"), null, "123456789012345678901234567890.12345"));
    }

    @Test
    void toString_StripsTrailingZeros() {
        BigDecimal input = new BigDecimal("123.4500");
        String result = BigDecimalConversions.toString(input, mockConverter);
        assertEquals("123.45", result);
    }

    @Test
    void toString_IntegerValue_NoTrailingZeros() {
        BigDecimal input = new BigDecimal("1000");
        String result = BigDecimalConversions.toString(input, mockConverter);
        assertEquals("1000", result);
    }

    @Test
    void toString_ZeroValue() {
        BigDecimal input = new BigDecimal("0.0000");
        String result = BigDecimalConversions.toString(input, mockConverter);
        assertEquals("0", result);
    }

    @Test
    void toString_NegativeValue_StripsTrailingZeros() {
        BigDecimal input = new BigDecimal("-12.3400");
        String result = BigDecimalConversions.toString(input, mockConverter);
        assertEquals("-12.34", result);
    }

    @Test
    void toString_SmallFraction_StripsTrailingZerosButKeepsLeadingZeros() {
        BigDecimal input = new BigDecimal("0.0000012300");
        String result = BigDecimalConversions.toString(input, mockConverter);
        assertEquals("0.00000123", result);
    }

    @Test
    void toString_NonBigDecimal_ThrowsClassCastException() {
        Object notABigDecimal = "not a big decimal";
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toString(notABigDecimal, mockConverter));
    }

    /**
     * Valid inputs that should produce a plain string without trailing zeros.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validInputsProvider")
    void toString_ValidInputs(String description, BigDecimal from, Converter converter, String expected) {
        // Act
        String result = BigDecimalConversions.toString(from, converter);
        // Assert
        assertEquals(expected, result, description);
    }

    /**
     * Null `from` argument – should throw NullPointerException.
     */
    @Test
    void toString_NullFrom_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toString(null, null));
    }

    /**
     * Invalid type for `from` – should throw ClassCastException.
     */
    @Test
    void toString_InvalidType_ThrowsClassCastException() {
        Object notABigDecimal = "not a BigDecimal";
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toString(notABigDecimal, null));
    }

    /**
     * The `converter` argument is ignored; passing a non‑null dummy converter
     * must not affect the result.
     */
    @Test
    void toString_ConverterIgnored_NonNullConverterHasNoEffect() {
        // Create a dummy (mock) converter that is not used by the method.
        Converter dummyConverter = mock(Converter.class);
        BigDecimal input = new BigDecimal("123.4500");
        String result = BigDecimalConversions.toString(input, dummyConverter);
        assertEquals("123.45", result, "Result should be independent of the converter instance");
    }

    /**
     * Negative integer values – sign must be preserved, no decimal point added.
     */
    @Test
    void toString_NegativeIntegerValue() {
        BigDecimal input = new BigDecimal("-5000");
        String result = BigDecimalConversions.toString(input, mockConverter);
        assertEquals("-5000", result);
    }
}
