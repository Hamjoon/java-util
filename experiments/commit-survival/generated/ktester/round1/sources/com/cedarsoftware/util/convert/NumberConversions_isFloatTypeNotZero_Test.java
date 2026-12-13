package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isFloatTypeNotZero_Test {

    /**
     * Shared Converter used by all test cases.
     */
    private static Converter converter;

    /**
     * Simple placeholder class used for custom‑converter tests.
     */
    static class CustomNumber {

        final double value;

        CustomNumber(double v) {
            this.value = v;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract in this version of the library,
        // so we instantiate it via an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    private static Stream<Arguments> zeroAndNonZeroProvider() {
        return Stream.of(Arguments.of(0.0d, converter, false, "primitive double zero"), Arguments.of(0.0f, converter, false, "primitive float zero"), Arguments.of(0, converter, false, "integer zero"), Arguments.of("0", converter, false, "String \"0\""), Arguments.of(null, converter, false, "null input"), Arguments.of(BigDecimal.ZERO, converter, false, "BigDecimal zero"), Arguments.of(BigInteger.ZERO, converter, false, "BigInteger zero"), Arguments.of(new AtomicInteger(0), converter, false, "AtomicInteger zero"), Arguments.of(new AtomicLong(0L), converter, false, "AtomicLong zero"), Arguments.of(new AtomicBoolean(false), converter, false, "AtomicBoolean false"), Arguments.of(new Date(0L), converter, false, "Date epoch (0 ms)"), Arguments.of(" 0 ", converter, false, "String with surrounding spaces representing zero"), Arguments.of(5.5d, converter, true, "primitive double non‑zero"), Arguments.of(2.71f, converter, true, "primitive float non‑zero"), Arguments.of(42, converter, true, "integer non‑zero"), Arguments.of("7.89", converter, true, "String non‑zero"), Arguments.of(new BigDecimal("0.0001"), converter, true, "BigDecimal non‑zero"), Arguments.of(new BigInteger("987654321"), converter, true, "BigInteger non‑zero"), Arguments.of(new AtomicInteger(42), converter, true, "AtomicInteger non‑zero"), Arguments.of(new AtomicLong(-7L), converter, true, "AtomicLong negative non‑zero"), Arguments.of(new AtomicBoolean(true), converter, true, "AtomicBoolean true"), Arguments.of(new Date(1_600_000_000_000L), converter, true, "Date non‑epoch"), Arguments.of("  2.5  ", converter, true, "String with surrounding spaces representing non‑zero"));
    }

    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of(new Object()), Arguments.of(Boolean.TRUE), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(Character.valueOf('a')));
    }

    /**
     * Helper to create a mock {@link Converter} that returns {@code result} when
     *  {@code convert(..., Double.class)} is invoked.
     */
//     private static Converter mockConverterReturning(Double result) {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Double.class))).thenReturn(result);
//         return mock;
//     }

    /**
     * Helper to create a mock {@link Converter} that throws {@code ex} when
     *  {@code convert(..., Double.class)} is invoked.
     */
