package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toInt_Test {

    /**
     * The Converter is not used by {@code NumberConversions.toInt}, but a non‑null instance
     *  is required by the method signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple stub implementation of {@link Converter}. The real implementation is irrelevant for these tests.
     */
//     private static class DummyConverter extends Converter {
        // No methods to implement for the purposes of this test suite.
    }

    /**
     * {@link Number} subclass whose {@code intValue()} throws {@link IllegalStateException}.
     */
    private static class ThrowingNumber extends Number {

        @Override
        public int intValue() {
            throw new IllegalStateException("intValue failure");
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            return 0f;
        }

        @Override
        public double doubleValue() {
            return 0d;
        }
    }

    /**
     * {@link Number} subclass whose {@code intValue()} throws a generic {@link RuntimeException}.
     */
    private static class ThrowingNumberRuntime extends Number {

        @Override
        public int intValue() {
            throw new RuntimeException("runtime failure");
        }

        @Override
        public long longValue() {
            return 0L;
        }

        @Override
        public float floatValue() {
            return 0f;
        }

        @Override
        public double doubleValue() {
            return 0d;
        }
    }

    static Stream<Arguments> validNumberInputs() {
        return Stream.of(Arguments.of("Integer value should be returned unchanged.", 42, 42), Arguments.of("Long value larger than int range is truncated to lower 32 bits via intValue().", 1234567890123L, 1912276171), Arguments.of("Double value is truncated toward zero.", 3.14, 3), Arguments.of("BigDecimal value is converted to int by discarding fractional part.", new BigDecimal("12345.67"), 12345), Arguments.of("AtomicInteger implements Number; its intValue() is returned.", new AtomicInteger(-7), -7), Arguments.of("BigInteger larger than int range is truncated to lower 32 bits.", new BigInteger("9876543210"), 1286608618));
    }

    static Stream<Arguments> floatSpecialValues() {
        return Stream.of(Arguments.of("Float.NaN converts to int 0 via Number.intValue().", Float.NaN, 0), Arguments.of("Float.POSITIVE_INFINITY casts to Integer.MAX_VALUE.", Float.POSITIVE_INFINITY, Integer.MAX_VALUE), Arguments.of("Float.NEGATIVE_INFINITY casts to Integer.MIN_VALUE.", Float.NEGATIVE_INFINITY, Integer.MIN_VALUE));
    }

    static Stream<Arguments> negativeAndZeroValues() {
        return Stream.of(Arguments.of("Negative zero double is truncated to 0.", -0.0d, 0), Arguments.of("Negative zero float is truncated to 0.", -0.0f, 0), Arguments.of("Zero long returns 0.", 0L, 0), Arguments.of("Negative int value is returned unchanged.", -7, -7));
    }

    static Stream<Arguments> boundaryIntegerValues() {
        return Stream.of(Arguments.of("Maximum int value stays the same.", Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of("Minimum int value stays the same.", Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of("Long.MAX_VALUE truncated to lower 32 bits yields -1.", Long.MAX_VALUE, -1), Arguments.of("Long.MIN_VALUE truncated to lower 32 bits yields 0.", Long.MIN_VALUE, 0));
    }

    static Stream<Arguments> nonNumberInputs() {
        return Stream.of(Arguments.of("A non‑Number object causes a ClassCastException.", "not a number"), Arguments.of("Any object that does not implement Number results in ClassCastException.", new Object()));
    }

    static Stream<Arguments> converterIgnoredCases() {
        return Stream.of(Arguments.of("A non‑null Converter does not affect the result; int value is still 42.", 42, 42), Arguments.of("AtomicLong is a Number; its intValue() is returned regardless of the Converter.", new AtomicLong(1234567890123L), -1912276171));
    }

    static Stream<Arguments> customNumberExceptions() {
        return Stream.of(Arguments.of("A Number subclass whose intValue() throws IllegalStateException should propagate that exception.", new ThrowingNumber(), IllegalStateException.class), Arguments.of("A Number subclass whose intValue() throws a generic RuntimeException should propagate that exception.", new ThrowingNumberRuntime(), RuntimeException.class));
    }

    @Test
    void toInt_withInteger_returnsSameValue() {
        Integer source = 42;
        int result = NumberConversions.toInt(source, mockConverter);
        assertEquals(42, result);
    }

    @Test
    void toInt_withLong_truncatesToInt() {
        Long source = 123L;
        int result = NumberConversions.toInt(source, mockConverter);
        assertEquals(123, result);
    }

    @Test
    void toInt_withDouble_truncatesFraction() {
        Double source = 3.99;
        int result = NumberConversions.toInt(source, mockConverter);
        assertEquals(3, result);
    }

    @Test
    void toInt_withBigDecimal_truncatesFraction() {
        BigDecimal source = new BigDecimal("5.75");
        int result = NumberConversions.toInt(source, mockConverter);
        assertEquals(5, result);
    }

    @Test
    void toInt_withByte_returnsIntValue() {
        Byte source = (byte) 7;
        int result = NumberConversions.toInt(source, mockConverter);
        assertEquals(7, result);
    }

    @Test
    void toInt_withShort_returnsIntValue() {
        Short source = (short) 9;
        int result = NumberConversions.toInt(source, mockConverter);
        assertEquals(9, result);
    }

    @Test
    void toInt_withNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toInt(null, mockConverter));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumberInputs")
    void toInt_validNumbers(String description, Object from, int expected) {
        int result = NumberConversions.toInt(from, mockConverter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("floatSpecialValues")
    void toInt_floatSpecialValues(String description, Float from, int expected) {
        int result = NumberConversions.toInt(from, mockConverter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("negativeAndZeroValues")
    void toInt_negativeAndZero(String description, Object from, int expected) {
        int result = NumberConversions.toInt(from, mockConverter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryIntegerValues")
    void toInt_boundaryValues(String description, Object from, int expected) {
        int result = NumberConversions.toInt(from, mockConverter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toInt_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toInt(null, mockConverter), "Passing null as the source object should throw NPE.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonNumberInputs")
    void toInt_nonNumber_throwsClassCastException(String description, Object from) {
        assertThrows(ClassCastException.class, () -> NumberConversions.toInt(from, mockConverter), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("converterIgnoredCases")
    void toInt_converterIgnored(String description, Object from, int expected) {
        // The mockConverter is a valid, non‑null Converter instance; the method should ignore it.
        int result = NumberConversions.toInt(from, mockConverter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("customNumberExceptions")
    void toInt_customNumberExceptionPropagation(String description, Number from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.toInt(from, mockConverter), description);
    }
}