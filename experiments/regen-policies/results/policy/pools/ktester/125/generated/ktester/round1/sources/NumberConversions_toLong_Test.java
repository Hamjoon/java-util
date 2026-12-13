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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLong_Test {

    @Mock
    private Converter // injected by Mockito
    mockConverter;

    private static Stream<Arguments> validNumberConversionsProvider() {
        return Stream.of(// Integer
        arguments(Integer.valueOf(42), null, 42L), // Long
        arguments(Long.valueOf(1_234_567_890_123L), null, 1_234_567_890_123L), // Double (truncates fractional part)
        arguments(Double.valueOf(3.14159), null, 3L), // BigDecimal (fraction discarded)
        arguments(new BigDecimal("9876543210.999"), null, 9_876_543_210L), // BigInteger (sign preserved)
        arguments(new BigInteger("-5555555555"), null, -5_555_555_555L), // Anonymous subclass of Number returning 10L from longValue()
        arguments(new Number() {

            @Override
            public int intValue() {
                return 1;
            }

            @Override
            public long longValue() {
                return 10L;
            }

            @Override
            public float floatValue() {
                return 1.0f;
            }

            @Override
            public double doubleValue() {
                return 1.0;
            }
        }, null, 10L));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// Null source → NullPointerException
        arguments(null, null, NullPointerException.class), // String source → ClassCastException
        arguments("123", null, ClassCastException.class), // Boolean source → ClassCastException
        arguments(Boolean.TRUE, null, ClassCastException.class), // AtomicInteger (not a Number) → ClassCastException
        arguments(new AtomicInteger(7), null, ClassCastException.class), // AtomicLong (not a Number) → ClassCastException
        arguments(new AtomicLong(99L), null, ClassCastException.class), // Custom Number that throws IllegalArgumentException from longValue()
        arguments(new Number() {

            @Override
            public int intValue() {
                return 0;
            }

            @Override
            public long longValue() {
                throw new IllegalArgumentException("forced");
            }

            @Override
            public float floatValue() {
                return 0f;
            }

            @Override
            public double doubleValue() {
                return 0.0;
            }
        }, null, IllegalArgumentException.class));
    }

    @Test
    void toLong_withInteger_returnsCorrectValue() {
        // given
        Integer source = 42;
        // when
        long result = NumberConversions.toLong(source, mockConverter);
        // then
        assertEquals(42L, result);
    }

    @Test
    void toLong_withLong_returnsSameValue() {
        // given
        // Long.MAX_VALUE
        Long source = 9_223_372_036_854_775_807L;
        // when
        long result = NumberConversions.toLong(source, mockConverter);
        // then
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    void toLong_withShort_returnsCorrectValue() {
        // given
        Short source = 7;
        // when
        long result = NumberConversions.toLong(source, mockConverter);
        // then
        assertEquals(7L, result);
    }

    @Test
    void toLong_withByte_returnsCorrectValue() {
        // given
        Byte source = (byte) 3;
        // when
        long result = NumberConversions.toLong(source, mockConverter);
        // then
        assertEquals(3L, result);
    }

    @Test
    void toLong_withDouble_truncatesFraction() {
        // given
        Double source = 3.99;
        // when
        long result = NumberConversions.toLong(source, mockConverter);
        // then
        assertEquals(3L, result);
    }

    @Test
    void toLong_withFloat_truncatesFraction() {
        // given
        Float source = -2.5f;
        // when
        long result = NumberConversions.toLong(source, mockConverter);
        // then
        assertEquals(-2L, result);
    }

    @Test
    void toLong_withBigDecimal_convertsCorrectly() {
        // given
        java.math.BigDecimal source = new java.math.BigDecimal("1234567890123");
        // when
        long result = NumberConversions.toLong(source, mockConverter);
        // then
        assertEquals(1_234_567_890_123L, result);
    }

    @Test
    void toLong_withBigInteger_convertsCorrectly() {
        // given
        java.math.BigInteger source = new java.math.BigInteger("9876543210");
        // when
        long result = NumberConversions.toLong(source, mockConverter);
        // then
        assertEquals(9_876_543_210L, result);
    }

    @Test
    void toLong_withNull_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> NumberConversions.toLong(source, mockConverter));
    }

    @Test
    void toLong_withNonNumber_throwsClassCastException() {
        // given
        String source = "not a number";
        // when / then
        assertThrows(ClassCastException.class, () -> NumberConversions.toLong(source, mockConverter));
    }

    /**
     * Valid conversions – each argument set contains:
     *   1. the {@code from} object,
     *   2. the {@code converter} (always {@code null} for these cases),
     *   3. the expected {@code long} result.
     */
    @ParameterizedTest(name = "[{index}] toLong({0}) == {2}")
    @MethodSource("validNumberConversionsProvider")
    void toLong_validNumberConversions(Object from, Converter converter, long expected) {
        long actual = NumberConversions.toLong(from, converter);
        assertEquals(expected, actual);
    }

    /**
     * Exception scenarios – each argument set contains:
     *   1. the {@code from} object,
     *   2. the {@code converter} (always {@code null}),
     *   3. the expected exception class.
     */
    @ParameterizedTest(name = "[{index}] toLong({0}) throws {2}")
    @MethodSource("exceptionScenariosProvider")
    void toLong_exceptionScenarios(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.toLong(from, converter));
    }
}
