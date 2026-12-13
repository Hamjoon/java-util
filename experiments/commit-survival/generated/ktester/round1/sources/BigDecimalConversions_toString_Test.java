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

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toString_Test {

    // to satisfy the method signature and to demonstrate proper setup.
    @Mock
    private Converter mockConverter;

    /**
     * Supplies all normal and edge test cases from the JSON specification.
     */
    private static Stream<Arguments> provideNormalAndEdgeCases() {
        return Stream.of(// Normal cases
        Arguments.of(new BigDecimal("123.4500"), true, "123.45"), Arguments.of(new BigDecimal("0.0000001000"), true, "0.0000001"), Arguments.of(new BigDecimal("-987.65000"), true, "-987.65"), Arguments.of(new BigDecimal("12300"), true, "12300"), Arguments.of(new BigDecimal("0"), true, "0"), // Edge cases
        Arguments.of(new BigDecimal("0.0"), true, "0"), Arguments.of(new BigDecimal("-0.0000"), true, "0"), Arguments.of(new BigDecimal("1E+3"), true, "1000"), Arguments.of(new BigDecimal("1E-3"), true, "0.001"), Arguments.of(new BigDecimal("123.0000010000"), true, "123.000001"), Arguments.of(new BigDecimal("0.1000"), true, "0.1"), Arguments.of(new BigDecimal("9999999999999999999999999999"), true, "9999999999999999999999999999"), Arguments.of(new BigDecimal("-12345678901234567890.0000"), true, "-12345678901234567890"), // The last edge case uses a non‑null Converter (mock)
        Arguments.of(new BigDecimal("0.0000012300"), false, "0.00000123"));
    }

    /**
     * Supplies all exception test cases from the JSON specification.
     */
    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Null 'from' argument – results in NullPointerException when
        // stripTrailingZeros() is invoked on a null reference.
        Arguments.of(null, true, NullPointerException.class), // Non‑BigDecimal argument – ClassCastException from the cast.
        Arguments.of(Integer.valueOf(5), true, ClassCastException.class), // Arbitrary Object – also results in ClassCastException.
        Arguments.of(new Object(), false, ClassCastException.class));
    }

    @Test
    void toString_returnsPlainString_withoutTrailingZeros() {
        // given
        BigDecimal input = new BigDecimal("123.4500");
        // when
        String result = BigDecimalConversions.toString(input, mockConverter);
        // then
        assertEquals("123.45", result);
    }

    @Test
    void toString_returnsPlainString_forWholeNumber() {
        // given
        BigDecimal input = new BigDecimal("123");
        // when
        String result = BigDecimalConversions.toString(input, mockConverter);
        // then
        assertEquals("123", result);
    }

    @Test
    void toString_returnsPlainString_forZero() {
        // given
        BigDecimal input = new BigDecimal("0.0000");
        // when
        String result = BigDecimalConversions.toString(input, mockConverter);
        // then
        assertEquals("0", result);
    }

    @Test
    void toString_returnsPlainString_forNegativeNumber() {
        // given
        BigDecimal input = new BigDecimal("-10.00");
        // when
        String result = BigDecimalConversions.toString(input, mockConverter);
        // then
        assertEquals("-10", result);
    }

    @Test
    void toString_returnsPlainString_forVerySmallScale() {
        // given
        BigDecimal input = new BigDecimal("1.0000000000000000000");
        // when
        String result = BigDecimalConversions.toString(input, mockConverter);
        // then
        assertEquals("1", result);
    }

    @Test
    void toString_throwsClassCastException_whenInputIsNotBigDecimal() {
        // given
        Object notABigDecimal = "not a number";
        // when / then
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toString(notABigDecimal, mockConverter));
    }

    /**
     * Normal and edge cases – the expected string result is asserted.
     *
     * The third argument indicates whether the {@code Converter} argument
     * should be {@code null} (true) or the injected {@code mockConverter}
     * (false).  The method under test ignores this argument, but we still
     * verify that both possibilities are handled without side‑effects.
     */
    @ParameterizedTest(name = "[{index}] toString({0}) → \"{2}\"")
    @MethodSource("provideNormalAndEdgeCases")
    void toString_returnsExpectedString(BigDecimal from, boolean converterIsNull, String expected) {
        // Arrange
        Converter converter = converterIsNull ? null : mockConverter;
        // Act
        String result = BigDecimalConversions.toString(from, converter);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Exception cases – verifies that the correct exception type is thrown.
     */
    @ParameterizedTest(name = "[{index}] toString({0}) throws {2}")
    @MethodSource("provideExceptionCases")
    void toString_throwsExpectedException(Object from, boolean converterIsNull, Class<? extends Throwable> expectedException) {
        // Arrange
        Converter converter = converterIsNull ? null : mockConverter;
        // Act & Assert
        assertThrows(expectedException, () -> BigDecimalConversions.toString(from, converter));
    }
}
