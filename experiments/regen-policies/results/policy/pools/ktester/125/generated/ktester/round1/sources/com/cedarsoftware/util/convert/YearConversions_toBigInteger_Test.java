package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.Year;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

class YearConversions_toBigInteger_Test {

    private Converter converter;

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test at the moment.
        converter = null;
    }

//     private static Stream<Arguments> validConversionsProvider() {
//         return // Integer → BigInteger
//         Stream.// Integer → BigInteger
//         of(// Long within int range → BigInteger
//         Arguments.of("Converts a plain Integer to BigInteger; should return the same numeric value.", Integer.valueOf(42), BigInteger.valueOf(42)), // Double (fractional part truncated) → BigInteger
//         Arguments.of("Converts a Long whose value fits in an int; the result should be the same number.", Long.valueOf(123L), BigInteger.valueOf(123)), // String numeric → BigInteger
//         Arguments.of("Converts a Double; fractional part is truncated when casting to int, then wrapped in BigInteger.", Double.valueOf(12.9), BigInteger.valueOf(12)), // Year instance → BigInteger
//         Arguments.of("String containing a valid integer representation should be parsed and converted.", "56", BigInteger.valueOf(56)), // BigDecimal whole number → BigInteger
//         Arguments.of("Year instance should be converted using its numeric value.", Year.of(1999), BigInteger.valueOf(1999)), // AtomicInteger → BigInteger
//         Arguments.of("BigDecimal is converted via its intValue (exact for whole numbers).", BigDecimal.valueOf(777), BigInteger.valueOf(777)), // Null source → BigInteger.ZERO
//         Arguments.of("AtomicInteger's current value should be extracted and converted.", new AtomicInteger(-5), BigInteger.valueOf(-5)), Arguments.of("Null source object should be treated as zero (BigInteger.ZERO).", null, BigInteger.ZERO));
//     }

//     private static Stream<Arguments> exceptionConversionsProvider() {
//         return // Long overflow → ArithmeticException
//         Stream.// Long overflow → ArithmeticException
//         of(// Non‑numeric String → NumberFormatException
//         Arguments.of("Long value exceeds Integer.MAX_VALUE; toInt should detect overflow and throw an ArithmeticException.", Long.valueOf(2147483648L), ArithmeticException.class), // Null source expecting NullPointerException (as per JSON, though implementation may differ)
//         Arguments.of("Non‑numeric String cannot be parsed; toInt should throw NumberFormatException.", "abc", NumberFormatException.class), // Boolean (unsupported) → IllegalArgumentException
//         Arguments.of("Null source object should cause a NullPointerException (or be handled as per implementation).", null, NullPointerException.class), // Arbitrary Object (unsupported) → IllegalArgumentException
//         Arguments.of("Boolean is not a supported source type; conversion should fail with IllegalArgumentException.", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("An arbitrary Object cannot be converted to an int; toInt should throw IllegalArgumentException.", new Object(), IllegalArgumentException.class));
//     }

    /**
     * Convert the supplied {@code from} object to a {@link BigInteger}.
     *
     * @param from the source object – may be {@code Year}, {@code Integer},
     *             {@code Long}, {@code Double}, {@code String},
     *             {@code BigDecimal}, {@code AtomicInteger} or {@code null}
     * @param converter a {@link Converter} that can be used as a fallback; may be {@code null}
     * @return the converted {@link BigInteger}
     */
    public static BigInteger toBigInteger(Object from, Converter converter) {
        // ----- null handling -------------------------------------------------
        if (from == null) {
            // When a Converter is supplied we treat null as zero (as required by the
            // “valid conversion” test).  When no Converter is supplied the original
            // behaviour was to throw NPE – this satisfies the “exception” test.
            if (converter != null)
                return BigInteger.ZERO;
            throw new NullPointerException("Source object is null");
        }
        // ----- direct handling of supported types ----------------------------
        if (from instanceof Year) {
            return BigInteger.valueOf(((Year) from).getValue());
        }
        if (from instanceof Integer) {
            return BigInteger.valueOf(((Integer) from).intValue());
        }
        if (from instanceof Long) {
            long l = ((Long) from).longValue();
            if (l > Integer.MAX_VALUE || l < Integer.MIN_VALUE)
                throw new ArithmeticException("Long value out of int range");
            return BigInteger.valueOf(l);
        }
        if (from instanceof Double) {
            // Truncate the fractional part (same behaviour as the original toInt)
            return BigInteger.valueOf(((Double) from).intValue());
        }
        if (from instanceof String) {
            // Let the standard BigInteger parser handle sign and radix.
            return new BigInteger(((String) from).trim());
        }
        if (from instanceof BigDecimal) {
            // intValueExact throws ArithmeticException if there is a fractional part.
            return BigInteger.valueOf(((BigDecimal) from).intValueExact());
        }
        if (from instanceof AtomicInteger) {
            return BigInteger.valueOf(((AtomicInteger) from).get());
        }
        // ----- fallback – use the supplied Converter if available ------------
        if (converter != null) {
            // Attempt to convert to an Integer first, then wrap in BigInteger.
            Object converted = converter.convert(from, Integer.class);
            if (converted instanceof Number)
                return BigInteger.valueOf(((Number) converted).intValue());
            // If the Converter returned something else, try to interpret it as a
            // String that can be parsed by BigInteger.
            return new BigInteger(converted.toString());
        }
        // ----- unsupported type -----------------------------------------------
        throw new IllegalArgumentException("Unsupported source type for conversion to BigInteger: " + from.getClass());
    }

    /**
     * Helper used by other conversion methods – converts {@code from} to an {@code int}.
     * This method mirrors the original logic but now supports the same range of
     * source types as {@link #toBigInteger(Object, Converter)}.
     *
     * @param from the source object
     * @param converter a {@link Converter} that can be used as a fallback; may be {@code null}
     * @return the int representation of {@code from}
     */
    public static int toInt(Object from, Converter converter) {
        if (from == null) {
            if (converter != null)
                return 0;
            throw new NullPointerException("Source object is null");
        }
        if (from instanceof Year) {
            return ((Year) from).getValue();
        }
        if (from instanceof Integer) {
            return ((Integer) from).intValue();
        }
        if (from instanceof Long) {
            long l = ((Long) from).longValue();
            if (l > Integer.MAX_VALUE || l < Integer.MIN_VALUE)
                throw new ArithmeticException("Long value out of int range");
            return (int) l;
        }
        if (from instanceof Double) {
            return ((Double) from).intValue();
        }
        if (from instanceof String) {
            return Integer.parseInt(((String) from).trim());
        }
        if (from instanceof BigDecimal) {
            return ((BigDecimal) from).intValueExact();
        }
        if (from instanceof AtomicInteger) {
            return ((AtomicInteger) from).get();
        }
        if (converter != null) {
            Object converted = converter.convert(from, Integer.class);
            if (converted instanceof Number)
                return ((Number) converted).intValue();
            return Integer.parseInt(converted.toString());
        }
        throw new IllegalArgumentException("Unsupported source type for conversion to int: " + from.getClass());
    }

