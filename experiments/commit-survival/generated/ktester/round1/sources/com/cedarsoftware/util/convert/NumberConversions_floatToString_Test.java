package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_floatToString_Test {

    /**
     * The Converter dependency required by the method under test.
     */
    @Mock
    private Converter // a mock is sufficient – the method does not use it
    converter;

    /**
     * Minimal dummy implementation of {@link Converter}. The real
     * {@code Converter} class is not required for these tests
     * because {@code floatToString} never invokes it.
     */
//     private static class DummyConverter extends Converter {
        // No behaviour needed.
    }

    /**
     * Custom class extending {@link Number} but not {@link Float},
     * used to verify that a {@link ClassCastException} is thrown.
     */
    private static class MyNumber extends Number {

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
            return 0.0f;
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    /**
     * Another dummy {@link Number} implementation that is not a {@link Float}.
     */
    private static class DummyNumber extends Number {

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
            return 0.0f;
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    /**
     * Provides a stream of successful conversion cases.
     * Each case supplies the input object, the (possibly null) converter,
     * and the expected string result.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        // The method under test never uses the Converter, so we can safely pass null.
        return Stream.of(// Zero values (positive and negative)
        arguments(0.0f, null, "0"), arguments(Float.valueOf(0.0f), null, "0"), arguments(-0.0f, null, "0"), arguments(Float.valueOf(-0.0f), null, "0"), // Regular non‑zero floats
        arguments(5.5f, null, "5.5"), arguments(-3.14f, null, "-3.14"), arguments(2.0f, null, "2.0"), arguments(Float.valueOf(2.0f), null, "2.0"), arguments(7.7f, null, "7.7"), // Special floating‑point values
        arguments(Float.NaN, null, "NaN"), arguments(Float.POSITIVE_INFINITY, null, "Infinity"), arguments(Float.NEGATIVE_INFINITY, null, "-Infinity"), // Extreme values
        arguments(Float.MAX_VALUE, null, Float.toString(Float.MAX_VALUE)), arguments(Float.MIN_VALUE, null, Float.toString(Float.MIN_VALUE)), arguments(Float.MIN_NORMAL, null, Float.toString(Float.MIN_NORMAL)), // Autoboxed via valueOf
        arguments(Float.valueOf(9.9f), null, "9.9"));
    }

    /**
     * Provides inputs that should cause a {@link ClassCastException}
     * because they cannot be unboxed to {@code float}.
     */
    private static Stream<Arguments> classCastExceptionProvider() {
        return Stream.of(arguments(Integer.valueOf(10)), arguments("string"), arguments(Double.valueOf(1.23)), arguments(Long.valueOf(10L)), arguments(new java.math.BigDecimal("3.14")), arguments(new java.math.BigInteger("42")), arguments(new MyNumber()), arguments(new DummyNumber()));
    }

    @Test
    void floatZeroShouldReturnStringZero() {
        // GIVEN
        Float zero = 0.0f;
        // WHEN
        String result = NumberConversions.floatToString(zero, converter);
        // THEN
        assertEquals("0", result, "When the float value is exactly 0.0F the method must return the literal \"0\"");
    }

    @Test
    void nonZeroFloatShouldReturnObjectToString() {
        // GIVEN
        Float value = 12.34f;
        // the method delegates to Object.toString()
        String expected = value.toString();
        // WHEN
        String result = NumberConversions.floatToString(value, converter);
        // THEN
        assertEquals(expected, result, "For any non‑zero float the method should return the result of from.toString()");
    }

    @Test
    void nullArgumentShouldThrowNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> NumberConversions.floatToString(nullObj, converter), "Passing null as the 'from' argument must result in a NullPointerException due to unboxing");
    }

    @Test
    void nonFloatObjectShouldThrowClassCastException() {
        // GIVEN
        Object notAFloat = "not a float";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> NumberConversions.floatToString(notAFloat, converter), "If the supplied object cannot be cast to float, a ClassCastException is expected");
    }

    @ParameterizedTest(name = "[{index}] floatToString({0}) => \"{2}\"")
    @MethodSource("successfulConversionProvider")
    void floatToStringReturnsExpectedString(Object from, Converter conv, String expected) {
        // GIVEN
        Converter usedConverter = conv;
        // WHEN
        String result = NumberConversions.floatToString(from, usedConverter);
        // THEN
        assertEquals(expected, result, () -> "Expected floatToString to return \"" + expected + "\" for input " + from);
    }

    @ParameterizedTest(name = "[{index}] floatToString({0}) throws ClassCastException")
    @MethodSource("classCastExceptionProvider")
    void floatToStringThrowsClassCastException(Object from) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> NumberConversions.floatToString(from, converter), () -> "Expected ClassCastException for input of type " + (from == null ? "null" : from.getClass()));
    }

    @Test
    void floatToStringNullInputThrowsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> NumberConversions.floatToString(nullObj, converter), "Passing null as the 'from' argument must result in a NullPointerException due to unboxing");
    }
}