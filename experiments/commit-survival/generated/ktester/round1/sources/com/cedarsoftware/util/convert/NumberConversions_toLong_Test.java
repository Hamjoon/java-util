package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLong_Test {

    /**
     * A mock {@link Converter} – the implementation of {@code toLong} does not use it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Dummy {@link Converter} implementation used for the one test case
     * that explicitly supplies a non‑null converter.
     */
//     private static class DummyConverter extends Converter {

        // The real {@code Converter} API is not needed for these tests.
        // Implement any abstract members with no‑op behaviour.
//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             // No conversion logic required for the tests that use this dummy.
//             return null;
//         }
    }

    /**
     * Successful conversion scenarios – each entry provides the source
     * object, the converter to use, the expected long result and a
     * description that appears in the test name.
     */
    static Stream<Arguments> provideValidConversions() {
        // a dummy converter – the conversion logic under test ignores it
        Converter dummy = Mockito.mock(Converter.class);
        return Stream.of(// ----- Simple primitive wrappers -----
        Arguments.of(42, dummy, 42L, "Integer is a Number; should be cast and longValue() returns the same value."), Arguments.of(1234567890123L, dummy, 1234567890123L, "Long instance; longValue() returns the original long."), Arguments.of(3.14, dummy, 3L, "Double is truncated toward zero when converting to long."), Arguments.of(new BigDecimal("9876.543"), dummy, 9876L, "BigDecimal is cast to Number; longValue() truncates fractional part."), Arguments.of((short) 7, dummy, 7L, "Short value is treated as Number; returns correct long."), Arguments.of((byte) -5, dummy, -5L, "Byte value correctly converted to long, preserving sign."), // ----- Special numeric types -----
        Arguments.of(Byte.valueOf((byte) 10), dummy, 10L, "Byte object should be cast to Number and its longValue() yields the same numeric value."), Arguments.of(Short.valueOf((short) 20), dummy, 20L, "Short object is a Number; longValue() returns the short's value as a long."), Arguments.of(5.99f, dummy, 5L, "Float is truncated toward zero when converting to long."), Arguments.of(new BigInteger("1234567890123456789"), dummy, 1234567890123456789L, "BigInteger within the long range returns its exact value."), Arguments.of(new BigInteger("9223372036854775808"), dummy, Long.MIN_VALUE, "BigInteger exceeding Long.MAX_VALUE wraps; longValue() returns low‑order 64 bits."), Arguments.of(new AtomicLong(42L), dummy, 42L, "AtomicLong implements Number; its longValue() yields the stored long."), Arguments.of(new AtomicInteger(100), dummy, 100L, "AtomicInteger is a Number; conversion yields its int value as long."), // ----- Edge‑case floating point values -----
        Arguments.of(Float.NaN, dummy, 0L, "Casting Float.NaN to long yields 0."), Arguments.of(Float.POSITIVE_INFINITY, dummy, Long.MAX_VALUE, "Casting Float.POSITIVE_INFINITY to long yields Long.MAX_VALUE."), Arguments.of(Float.NEGATIVE_INFINITY, dummy, Long.MIN_VALUE, "Casting Float.NEGATIVE_INFINITY to long yields Long.MIN_VALUE."), // ----- Converter supplied explicitly (should be ignored) -----
        Arguments.of(Double.valueOf(123.456), dummy, 123L, "A non‑null Converter is ignored; Double is truncated to 123."));
    }

    /**
     * Scenarios that are expected to throw an exception.
     */
    static Stream<Arguments> provideExceptionScenarios() {
        Converter dummy = Mockito.mock(Converter.class);
        return Stream.of(Arguments.of(null, dummy, NullPointerException.class, "Null input causes a NullPointerException when .longValue() is invoked."), Arguments.of("not a number", dummy, ClassCastException.class, "Non‑Number object cannot be cast to Number; a ClassCastException is thrown."));
    }

    @Test
    void toLong_returnsSameValueForLong() {
        Long input = 123L;
        long result = NumberConversions.toLong(input, mockConverter);
        assertEquals(123L, result, "Long value should be returned unchanged");
    }

    @Test
    void toLong_convertsIntegerCorrectly() {
        Integer input = 42;
        long result = NumberConversions.toLong(input, mockConverter);
        assertEquals(42L, result, "Integer should be widened to long");
    }

    @Test
    void toLong_truncatesDoubleFraction() {
        Double input = 12.987;
        long result = NumberConversions.toLong(input, mockConverter);
        assertEquals(12L, result, "Double fraction should be truncated (floor toward zero)");
    }

    @Test
    void toLong_handlesBigInteger() {
        BigInteger input = new BigInteger("9876543210123456789");
        long result = NumberConversions.toLong(input, mockConverter);
        assertEquals(input.longValue(), result, "BigInteger should be converted via longValue()");
    }

    @Test
    void toLong_throwsClassCastExceptionWhenNotNumber() {
        Object notANumber = "not a number";
        assertThrows(ClassCastException.class, () -> NumberConversions.toLong(notANumber, mockConverter), "A non‑Number object should cause ClassCastException");
    }

    @Test
    void toLong_throwsNullPointerExceptionWhenFromIsNull() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toLong(null, mockConverter), "Passing null as the source should result in NPE");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideValidConversions")
    void toLong_validConversions(Object from, Converter converter, long expected, String description) {
        long result = NumberConversions.toLong(from, converter);
        assertEquals(expected, result, () -> "Conversion failed for input [" + from + "]: expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideExceptionScenarios")
    void toLong_exceptionScenarios(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toLong(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input [" + from + "]");
    }
}