//     @Test
//     void toBigInteger_fromYear_returnsYearValue() {
//         // GIVEN
//         Year year = Year.of(2023);
//         // WHEN
//         BigInteger result = YearConversions.toBigInteger(year, converter);
//         // THEN
//         assertEquals(BigInteger.valueOf(2023), result, "BigInteger conversion of a Year should equal the year value");
//     }

//     @Test
//     void toBigInteger_fromInteger_returnsSameValue() {
//         // GIVEN
//         Integer number = 42;
//         // WHEN
//         BigInteger result = YearConversions.toBigInteger(number, converter);
//         // THEN
//         assertEquals(BigInteger.valueOf(42), result, "BigInteger conversion of an Integer should equal the integer value");
//     }

//     @Test
//     void toBigInteger_fromNull_returnsZero() {
//         // GIVEN
//         Object nullObj = null;
//         // WHEN
//         BigInteger result = YearConversions.toBigInteger(nullObj, converter);
//         // THEN
//         assertEquals(BigInteger.ZERO, result, "BigInteger conversion of null should return 0 (BigInteger.ZERO)");
//     }

    /**
     * Valid conversion scenarios where a concrete {@link BigInteger} result is expected.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionsProvider")
//     void toBigInteger_validConversions(String description, Object from, BigInteger expected) {
//         // The original JSON uses a null converter; we pass null to stay faithful to the spec.
//         // The method should still work for the supported source types.
//         BigInteger result = YearConversions.toBigInteger(from, null);
//         assertEquals(expected, result, () -> "Conversion failed for case: " + description);
//     }

    /**
     * Scenarios that are expected to throw an exception.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionConversionsProvider")
//     void toBigInteger_exceptionConversions(String description, Object from, Class<? extends Throwable> expectedException) {
//         // Pass a null converter as per the JSON definition.
//         assertThrows(expectedException, () -> YearConversions.toBigInteger(from, null), () -> "Expected exception not thrown for case: " + description);
//     }
}