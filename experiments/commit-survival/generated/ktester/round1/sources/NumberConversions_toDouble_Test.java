package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDouble_Test {

    @Mock
    Converter // Not used by toDouble, but required by the signature
    converter;

    /**
     * Simple holder to keep test data together for parameterized tests.
     */
    private static final class ArgumentsHolder {

        final Object input;

        final double expected;

        final String description;

        ArgumentsHolder(Object input, double expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Custom Number subclass used in the “Custom Number implementation” test.
     */
    private static final class TestNumber extends Number {

        @Override
        public int intValue() {
            return 0;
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
            return 42.42;
        }
    }

    /**
     * Custom Number subclass whose doubleValue() throws an exception.
     */
    private static final class ExceptionNumber extends Number {

        @Override
        public int intValue() {
            throw new ArithmeticException("intValue error");
        }

        @Override
        public long longValue() {
            throw new ArithmeticException("longValue error");
        }

        @Override
        public float floatValue() {
            throw new ArithmeticException("floatValue error");
        }

        @Override
        public double doubleValue() {
            throw new ArithmeticException("doubleValue error");
        }
    }

    /**
     * 1. Valid Number conversions – additional primitive wrappers **
     */
    private static Stream<ArgumentsHolder> validNumberProvider() {
        return Stream.of(new ArgumentsHolder(new Byte((byte) 10), 10.0, "Byte value should be converted to double 10.0"), new ArgumentsHolder(new Short((short) -5), -5.0, "Short value should be converted to double -5.0"), new ArgumentsHolder(Long.MAX_VALUE, 9.223372036854776E18, "Maximum long value converted to double (may lose precision)"), new ArgumentsHolder(new BigDecimal("-12345.6789"), -12345.6789, "Negative BigDecimal should be converted correctly"));
    }

    /**
     * 2. Special floating‑point values **
     */
    private static Stream<ArgumentsHolder> specialFloatProvider() {
        return Stream.of(new ArgumentsHolder(Float.NaN, Double.NaN, "Float.NaN should propagate as NaN double"), new ArgumentsHolder(Float.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, "Float.POSITIVE_INFINITY should become double Infinity"), new ArgumentsHolder(Float.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, "Float.NEGATIVE_INFINITY should become double -Infinity"));
    }

    /**
     * 3. Overflow and underflow **
     */
    private static Stream<ArgumentsHolder> overflowUnderflowProvider() {
        return Stream.of(new ArgumentsHolder(new BigInteger("9"), 9.0, "Small BigInteger converts normally"), new ArgumentsHolder(new BigInteger("1234567890123456789012345678901234567890"), Double.POSITIVE_INFINITY, "Very large BigInteger exceeds double range, resulting in Infinity"), new ArgumentsHolder(new BigDecimal("1e-400"), 0.0, "BigDecimal with magnitude smaller than double min positive underflows to 0.0"));
    }

    /**
     * 4. Invalid inputs – ClassCastException **
     */
    private static Stream<Object> classCastExceptionProvider() {
        return Stream.of(// String
        "not a number", // Boolean
        Boolean.TRUE, // AtomicBoolean (does not extend Number)
        new AtomicBoolean(true));
    }

    @Test
    void toDouble_WithInteger_ReturnsCorrectDouble() {
        Integer input = 42;
        double result = NumberConversions.toDouble(input, converter);
        assertEquals(42.0, result);
    }

    @Test
    void toDouble_WithLong_ReturnsCorrectDouble() {
        Long input = 1234567890123L;
        double result = NumberConversions.toDouble(input, converter);
        assertEquals(input.doubleValue(), result);
    }

    @Test
    void toDouble_WithDouble_ReturnsSameValue() {
        Double input = 3.14;
        double result = NumberConversions.toDouble(input, converter);
        assertEquals(3.14, result);
    }

    @Test
    void toDouble_WithFloat_ReturnsCorrectDouble() {
        Float input = 2.5f;
        double result = NumberConversions.toDouble(input, converter);
        assertEquals(2.5, result);
    }

    @Test
    void toDouble_WithBigDecimal_ReturnsCorrectDouble() {
        BigDecimal input = new BigDecimal("123.456");
        double result = NumberConversions.toDouble(input, converter);
        assertEquals(input.doubleValue(), result);
    }

    @Test
    void toDouble_WithBigInteger_ReturnsCorrectDouble() {
        BigInteger input = new BigInteger("9876543210");
        double result = NumberConversions.toDouble(input, converter);
        assertEquals(input.doubleValue(), result);
    }

    @Test
    void toDouble_WithAtomicInteger_ReturnsCorrectDouble() {
        AtomicInteger input = new AtomicInteger(7);
        double result = NumberConversions.toDouble(input, converter);
        assertEquals(7.0, result);
    }

    @Test
    void toDouble_WithAtomicLong_ReturnsCorrectDouble() {
        AtomicLong input = new AtomicLong(9L);
        double result = NumberConversions.toDouble(input, converter);
        assertEquals(9.0, result);
    }

    @Test
    void toDouble_WithNull_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toDouble(null, converter));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validNumberProvider")
    void toDouble_AdditionalNumberTypes(ArgumentsHolder holder) {
        double result = NumberConversions.toDouble(holder.input, converter);
        assertEquals(holder.expected, result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("specialFloatProvider")
    void toDouble_SpecialFloatingPointValues(ArgumentsHolder holder) {
        double result = NumberConversions.toDouble(holder.input, converter);
        if (Double.isNaN(holder.expected)) {
            assertTrue(Double.isNaN(result), "Result should be NaN");
        } else {
            assertEquals(holder.expected, result);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("overflowUnderflowProvider")
    void toDouble_OverflowUnderflow(ArgumentsHolder holder) {
        double result = NumberConversions.toDouble(holder.input, converter);
        if (Double.isInfinite(holder.expected)) {
            assertTrue(Double.isInfinite(result) && result > 0, "Result should be positive Infinity");
        } else {
            assertEquals(holder.expected, result);
        }
    }

    @ParameterizedTest(name = "{index}: ClassCastException for input {0}")
    @MethodSource("classCastExceptionProvider")
    void toDouble_InvalidInputs_ClassCastException(Object badInput) {
        assertThrows(ClassCastException.class, () -> NumberConversions.toDouble(badInput, converter));
    }

    /**
     * 5. Custom Number implementation – normal behaviour **
     */
    @Test
    void toDouble_CustomNumberImplementation_ReturnsDoubleValue() {
        Number custom = new TestNumber();
        double result = NumberConversions.toDouble(custom, converter);
        assertEquals(42.42, result);
    }

    /**
     * 6. Custom Number implementation – exception propagation **
     */
    @Test
    void toDouble_CustomNumberThrowsException_Propagates() {
        Number bad = new ExceptionNumber();
        assertThrows(ArithmeticException.class, () -> NumberConversions.toDouble(bad, converter));
    }

    /**
     * 7. Non‑null converter handling – should be ignored **
     */
    @Test
    void toDouble_NonNullConverter_IgnoredDuringConversion() {
        // The mocked converter is already non‑null; the method does not use it.
        Integer input = 77;
        double result = NumberConversions.toDouble(input, converter);
        assertEquals(77.0, result);
    }
}