//     private static Converter mockConverterThrowing(RuntimeException ex) {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Double.class))).thenThrow(ex);
//         return mock;
//     }

    @Test
    void zeroDoubleReturnsFalse() {
        Double zero = 0.0;
        assertFalse(NumberConversions.isFloatTypeNotZero(zero, converter), "Double zero should be considered zero");
    }

    @Test
    void zeroFloatReturnsFalse() {
        Float zero = 0.0f;
        assertFalse(NumberConversions.isFloatTypeNotZero(zero, converter), "Float zero should be considered zero");
    }

    @Test
    void zeroIntegerReturnsFalse() {
        Integer zero = 0;
        assertFalse(NumberConversions.isFloatTypeNotZero(zero, converter), "Integer zero should be considered zero");
    }

    @Test
    void zeroLongReturnsFalse() {
        Long zero = 0L;
        assertFalse(NumberConversions.isFloatTypeNotZero(zero, converter), "Long zero should be considered zero");
    }

    @Test
    void zeroBigDecimalReturnsFalse() {
        BigDecimal zero = BigDecimal.ZERO;
        assertFalse(NumberConversions.isFloatTypeNotZero(zero, converter), "BigDecimal zero should be considered zero");
    }

    @Test
    void zeroStringReturnsFalse() {
        String zero = "0";
        assertFalse(NumberConversions.isFloatTypeNotZero(zero, converter), "String \"0\" should be considered zero");
    }

    @Test
    void nullReturnsFalse() {
        assertFalse(NumberConversions.isFloatTypeNotZero(null, converter), "null should be treated as zero by the conversion logic");
    }

    @Test
    void nonZeroDoubleReturnsTrue() {
        Double value = 3.1415;
        assertTrue(NumberConversions.isFloatTypeNotZero(value, converter), "Non‑zero Double should be considered non‑zero");
    }

    @Test
    void nonZeroFloatReturnsTrue() {
        Float value = 2.71f;
        assertTrue(NumberConversions.isFloatTypeNotZero(value, converter), "Non‑zero Float should be considered non‑zero");
    }

    @Test
    void nonZeroIntegerReturnsTrue() {
        Integer value = 42;
        assertTrue(NumberConversions.isFloatTypeNotZero(value, converter), "Non‑zero Integer should be considered non‑zero");
    }

    @Test
    void nonZeroLongReturnsTrue() {
        Long value = 123456789L;
        assertTrue(NumberConversions.isFloatTypeNotZero(value, converter), "Non‑zero Long should be considered non‑zero");
    }

    @Test
    void nonZeroBigDecimalReturnsTrue() {
        BigDecimal value = new BigDecimal("0.0001");
        assertTrue(NumberConversions.isFloatTypeNotZero(value, converter), "Non‑zero BigDecimal should be considered non‑zero");
    }

    @Test
    void nonZeroStringReturnsTrue() {
        String value = "7.89";
        assertTrue(NumberConversions.isFloatTypeNotZero(value, converter), "String representing a non‑zero number should be considered non‑zero");
    }

    @ParameterizedTest(name = "{3} → expected {2}")
    @MethodSource("zeroAndNonZeroProvider")
    void testZeroAndNonZeroValues(Object from, Converter conv, boolean expected, String description) {
        assertEquals(expected, NumberConversions.isFloatTypeNotZero(from, conv), description);
    }

    @Test
    void negativeZeroDoubleReturnsFalse() {
        assertFalse(NumberConversions.isFloatTypeNotZero(-0.0d, converter), "Negative double zero should be treated as zero");
    }

    @Test
    void negativeZeroFloatReturnsFalse() {
        assertFalse(NumberConversions.isFloatTypeNotZero(-0.0f, converter), "Negative float zero should be treated as zero");
    }

    @ParameterizedTest(name = "{0} → true")
    @ValueSource(strings = { "POSITIVE_INFINITY", "NEGATIVE_INFINITY" })
    void infinityDoubleReturnsTrue(String sign) {
        double value = sign.equals("POSITIVE_INFINITY") ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;
        assertTrue(NumberConversions.isFloatTypeNotZero(value, converter), "Infinity (" + sign + ") must be considered non‑zero");
    }

    @ParameterizedTest(name = "{0} → true")
    @ValueSource(strings = { "POSITIVE_INFINITY", "NEGATIVE_INFINITY" })
    void infinityFloatReturnsTrue(String sign) {
        float value = sign.equals("POSITIVE_INFINITY") ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
        assertTrue(NumberConversions.isFloatTypeNotZero(value, converter), "Infinity (" + sign + ") must be considered non‑zero");
    }

    @Test
    void doubleNaNReturnsTrue() {
        assertTrue(NumberConversions.isFloatTypeNotZero(Double.NaN, converter), "Double.NaN should be considered non‑zero");
    }

    @Test
    void floatNaNReturnsTrue() {
        assertTrue(NumberConversions.isFloatTypeNotZero(Float.NaN, converter), "Float.NaN should be considered non‑zero");
    }

    @ParameterizedTest(name = "Parsing \"{0}\" throws NumberFormatException")
    @ValueSource(strings = { "abc", "" })
    void invalidStringParsingThrows(String s) {
        assertThrows(NumberFormatException.class, () -> NumberConversions.isFloatTypeNotZero(s, converter), "Parsing an invalid string should throw NumberFormatException");
    }

    @ParameterizedTest(name = "Unsupported type {0} throws IllegalArgumentException")
    @MethodSource("unsupportedTypesProvider")
    void unsupportedTypesThrow(Object from) {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.isFloatTypeNotZero(from, converter), "Unsupported type should raise IllegalArgumentException");
    }

    @Test
    void customNumberWithMockConverterReturningZero() {
        Converter mock = mockConverterReturning(0.0);
        assertFalse(NumberConversions.isFloatTypeNotZero(new CustomNumber(0.0), mock), "Mock converter returns zero → method should return false");
    }

    @Test
    void customNumberWithMockConverterReturningTwo() {
        Converter mock = mockConverterReturning(2.0);
        assertTrue(NumberConversions.isFloatTypeNotZero(new CustomNumber(2.0), mock), "Mock converter returns 2.0 → method should return true");
    }

//     @Test
//     void customNumberWithMockConverterReturningNull() {
//         // Simulate a converter that returns null; toDouble should treat it as 0.0.
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Double.class))).thenReturn(null);
//         assertFalse(NumberConversions.isFloatTypeNotZero(new CustomNumber(5.0), mock), "Converter returns null → treated as zero → false");
//     }

    @Test
    void customNumberWithMockConverterThrowingException() {
        RuntimeException ex = new RuntimeException("conversion failure");
        Converter mock = mockConverterThrowing(ex);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> NumberConversions.isFloatTypeNotZero(new CustomNumber(5.0), mock), "Exception from converter must propagate");
        assertSame(ex, thrown, "Propagated exception should be the same instance");
    }

//     @Test
//     void customNumberWithMockConverterReturningNonNumericString() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Double.class))).thenReturn("abc");
//         assertThrows(NumberFormatException.class, () -> NumberConversions.isFloatTypeNotZero(new CustomNumber(5.0), mock), "Non‑numeric String from converter should cause NumberFormatException");
//     }

//     @Test
//     void customNumberWithMockConverterReturningUnsupportedObject() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Double.class))).thenReturn(new Object());
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.isFloatTypeNotZero(new CustomNumber(5.0), mock), "Unsupported object from converter should raise IllegalArgumentException");
//     }

    @Test
    void customNumberWithNullConverterShouldFail() {
        // The real conversion logic for CustomNumber requires a converter; passing null must fail.
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.isFloatTypeNotZero(new CustomNumber(5.0), null), "Null converter for CustomNumber should raise IllegalArgumentException");
    }
}