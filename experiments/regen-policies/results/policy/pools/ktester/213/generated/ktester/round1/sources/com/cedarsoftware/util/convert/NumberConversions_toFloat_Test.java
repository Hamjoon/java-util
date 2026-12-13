package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.Date;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toFloat_Test {

    @Mock
    private Converter // Converter is not used by the method but required by signature
    converter;

    private AutoCloseable mocks;

    /**
     * A {@link Number} subclass whose {@code floatValue()} method deliberately
     * throws an {@link ArithmeticException}.  Used to verify that such
     * exceptions propagate out of {@code NumberConversions.toFloat(...)}.
     */
    private static final class NumberThrowsException extends Number {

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
            throw new ArithmeticException("forced exception from floatValue()");
        }

        @Override
        public double doubleValue() {
            return 0.0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (the @Mock field)
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources
        mocks.close();
    }

    private static Stream<Arguments> validNumberConversions() {
        return Stream.of(// Simple integer types
        arguments(Integer.valueOf(42), 42.0f), arguments(Short.valueOf((short) 7), 7.0f), arguments(Byte.valueOf((byte) -3), -3.0f), // Floating point wrappers
        arguments(Double.valueOf(3.14159), 3.14159f), arguments(Float.valueOf(5.5f), 5.5f), // BigDecimal and BigInteger
        arguments(new BigDecimal("123.456"), 123.456f), // rounding to nearest float
        arguments(new BigDecimal("123.45678901234568"), 123.45679f), arguments(new BigDecimal("1.2345678901234567890123456789"), 1.2345679f), arguments(new BigInteger("12345678901234567890"), 1.2345679E19f), // Large long and atomic number types
        arguments(Long.valueOf(1234567890123L), 1.23456792E12f), arguments(new AtomicInteger(7), 7.0f), arguments(new AtomicLong(123456789L), 1.2345679E8f), // Zero and negative values
        arguments(Integer.valueOf(0), 0.0f), arguments(Integer.valueOf(-42), -42.0f), // Extreme float values
        // 3.4028235E38f
        arguments(Float.MAX_VALUE, Float.MAX_VALUE), // 1.4E-45f (subnormal)
        arguments(Float.MIN_VALUE, Float.MIN_VALUE), arguments(Float.NaN, Float.NaN), arguments(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY), arguments(Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY), // Double values that overflow/underflow when cast to float
        // overflow → Infinity
        arguments(Double.MAX_VALUE, Float.POSITIVE_INFINITY), // underflow → 0.0f
        arguments(1e-50d, 0.0f));
    }

    private static Stream<Arguments> invalidInputs() {
        return Stream.of(// Null input
        arguments(null, NullPointerException.class), // Non‑Number objects
        arguments("not a number", ClassCastException.class), arguments(Boolean.TRUE, ClassCastException.class), arguments(new Date(), ClassCastException.class), arguments(new AtomicBoolean(true), ClassCastException.class), // Custom Number that throws from floatValue()
        arguments(new NumberThrowsException(), ArithmeticException.class));
    }

    @Test
    void toFloat_WithInteger_ReturnsFloatValue() {
        // given
        Integer source = 42;
        // when
        float result = NumberConversions.toFloat(source, converter);
        // then
        assertEquals(42.0f, result);
    }

    @Test
    void toFloat_WithDouble_ReturnsFloatValue() {
        // given
        Double source = 3.14159;
        // when
        float result = NumberConversions.toFloat(source, converter);
        // then
        assertEquals(3.14159f, result, 0.00001f);
    }

    @Test
    void toFloat_WithBigDecimal_ReturnsFloatValue() {
        // given
        BigDecimal source = new BigDecimal("123.456");
        // when
        float result = NumberConversions.toFloat(source, converter);
        // then
        // Float conversion may lose precision, so we compare with a small delta
        assertEquals(123.456f, result, 0.001f);
    }

    @Test
    void toFloat_WithNull_ThrowsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> NumberConversions.toFloat(source, converter));
    }

    /* -------------------------------------------------------------
     *  Successful conversions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: toFloat({0}) = {1}")
    @MethodSource("validNumberConversions")
    void toFloat_ValidNumbers_ReturnsExpectedFloat(Object from, float expected) {
        // when
        float result = NumberConversions.toFloat(from, converter);
        // then
        assertEquals(expected, result, 0.0f, () -> "Expected " + expected + " but got " + result + " for input: " + from);
    }

    /* -------------------------------------------------------------
     *  Expected exception scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: toFloat({0}) throws {1}")
    @MethodSource("invalidInputs")
    void toFloat_InvalidInputs_ThrowsException(Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> NumberConversions.toFloat(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }

    /* -------------------------------------------------------------
     *  Additional sanity check: converter argument is ignored
     * ------------------------------------------------------------- */
    @Test
    void toFloat_WithNonNullConverter_IgnoresConverter() {
        // given
        Integer source = 5;
        // (converter is a Mockito mock; we do not set any behaviour because it is not used)
        // when
        float result = NumberConversions.toFloat(source, converter);
        // then
        assertEquals(5.0f, result, 0.0f);
        // Verify that no interaction with the mock occurred
        verifyNoInteractions(converter);
    }
}
