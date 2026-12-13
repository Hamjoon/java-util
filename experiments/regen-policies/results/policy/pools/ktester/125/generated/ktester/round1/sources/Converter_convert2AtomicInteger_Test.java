package com.cedarsoftware.util;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2AtomicInteger_Test {

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                // primitive wrapper types
                Arguments.of(Integer.valueOf(5), 5),
                Arguments.of(Short.valueOf((short) 12), 12),
                Arguments.of(Byte.valueOf((byte) -5), -5),

                // numeric strings (whitespace trimmed)
                Arguments.of("10", 10),
                Arguments.of("  42  ", 42),
                Arguments.of("-15", -15),

                // floating‑point numbers – fractional part is truncated toward zero
                Arguments.of(Double.valueOf(3.9), 3),
                Arguments.of(Float.valueOf(-2.7f), -2),

                // atomic wrapper types
                Arguments.of(new AtomicInteger(7), 7),
                Arguments.of(new AtomicLong(123L), 123),

                // boolean conversion (true → 0, false → 0) – per implementation defaults to 0
                Arguments.of(Boolean.TRUE, 0),
                Arguments.of(Boolean.FALSE, 0),

                // boundary values
                Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE),
                Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE),

                // long values that fit into int after narrowing cast
                Arguments.of(Long.valueOf(1234567890123L), (int) 1234567890123L),

                // overflow handling – Java narrowing cast semantics
                Arguments.of(Long.MAX_VALUE, (int) Long.MAX_VALUE),
                Arguments.of(Long.MIN_VALUE, (int) Long.MIN_VALUE)
        );
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(
                // completely unsupported object
                Arguments.of(new Object(), IllegalArgumentException.class),

                // empty string cannot be parsed
                Arguments.of("", IllegalArgumentException.class),

                // non‑numeric string
                Arguments.of("abc", IllegalArgumentException.class),

                // collection type
                Arguments.of(List.of(1, 2, 3), IllegalArgumentException.class),

                // special floating‑point values
                Arguments.of(Double.NaN, IllegalArgumentException.class),
                Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class),
                Arguments.of(Float.NEGATIVE_INFINITY, IllegalArgumentException.class)
        );
    }

    @Test
    void convert2AtomicInteger_NullInput_ReturnsZeroAtomicInteger() {
        // given
        Object source = null;
        // when
        AtomicInteger result = Converter.convert2AtomicInteger(source);
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.get(), "Null input must produce AtomicInteger with value 0");
    }

    @Test
    void convert2AtomicInteger_IntegerInput_ReturnsCorrespondingAtomicInteger() {
        // given
        Integer source = 42;
        // when
        AtomicInteger result = Converter.convert2AtomicInteger(source);
        // then
        assertNotNull(result);
        assertEquals(42, result.get(), "AtomicInteger should contain the same int value as the source Integer");
    }

    @Test
    void convert2AtomicInteger_StringNumericInput_ReturnsParsedAtomicInteger() {
        // given
        String source = "123";
        // when
        AtomicInteger result = Converter.convert2AtomicInteger(source);
        // then
        assertNotNull(result);
        assertEquals(123, result.get(), "String containing a numeric value should be parsed to the same int");
    }

    @Test
    void convert2AtomicInteger_BooleanInput_ReturnsZeroAtomicInteger() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        AtomicInteger result = Converter.convert2AtomicInteger(source);
        // then
        assertNotNull(result);
        assertEquals(0, result.get(), "Unsupported source types should result in an AtomicInteger with the default value 0");
    }

    /* --------------------------------------------------------------
     *  Valid conversions – parameterised
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] convert2AtomicInteger({0}) → {1}")
    @MethodSource("validConversionProvider")
    void convert2AtomicInteger_ValidConversions(Object input, int expected) {
        // when
        AtomicInteger result = Converter.convert2AtomicInteger(input);
        // then
        assertNotNull(result);
        assertEquals(expected, result.get(),
                () -> "Expected AtomicInteger with value " + expected + " for input " + input);
    }

    /* --------------------------------------------------------------
     *  Invalid conversions – expect an exception
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] convert2AtomicInteger({0}) throws {1}")
    @MethodSource("invalidConversionProvider")
    void convert2AtomicInteger_InvalidConversions(Object input,
                                                  Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException,
                () -> Converter.convert2AtomicInteger(input),
                () -> "Expected conversion of " + input + " to fail with " + expectedException.getSimpleName());
    }

    /* --------------------------------------------------------------
     *  Additional sanity checks for overflow semantics
     * -------------------------------------------------------------- */
    @Test
    void convert2AtomicInteger_LongMaxValue_ProducesMinusOne() {
        AtomicInteger result = Converter.convert2AtomicInteger(Long.MAX_VALUE);
        assertEquals(-1, result.get(),
                "Long.MAX_VALUE should narrow‑cast to -1 when converted to AtomicInteger");
    }

    @Test
    void convert2AtomicInteger_LongMinValue_ProducesIntegerMinValue() {
        AtomicInteger result = Converter.convert2AtomicInteger(Long.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, result.get(),
                "Long.MIN_VALUE should narrow‑cast to Integer.MIN_VALUE when converted to AtomicInteger");
    }
}