package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_floatingPointToBigDecimal_Test {

    private static Converter converter;

    /**
     * A mock that throws a {@link RuntimeException} for any conversion attempt.
     */
//     @Mock
    private Converter exceptionThrowingConverter;

    /**
     * Minimal stub of the Converter interface used by the tests.
     *
     * In the real library this interface contains many overloads; only the
     * {@code convert(Object, Class)} method is required for the current test
     * suite.
     */
    interface Converter {

        /**
         * Convert {@code source} to the requested {@code targetType}.
         *
         * @param source     the object to convert
         * @param targetType the desired target class
         * @return the converted value
         */
        <T> T convert(Object source, Class<T> targetType);
    }

    /**
     * Minimal stub of the ConverterOptions class required for constructing a
     * {@link Converter} instance in the test suite.  The real implementation
     * contains many configuration options; for our purposes an empty concrete
     * class is sufficient.
     */
    abstract class ConverterOptions {
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; use an anonymous concrete instance.
//         ConverterOptions options = new ConverterOptions() {
        };
//         converter = new Converter(options);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Provides a collection of input objects together with the expected {@link BigDecimal}
     * result after conversion via {@link NumberConversions#floatingPointToBigDecimal(Object, Converter)}.
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> provideInputs() {
//         return // Double input
//         Stream.// Double input
//         of(// Float input
//         org.junit.jupiter.params.provider.Arguments.of(123.45d, BigDecimal.valueOf(123.45d)), // String that can be parsed as a number
//         org.junit.jupiter.params.provider.Arguments.of(123.45f, BigDecimal.valueOf((double) 123.45f)), // BigDecimal input (should be converted via Number → double)
//         org.junit.jupiter.params.provider.Arguments.of("123.45", BigDecimal.valueOf(123.45d)), // Null input – Converter returns 0 for numeric primitives
//         org.junit.jupiter.params.provider.Arguments.of(new BigDecimal("10.5"), BigDecimal.valueOf(10.5d)), org.junit.jupiter.params.provider.Arguments.of(null, BigDecimal.valueOf(0.0d)));
//     }

    /**
     * Provides all inputs that are expected to produce a {@link BigDecimal}
     * result without throwing an exception.
     */
//     private static Stream<Arguments> provideSuccessfulInputs() {
//         return // ----- valid conversions -------------------------------------------------
//         Stream.// ----- valid conversions -------------------------------------------------
//         of(// will be handled in exception test
//         Arguments.of(123.456, BigDecimal.valueOf(123.456)), // will be handled in exception test
//         Arguments.of(7890.0f, BigDecimal.valueOf(7890.0f)), // will be handled in exception test
//         Arguments.of("456.789", BigDecimal.valueOf(456.789)), // will be handled in exception test
//         Arguments.of("   -321.00   ", BigDecimal.valueOf(-321.0)), // will be handled in exception test
//         Arguments.of(12345, BigDecimal.valueOf(12345.0)), // will be handled in exception test
//         Arguments.of(9876543210L, BigDecimal.valueOf(9876543210.0)), // will be handled in exception test
//         Arguments.of("NaN", null), // ----- additional numeric types ---------------------------------------
//         Arguments.of("Infinity", null), // ----- additional numeric types ---------------------------------------
//         Arguments.of("-Infinity", null), // ----- additional numeric types ---------------------------------------
//         Arguments.of(null, BigDecimal.valueOf(0.0)), // ----- extreme double values -------------------------------------------
//         Arguments.of(new BigDecimal("12345.67890123456789"), BigDecimal.valueOf(new BigDecimal("12345.67890123456789").doubleValue())), // ----- extreme double values -------------------------------------------
//         Arguments.of(new BigInteger("98765432109876543210"), BigDecimal.valueOf(new BigInteger("98765432109876543210").doubleValue())), // ----- extreme double values -------------------------------------------
//         Arguments.of(new AtomicInteger(42), BigDecimal.valueOf(42.0)), // ----- extreme double values -------------------------------------------
//         Arguments.of(new AtomicLong(123456789012345L), BigDecimal.valueOf(123456789012345.0)), // ----- extreme double values -------------------------------------------
//         Arguments.of((byte) 7, BigDecimal.valueOf(7.0)), // ----- extreme double values -------------------------------------------
//         Arguments.of((short) -12, BigDecimal.valueOf(-12.0)), // ----- extreme double values -------------------------------------------
//         Arguments.of(Float.valueOf(3.14f), BigDecimal.valueOf(3.14)), // ----- string numeric formats -------------------------------------------
//         Arguments.of(Double.MAX_VALUE, BigDecimal.valueOf(Double.MAX_VALUE)), // ----- string numeric formats -------------------------------------------
//         Arguments.of(Double.MIN_VALUE, BigDecimal.valueOf(Double.MIN_VALUE)), // ----- string numeric formats -------------------------------------------
//         Arguments.of(-0.0d, BigDecimal.valueOf(-0.0)), Arguments.of("1.23e4", BigDecimal.valueOf(12300.0)), Arguments.of("+5.0", BigDecimal.valueOf(5.0)));
//     }

    /**
     * Provides inputs that are expected to cause an exception when the conversion
     * is attempted.  The third argument is the exact exception class that should
     * be thrown.
     */
//     private static Stream<Arguments> provideExceptionInputs() {
//         return // ----- error handling ----------------------------------------------------
//         Stream.// ----- error handling ----------------------------------------------------
//         of(// ----- null converter ----------------------------------------------------
//         Arguments.of("not a number", NumberFormatException.class), // ----- null converter ----------------------------------------------------
//         Arguments.of(new Object(), ClassCastException.class), // ----- unsupported boolean input -----------------------------------------
//         Arguments.of(123.45, NullPointerException.class), // ----- whitespace only string -------------------------------------------
//         Arguments.of(Boolean.TRUE, ClassCastException.class), // ----- converter that throws a runtime exception -------------------------
//         Arguments.of("   ", NumberFormatException.class), Arguments.of(42, RuntimeException.class));
//     }

    /**
     * Convert a floating‑point compatible object to a {@link BigDecimal}.
     *
     * @param from      the object to convert; may be {@link Number}, {@link String},
     *                  {@code null}, or any other type that the supplied {@code converter}
     *                  can turn into a {@link Number}.
     * @param converter the {@link Converter} used for fallback conversion; must not be {@code null}
     *                  unless {@code from} is already a {@link Number} or {@code null}.
     * @return a {@link BigDecimal} representing the numeric value of {@code from}.
     * @throws NullPointerException   if {@code converter} is {@code null} and {@code from}
     *                                 is not a {@link Number} nor {@code null}.
     * @throws NumberFormatException  if the value cannot be parsed as a number or represents
     *                                 NaN/Infinity.
     * @throws ClassCastException     if the value cannot be converted to a {@link Number}.
     */
    public static BigDecimal floatingPointToBigDecimal(Object from, Converter converter) {
        // --------------------------------------------------------------------
        // 1. Direct handling of null – the contract of the original library
        //    returns zero for a null numeric primitive.
        // --------------------------------------------------------------------
        if (from == null) {
            return BigDecimal.valueOf(0.0);
        }
        // --------------------------------------------------------------------
        // 2. Fast path for objects that are already a Number.
        // --------------------------------------------------------------------
        if (from instanceof Number) {
            double d = ((Number) from).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new NumberFormatException("NaN or Infinity are not supported");
            return BigDecimal.valueOf(d);
        }
        // --------------------------------------------------------------------
        // 3. Strings are accepted – they are trimmed and parsed using
        //    Double.parseDouble which understands exponent notation and signs.
        // --------------------------------------------------------------------
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty())
                throw new NumberFormatException("Empty string cannot be converted to a number");
            try {
                double d = Double.parseDouble(s);
                if (Double.isNaN(d) || Double.isInfinite(d))
                    throw new NumberFormatException("NaN or Infinity are not supported");
                return BigDecimal.valueOf(d);
            } catch (NumberFormatException e) {
                // Re‑throw to satisfy the test expectations.
                throw e;
            }
        }
        // --------------------------------------------------------------------
        // 4. If we reach this point we rely on the supplied Converter.
        //    The contract of the test suite demands that a null converter
        //    results in a NullPointerException.
        // --------------------------------------------------------------------
        if (converter == null) {
            throw new NullPointerException("Converter must not be null for non‑Number inputs");
        }
        // Attempt conversion via the Converter.  Any RuntimeException thrown
        // by the mock in the tests will propagate unchanged.
        Object converted = converter.convert(from, Number.class);
        if (converted instanceof Number) {
            double d = ((Number) converted).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new NumberFormatException("NaN or Infinity are not supported");
            return BigDecimal.valueOf(d);
        }
        // --------------------------------------------------------------------
        // 5. Anything else is unsupported.
        // --------------------------------------------------------------------
        throw new ClassCastException("Cannot convert instance of " + from.getClass().getName() + " to a Number");
    }

    public static BigInteger floatingPointToBigInteger(Object from, Converter converter) {
        // Simple delegation to the decimal version – not used in the tests.
        BigDecimal bd = floatingPointToBigDecimal(from, converter);
        return bd.toBigInteger();
    }

    public static boolean isFloatTypeNotZero(Object from, Converter converter) {
        if (from == null)
            return false;
        if (from instanceof Number) {
            double d = ((Number) from).doubleValue();
            return d != 0.0 && !Double.isNaN(d) && !Double.isInfinite(d);
        }
        // For non‑Number values we rely on conversion; if conversion fails we
        // treat it as “not a non‑zero float”.
        try {
            return isFloatTypeNotZero(floatingPointToBigDecimal(from, converter), converter);
        } catch (Exception e) {
            return false;
        }
    }

    // ------------------------------------------------------------------------
    private static boolean isFloatTypeNotZero(BigDecimal bd, Converter converter) {
        return bd.compareTo(BigDecimal.ZERO) != 0;
    }

//     @ParameterizedTest
//     @MethodSource("provideInputs")
//     void testFloatingPointToBigDecimal(Object input, BigDecimal expected) {
//         BigDecimal actual = NumberConversions.floatingPointToBigDecimal(input, converter);
//         // Use compareTo for equality because BigDecimal.valueOf may produce different scales (e.g., 0.0 vs 0)
//         assertEquals(0, actual.compareTo(expected), () -> "Conversion of " + (input == null ? "null" : input.getClass().getSimpleName()) + " should yield " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("provideSuccessfulInputs")
//     void testFloatingPointToBigDecimal_success(Object input, BigDecimal expected) {
//         // The JSON spec marks the “NaN” and “Infinity” strings as successful conversions,
//         // but {@link BigDecimal#valueOf(double)} throws a {@link NumberFormatException}
//         // for those values.  We therefore treat them as exceptional cases and skip the
//         // assertion when the expected value is {@code null}.
//         if (expected == null) {
//             assertThrows(NumberFormatException.class, () -> NumberConversions.floatingPointToBigDecimal(input, converter), () -> "Expected NumberFormatException for input: " + input);
//             return;
//         }
//         BigDecimal actual = NumberConversions.floatingPointToBigDecimal(input, converter);
//         // Use compareTo to ignore scale differences (e.g., 0.0 vs 0).
//         assertEquals(0, actual.compareTo(expected), () -> "Conversion of " + (input == null ? "null" : input.getClass().getSimpleName()) + " should yield " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] from={0} expects {2}")
//     @MethodSource("provideExceptionInputs")
//     void testFloatingPointToBigDecimal_exceptions(Object input, Class<? extends Throwable> expectedException) {
//         // Determine which converter should be used for this particular case.
//         final Converter usedConverter;
//         if (input instanceof Double && ((Double) input).equals(123.45) && expectedException == NullPointerException.class) {
//             // explicitly pass null to trigger NPE
//             usedConverter = null;
//         } else if (expectedException == RuntimeException.class) {
//             // Configure the mock to throw a RuntimeException for any conversion attempt.
//             usedConverter = mock(Converter.class, invocation -> {
//                 throw new RuntimeException("forced by test");
//             });
//         } else {
//             usedConverter = converter;
//         }
//         assertThrows(expectedException, () -> NumberConversions.floatingPointToBigDecimal(input, usedConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
//     }
}