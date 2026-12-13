package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toByte_Test {

    @Mock
    Converter // Converter is not used by the method, but required by the signature
    converter;

    static Stream<Arguments> validNumberConversions() {
        return Stream.of(Arguments.of(Byte.valueOf((byte) 5), (byte) 5), Arguments.of(Short.valueOf((short) 12), (byte) 12), Arguments.of(Integer.valueOf(100), (byte) 100), Arguments.of(Long.valueOf(127L), (byte) 127), Arguments.of(Float.valueOf(3.14f), (byte) 3), Arguments.of(Double.valueOf(-45.99), (byte) -45), Arguments.of(new BigInteger("-128"), (byte) -128), Arguments.of(new BigDecimal("127.9"), (byte) 127));
    }

    static Stream<Arguments> boundaryValues() {
        return Stream.of(Arguments.of(Byte.valueOf(Byte.MAX_VALUE), (byte) 127), Arguments.of(Byte.valueOf(Byte.MIN_VALUE), (byte) -128));
    }

    static Stream<Arguments> overflowPositive() {
        return Stream.of(Arguments.of(Integer.valueOf(128), (byte) -128), Arguments.of(Integer.valueOf(256), (byte) 0), Arguments.of(Long.valueOf(300L), (byte) 44), Arguments.of(new BigInteger("1024"), (byte) 0));
    }

    static Stream<Arguments> overflowNegative() {
        return Stream.of(Arguments.of(Integer.valueOf(-129), (byte) 127), Arguments.of(Long.valueOf(-130L), (byte) 126));
    }

    static Stream<Arguments> zeroAndSign() {
        return Stream.of(Arguments.of(Integer.valueOf(0), (byte) 0), Arguments.of(Double.valueOf(-0.0), (byte) 0));
    }

    static Stream<Arguments> specialFloatingPoint() {
        return Stream.of(Arguments.of(Float.valueOf(Float.NaN), (byte) 0), Arguments.of(Float.valueOf(Float.POSITIVE_INFINITY), (byte) -1), Arguments.of(Float.valueOf(Float.NEGATIVE_INFINITY), (byte) 0));
    }

    static Stream<Arguments> nullAndTypeMismatch() {
        return Stream.of(Arguments.of(null, NullPointerException.class), Arguments.of("123", ClassCastException.class));
    }

    @Test
    void toByte_WithByte_ReturnsSameValue() {
        Byte from = 12;
        byte result = NumberConversions.toByte(from, converter);
        assertEquals((byte) 12, result);
    }

    @Test
    void toByte_WithIntegerWithinRange_ReturnsCorrectByte() {
        Integer from = 100;
        byte result = NumberConversions.toByte(from, converter);
        assertEquals((byte) 100, result);
    }

    @Test
    void toByte_WithIntegerOverflow_ReturnsWrappedByte() {
        // 130 -> (byte)130 == -126
        Integer from = 130;
        byte result = NumberConversions.toByte(from, converter);
        assertEquals((byte) -126, result);
    }

    @Test
    void toByte_WithLongNegative_ReturnsCorrectByte() {
        Long from = -45L;
        byte result = NumberConversions.toByte(from, converter);
        assertEquals((byte) -45, result);
    }

    @Test
    void toByte_WithDoubleTruncatesFraction() {
        Double from = 12.99;
        byte result = NumberConversions.toByte(from, converter);
        // (byte)12.99 == 12
        assertEquals((byte) 12, result);
    }

    @Test
    void toByte_WithBigDecimal() {
        BigDecimal from = new BigDecimal("127");
        byte result = NumberConversions.toByte(from, converter);
        assertEquals((byte) 127, result);
    }

    @Test
    void toByte_WithBigIntegerOverflow() {
        // 258 -> (byte)258 == 2
        BigInteger from = new BigInteger("258");
        byte result = NumberConversions.toByte(from, converter);
        assertEquals((byte) 2, result);
    }

    @Test
    void toByte_WithNull_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toByte(null, converter));
    }

    @Test
    void toByte_WithNonNumber_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> NumberConversions.toByte("not a number", converter));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] toByte({0}) → {1}")
    @MethodSource("validNumberConversions")
    void toByte_ValidNumberConversions(Object from, byte expected) {
        byte result = NumberConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] toByte({0}) → {1}")
    @MethodSource("boundaryValues")
    void toByte_BoundaryValues(Object from, byte expected) {
        byte result = NumberConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] toByte({0}) → {1}")
    @MethodSource("overflowPositive")
    void toByte_OverflowPositive(Object from, byte expected) {
        byte result = NumberConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] toByte({0}) → {1}")
    @MethodSource("overflowNegative")
    void toByte_OverflowNegative(Object from, byte expected) {
        byte result = NumberConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] toByte({0}) → {1}")
    @MethodSource("zeroAndSign")
    void toByte_ZeroAndSign(Object from, byte expected) {
        byte result = NumberConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] toByte({0}) → {1}")
    @MethodSource("specialFloatingPoint")
    void toByte_SpecialFloatingPoint(Object from, byte expected) {
        byte result = NumberConversions.toByte(from, null);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] toByte({0}) throws {1}")
    @MethodSource("nullAndTypeMismatch")
    void toByte_NullAndTypeMismatch(Object from, Class<? extends Throwable> exception) {
        assertThrows(exception, () -> NumberConversions.toByte(from, null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toByte_NonNullConverter_IsIgnored() {
        // The mock converter is non‑null; the conversion must still succeed.
        byte result = NumberConversions.toByte(Integer.valueOf(42), converter);
        assertEquals((byte) 42, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toByte_CustomNumberSubclass() {
        Number custom = new Number() {

            @Override
            public int intValue() {
                return 55;
            }

            @Override
            public long longValue() {
                return 55L;
            }

            @Override
            public float floatValue() {
                return 55f;
            }

            @Override
            public double doubleValue() {
                return 55d;
            }
        };
        byte result = NumberConversions.toByte(custom, null);
        assertEquals((byte) 55, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toByte_NumberSubclassThrowsException() {
        Number bad = new Number() {

            @Override
            public int intValue() {
                throw new IllegalArgumentException("bad");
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
        };
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toByte(bad, null));
    }
}
