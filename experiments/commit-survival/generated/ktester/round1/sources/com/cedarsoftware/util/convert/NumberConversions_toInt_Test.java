package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toInt_Test {

    /**
     * A mock {@link Converter} – not used by the method under test.
     */
    @Mock
    private Converter converter;

    /**
     * Mocked {@link Converter} – not used by the method under test.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideToIntCases() {
        return Stream.of(// Normal numeric conversions
        arguments(Integer.valueOf(42), 42, "Converts an Integer to int, expecting the same value."), arguments(Long.valueOf(1234567890123L), (int) 1234567890123L, "Converts a Long whose value exceeds int range; intValue() truncates to lower 32 bits."), arguments(Double.valueOf(3.99), 3, "Converts a Double; fractional part is discarded by intValue()."), arguments(new BigDecimal("-7.5"), -7, "Converts a BigDecimal; truncates toward zero."), arguments(new BigInteger("2147483648"), (int) new BigInteger("2147483648").intValue(), "Converts a BigInteger larger than Integer.MAX_VALUE; intValue() wraps around."), // Null and non‑Number inputs
        arguments(null, NullPointerException.class, "Passing null as the source object should cause a NullPointerException."), arguments("not a number", ClassCastException.class, "Passing a non‑Number (String) should trigger a ClassCastException."), arguments(new java.util.concurrent.atomic.AtomicInteger(5), ClassCastException.class, "AtomicInteger does not implement Number; the cast should fail."), // Edge numeric values
        arguments(Integer.valueOf(Integer.MAX_VALUE), Integer.MAX_VALUE, "Maximum int value should be returned unchanged."), arguments(Integer.valueOf(Integer.MIN_VALUE), Integer.MIN_VALUE, "Minimum int value should be returned unchanged."), arguments(Long.valueOf(Long.MAX_VALUE), (int) Long.MAX_VALUE, "Long.MAX_VALUE overflows int; lower 32 bits equal -1."), arguments(Long.valueOf(Long.MIN_VALUE), (int) Long.MIN_VALUE, "Long.MIN_VALUE overflows int; lower 32 bits equal 0."), arguments(Float.valueOf(Float.NaN), 0, "Float.NaN casts to int 0 via Number.intValue()."), arguments(Float.valueOf(Float.POSITIVE_INFINITY), Integer.MAX_VALUE, "Positive infinity casts to Integer.MAX_VALUE."), arguments(Float.valueOf(Float.NEGATIVE_INFINITY), Integer.MIN_VALUE, "Negative infinity casts to Integer.MIN_VALUE."), arguments(Double.valueOf(Double.NaN), 0, "Double.NaN casts to int 0."), arguments(Double.valueOf(Double.POSITIVE_INFINITY), Integer.MAX_VALUE, "Positive infinity for double casts to Integer.MAX_VALUE."), arguments(Double.valueOf(Double.NEGATIVE_INFINITY), Integer.MIN_VALUE, "Negative infinity for double casts to Integer.MIN_VALUE."), arguments(Short.valueOf((short) 123), 123, "Short value should be converted correctly."), arguments(Byte.valueOf((byte) -45), -45, "Byte value should be converted correctly."), arguments(new BigDecimal("2147483648"), (int) new BigDecimal("2147483648").intValue(), "BigDecimal just above Integer.MAX_VALUE wraps to Integer.MIN_VALUE."), // Custom Number subclass – normal behavior
        arguments(new Number() {

            @Override
            public int intValue() {
                return 99;
            }

            @Override
            public long longValue() {
                return 99L;
            }

            @Override
            public float floatValue() {
                return 99f;
            }

            @Override
            public double doubleValue() {
                return 99d;
            }
        }, 99, "Custom Number subclass returning 99 via intValue()."), // Additional non‑Number inputs
        arguments(new java.util.concurrent.atomic.AtomicLong(10L), ClassCastException.class, "AtomicLong does not implement Number; casting should fail."), arguments(new java.util.concurrent.atomic.AtomicBoolean(true), ClassCastException.class, "AtomicBoolean is not a Number; casting should fail."), // Number subclass that throws exceptions
        arguments(new Number() {

            @Override
            public int intValue() {
                throw new IllegalArgumentException("intValue failure");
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
        }, IllegalArgumentException.class, "Number subclass whose intValue() throws IllegalArgumentException; exception should propagate."), arguments(new Number() {

            @Override
            public int intValue() {
                throw new NullPointerException();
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
        }, NullPointerException.class, "Number subclass whose intValue() throws NullPointerException; exception should propagate."));
    }

    @Test
    void toInt_givenInteger_returnsSameValue() {
        // GIVEN
        Integer source = 42;
        // WHEN
        int result = NumberConversions.toInt(source, converter);
        // THEN
        assertEquals(42, result, "toInt should return the exact int value of an Integer");
    }

    @Test
    void toInt_givenLong_returnsTruncatedInt() {
        // GIVEN
        // larger than Integer.MAX_VALUE
        Long source = 1234567890123L;
        // WHEN
        int result = NumberConversions.toInt(source, converter);
        // THEN
        // Long.intValue() truncates the high‑order bits.
        assertEquals((int) source.longValue(), result, "toInt should return the truncated int value of a Long");
    }

    @Test
    void toInt_givenDouble_returnsTruncatedInt() {
        // GIVEN
        // fractional part should be discarded
        Double source = 12.99;
        // WHEN
        int result = NumberConversions.toInt(source, converter);
        // THEN
        assertEquals(12, result, "toInt should truncate the fractional part of a Double");
    }

    @Test
    void toInt_givenBigDecimal_returnsTruncatedInt() {
        // GIVEN
        java.math.BigDecimal source = new java.math.BigDecimal("9876.54321");
        // WHEN
        int result = NumberConversions.toInt(source, converter);
        // THEN
        assertEquals(9876, result, "toInt should truncate the fractional part of a BigDecimal");
    }

    @Test
    void toInt_givenNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> NumberConversions.toInt(source, converter), "toInt should throw NPE when the source object is null");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToIntCases")
    void toInt_various(Object from, Object expected, String description) {
        // -------------------------------------------------------------
        // GIVEN – the 'from' value is supplied, the converter is null
        // -------------------------------------------------------------
        Converter converter = null;
        // -------------------------------------------------------------
        // WHEN / THEN – either a result or an exception is expected
        // -------------------------------------------------------------
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> NumberConversions.toInt(from, converter), description);
        } else {
            // Expected a numeric result
            int expectedInt = (Integer) expected;
            int actual = NumberConversions.toInt(from, converter);
            assertEquals(expectedInt, actual, description);
        }
    }

    @Test
    void toInt_withNonNullConverter_ignored() {
        // GIVEN
        Integer source = Integer.valueOf(7);
        // WHEN
        int result = NumberConversions.toInt(source, mockConverter);
        // THEN
        assertEquals(7, result, "Converter argument should be ignored");
    }
}
