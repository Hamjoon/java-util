package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_floatingPointToBigDecimal_Test {

    private static Converter converter;

    /**
     * A mock that throws a {@link RuntimeException} for any conversion attempt.
     */
    @Mock
    private Converter exceptionThrowingConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; use an anonymous concrete instance.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Provides a collection of input objects together with the expected {@link BigDecimal}
     * result after conversion via {@link NumberConversions#floatingPointToBigDecimal(Object, Converter)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideInputs() {
        return Stream.of(// Double input
        org.junit.jupiter.params.provider.Arguments.of(123.45d, BigDecimal.valueOf(123.45d)), // Float input
        org.junit.jupiter.params.provider.Arguments.of(123.45f, BigDecimal.valueOf((double) 123.45f)), // String that can be parsed as a number
        org.junit.jupiter.params.provider.Arguments.of("123.45", BigDecimal.valueOf(123.45d)), // BigDecimal input (should be converted via Number → double)
        org.junit.jupiter.params.provider.Arguments.of(new BigDecimal("10.5"), BigDecimal.valueOf(10.5d)), // Null input – Converter returns 0 for numeric primitives
        org.junit.jupiter.params.provider.Arguments.of(null, BigDecimal.valueOf(0.0d)));
    }

    /**
     * Provides all inputs that are expected to produce a {@link BigDecimal}
     * result without throwing an exception.
     */
    private static Stream<Arguments> provideSuccessfulInputs() {
        return Stream.of(// ----- valid conversions -------------------------------------------------
        Arguments.of(123.456, BigDecimal.valueOf(123.456)), Arguments.of(7890.0f, BigDecimal.valueOf(7890.0f)), Arguments.of("456.789", BigDecimal.valueOf(456.789)), Arguments.of("   -321.00   ", BigDecimal.valueOf(-321.0)), Arguments.of(12345, BigDecimal.valueOf(12345.0)), Arguments.of(9876543210L, BigDecimal.valueOf(9876543210.0)), // will be handled in exception test
        Arguments.of("NaN", null), // will be handled in exception test
        Arguments.of("Infinity", null), Arguments.of("-Infinity", null), Arguments.of(null, BigDecimal.valueOf(0.0)), // ----- additional numeric types ---------------------------------------
        Arguments.of(new BigDecimal("12345.67890123456789"), BigDecimal.valueOf(new BigDecimal("12345.67890123456789").doubleValue())), Arguments.of(new BigInteger("98765432109876543210"), BigDecimal.valueOf(new BigInteger("98765432109876543210").doubleValue())), Arguments.of(new AtomicInteger(42), BigDecimal.valueOf(42.0)), Arguments.of(new AtomicLong(123456789012345L), BigDecimal.valueOf(123456789012345.0)), Arguments.of((byte) 7, BigDecimal.valueOf(7.0)), Arguments.of((short) -12, BigDecimal.valueOf(-12.0)), Arguments.of(Float.valueOf(3.14f), BigDecimal.valueOf(3.14)), // ----- extreme double values -------------------------------------------
        Arguments.of(Double.MAX_VALUE, BigDecimal.valueOf(Double.MAX_VALUE)), Arguments.of(Double.MIN_VALUE, BigDecimal.valueOf(Double.MIN_VALUE)), Arguments.of(-0.0d, BigDecimal.valueOf(-0.0)), // ----- string numeric formats -------------------------------------------
        Arguments.of("1.23e4", BigDecimal.valueOf(12300.0)), Arguments.of("+5.0", BigDecimal.valueOf(5.0)));
    }

    /**
     * Provides inputs that are expected to cause an exception when the conversion
     * is attempted.  The third argument is the exact exception class that should
     * be thrown.
     */
    private static Stream<Arguments> provideExceptionInputs() {
        return Stream.of(// ----- error handling ----------------------------------------------------
        Arguments.of("not a number", NumberFormatException.class), Arguments.of(new Object(), ClassCastException.class), // ----- null converter ----------------------------------------------------
        Arguments.of(123.45, NullPointerException.class), // ----- unsupported boolean input -----------------------------------------
        Arguments.of(Boolean.TRUE, ClassCastException.class), // ----- whitespace only string -------------------------------------------
        Arguments.of("   ", NumberFormatException.class), // ----- converter that throws a runtime exception -------------------------
        Arguments.of(42, RuntimeException.class));
    }

    @ParameterizedTest
    @MethodSource("provideInputs")
    void testFloatingPointToBigDecimal(Object input, BigDecimal expected) {
        BigDecimal actual = NumberConversions.floatingPointToBigDecimal(input, converter);
        // Use compareTo for equality because BigDecimal.valueOf may produce different scales (e.g., 0.0 vs 0)
        assertEquals(0, actual.compareTo(expected), () -> "Conversion of " + (input == null ? "null" : input.getClass().getSimpleName()) + " should yield " + expected);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("provideSuccessfulInputs")
    void testFloatingPointToBigDecimal_success(Object input, BigDecimal expected) {
        // The JSON spec marks the “NaN” and “Infinity” strings as successful conversions,
        // but {@link BigDecimal#valueOf(double)} throws a {@link NumberFormatException}
        // for those values.  We therefore treat them as exceptional cases and skip the
        // assertion when the expected value is {@code null}.
        if (expected == null) {
            assertThrows(NumberFormatException.class, () -> NumberConversions.floatingPointToBigDecimal(input, converter), () -> "Expected NumberFormatException for input: " + input);
            return;
        }
        BigDecimal actual = NumberConversions.floatingPointToBigDecimal(input, converter);
        // Use compareTo to ignore scale differences (e.g., 0.0 vs 0).
        assertEquals(0, actual.compareTo(expected), () -> "Conversion of " + (input == null ? "null" : input.getClass().getSimpleName()) + " should yield " + expected);
    }

    @ParameterizedTest(name = "[{index}] from={0} expects {2}")
    @MethodSource("provideExceptionInputs")
    void testFloatingPointToBigDecimal_exceptions(Object input, Class<? extends Throwable> expectedException) {
        // Determine which converter should be used for this particular case.
        final Converter usedConverter;
        if (input instanceof Double && ((Double) input).equals(123.45) && expectedException == NullPointerException.class) {
            // explicitly pass null to trigger NPE
            usedConverter = null;
        } else if (expectedException == RuntimeException.class) {
            // Configure the mock to throw a RuntimeException for any conversion attempt.
            usedConverter = mock(Converter.class, invocation -> {
                throw new RuntimeException("forced by test");
            });
        } else {
            usedConverter = converter;
        }
        assertThrows(expectedException, () -> NumberConversions.floatingPointToBigDecimal(input, usedConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
    }
}
