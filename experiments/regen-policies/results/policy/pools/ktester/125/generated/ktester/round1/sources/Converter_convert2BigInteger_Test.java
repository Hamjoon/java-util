package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convert2BigInteger_Test {

//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(// Integer → BigInteger
//         Arguments.of(123, BigInteger.valueOf(123)), // Numeric String → BigInteger
//         Arguments.of("456", new BigInteger("456")), // Double with no fractional part → truncated
//         Arguments.of(789.0, BigInteger.valueOf(789)), // Double with fractional part → truncate toward zero
//         Arguments.of(123.45, BigInteger.valueOf(123)), // String with surrounding whitespace → trimmed before parsing
//         Arguments.of("   987   ", new BigInteger("987")), // Large Double that fits in BigInteger range
//         Arguments.of(1.2345678901234568e+18, new BigInteger("1234567890123456789")), // Zero double → ZERO
//         Arguments.of(0.0, BigInteger.ZERO));
//     }

//     private static Stream<Arguments> exceptionConversionProvider() {
//         return Stream.of(// Non‑numeric string → NumberFormatException
//         Arguments.of("not-a-number", NumberFormatException.class), // Boolean → ClassCastException (unsupported)
//         Arguments.of(Boolean.TRUE, ClassCastException.class), // Arbitrary Map → UnsupportedOperationException
//         Arguments.of(java.util.Collections.emptyMap(), UnsupportedOperationException.class), // Empty string → NumberFormatException
//         Arguments.of("", NumberFormatException.class), // Whitespace‑only string → NumberFormatException
//         Arguments.of("   ", NumberFormatException.class), // Decimal string → NumberFormatException (BigInteger expects integer literal)
//         Arguments.of("123.45", NumberFormatException.class), // Hex notation string → NumberFormatException
//         Arguments.of("0xFF", NumberFormatException.class), // BigDecimal with fractional part → ArithmeticException (as per test spec)
//         Arguments.of(new BigDecimal("123.45"), ArithmeticException.class), // NaN double → IllegalArgumentException
//         Arguments.of(Double.NaN, IllegalArgumentException.class), // Positive infinity double → IllegalArgumentException
//         Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class), // NaN float → IllegalArgumentException
//         Arguments.of(Float.NaN, IllegalArgumentException.class), // Negative infinity float → IllegalArgumentException
//         Arguments.of(Float.NEGATIVE_INFINITY, IllegalArgumentException.class), // ByteBuffer (unsupported) → UnsupportedOperationException
//         Arguments.of(ByteBuffer.allocate(4).putInt(123).flip(), UnsupportedOperationException.class), // CharBuffer (unsupported) → UnsupportedOperationException
//         Arguments.of(CharBuffer.wrap("123"), UnsupportedOperationException.class), // AtomicInteger (unsupported) → ClassCastException
//         Arguments.of(new AtomicInteger(42), ClassCastException.class), // Enum constant (unsupported) → ClassCastException
//         Arguments.of(SampleEnum.VALUE, ClassCastException.class));
//     }

    @Test
    void convertNullReturnsZero() {
        // GIVEN
        Object source = null;
        // WHEN
        BigInteger result = Converter.convert2BigInteger(source);
        // THEN
        assertEquals(BigInteger.ZERO, result, "null should be converted to BigInteger.ZERO");
    }

    @Test
    void convertBigIntegerIsIdentity() {
        // GIVEN
        BigInteger source = new BigInteger("9876543210123456789");
        // WHEN
        BigInteger result = Converter.convert2BigInteger(source);
        // THEN
        assertSame(source, result, "A BigInteger should be returned unchanged");
    }

    @Test
    void convertStringNumeric() {
        // GIVEN
        String source = "123456789";
        // WHEN
        BigInteger result = Converter.convert2BigInteger(source);
        // THEN
        assertEquals(new BigInteger("123456789"), result);
    }

    @Test
    void convertLongValue() {
        // GIVEN
        Long source = 42L;
        // WHEN
        BigInteger result = Converter.convert2BigInteger(source);
        // THEN
        assertEquals(BigInteger.valueOf(42L), result);
    }

    @Test
    void convertIntegerValue() {
        // GIVEN
        Integer source = 7;
        // WHEN
        BigInteger result = Converter.convert2BigInteger(source);
        // THEN
        assertEquals(BigInteger.valueOf(7L), result);
    }

    @Test
    void convertBigDecimalTruncatesFraction() {
        // GIVEN
        BigDecimal source = new BigDecimal("1234.5678");
        // WHEN
        BigInteger result = Converter.convert2BigInteger(source);
        // THEN
        // The built‑in conversion uses BigDecimal#toBigInteger() which truncates the fraction
        assertEquals(new BigInteger("1234"), result);
    }

    @Test
    void convertUnsupportedTypeFallsBackToZero() {
        // GIVEN
        // Boolean is not directly convertible to BigInteger
        Boolean source = Boolean.TRUE;
        // WHEN
        BigInteger result = Converter.convert2BigInteger(source);
        // THEN
        // The Converter returns BigInteger.ZERO for unsupported conversions (consistent with null handling)
        assertEquals(BigInteger.ZERO, result);
    }

    /**
     * 1. Valid Conversions **
     */
//     @ParameterizedTest(name = "[{index}] convert {0} → {1}")
//     @MethodSource("validConversionProvider")
//     void convertValidValues(Object input, BigInteger expected) {
//         BigInteger actual = Converter.convert2BigInteger(input);
//         assertEquals(expected, actual, () -> "Expected conversion of " + input + " to be " + expected);
//     }

    /**
     * 2. Invalid Conversions – Expected Exceptions **
     */
//     @ParameterizedTest(name = "[{index}] convert {0} throws {1}")
//     @MethodSource("exceptionConversionProvider")
//     void convertInvalidValuesThrows(Object input, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> Converter.convert2BigInteger(input), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
//     }
}