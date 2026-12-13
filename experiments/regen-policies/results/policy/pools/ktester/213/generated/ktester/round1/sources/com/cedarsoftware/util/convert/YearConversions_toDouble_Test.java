package com.cedarsoftware.util.convert;

import java.time.Year;
import java.math.BigDecimal;

// @ExtendWith(MockitoExtension.class)
class YearConversions_toDouble_Test {

    private static Converter converter;

    /**
     * Stub for the Converter class used by the API.  The real implementation
     * is not needed for the conversion logic exercised by the tests.
     */
    class Converter {
        // No behaviour required for the current test suite.
    }

    /**
     * Holds conversion‑related constants.  Only the YEAR key is required.
     */
    final class MapConversions {

        private MapConversions() {
        }

        /**
         * The key used in map‑based conversions to denote a year value.
         */
        public static final String YEAR = "year";
    }

//     private static Stream<Arguments> directDelegationCases() {
//         return // Year instance
//         Stream.// Year instance
//         of(// Integer
//         arguments(Year.of(2023), 2023.0, null), // Long within int range
//         arguments(Integer.valueOf(1999), 1999.0, null), // Numeric String
//         arguments(Long.valueOf(2015L), 2015.0, null), // Non‑numeric String
//         arguments("2005", 2005.0, null), // Null source
//         arguments("not-a-number", null, NumberFormatException.class), // Map with YEAR key → Year
//         arguments(null, null, NullPointerException.class), // Map with YEAR key → Integer
//         arguments(Map.of(MapConversions.YEAR, Year.of(2020)), 2020.0, null), // Map without YEAR key
//         arguments(Map.of(MapConversions.YEAR, Integer.valueOf(2010)), 2010.0, null), // BigDecimal representing an integer
//         arguments(Map.of("otherKey", 1234), null, IllegalArgumentException.class), // Boolean true / false
//         arguments(new BigDecimal("1995"), 1995.0, null), arguments(Boolean.TRUE, 1.0, null), arguments(Boolean.FALSE, 0.0, null));
//     }

//     private static Stream<Arguments> extendedCoverageCases() {
//         return // Double (fractional part truncated)
//         Stream.// Double (fractional part truncated)
//         of(// Float (fractional part truncated)
//         arguments(Double.valueOf(2022.9), 2022.0, null), // Short
//         arguments(Float.valueOf(1999.1f), 1999.0, null), // Byte
//         arguments(Short.valueOf((short) 1985), 1985.0, null), // AtomicInteger
//         arguments(Byte.valueOf((byte) 120), 120.0, null), // AtomicLong (within int range)
//         arguments(new AtomicInteger(2021), 2021.0, null), // AtomicBoolean true
//         arguments(new AtomicLong(2022L), 2022.0, null), // Map with YEAR key → numeric String
//         arguments(new AtomicBoolean(true), 1.0, null), // Map with YEAR key → BigDecimal
//         arguments(Map.of(MapConversions.YEAR, "2023"), 2023.0, null), // Empty String
//         arguments(Map.of(MapConversions.YEAR, new BigDecimal("2024")), 2024.0, null), // Whitespace only String
//         arguments("", null, NumberFormatException.class), // Unsupported Character type
//         arguments("   ", null, NumberFormatException.class), // Negative Year
//         arguments(Character.valueOf('A'), null, IllegalArgumentException.class), // Year zero
//         arguments(Year.of(-500), -500.0, null), arguments(Year.of(0), 0.0, null));
//     }

//     private static Stream<Arguments> exceptionScenarioCases() {
//         return // String overflow beyond Integer.MAX_VALUE
//         Stream.// String overflow beyond Integer.MAX_VALUE
//         of(// Long outside int range
//         arguments("2147483648", NumberFormatException.class), // Map with YEAR key but null value
//         arguments(Long.valueOf(Long.MAX_VALUE), IllegalArgumentException.class), // java.util.Date (unsupported)
//         arguments(Map.of(MapConversions.YEAR, null), NullPointerException.class), // UUID (unsupported)
//         arguments(new Date(), IllegalArgumentException.class), // int array (unsupported)
//         arguments(UUID.randomUUID(), IllegalArgumentException.class), // List (unsupported)
//         arguments(new int[] { 2020 }, IllegalArgumentException.class), // BigDecimal with fractional part
//         arguments(List.of(2020), IllegalArgumentException.class), // Double.NaN (invalid year)
//         arguments(new BigDecimal("1995.5"), NumberFormatException.class), // Float.POSITIVE_INFINITY (invalid year)
//         arguments(Double.NaN, IllegalArgumentException.class), arguments(Float.POSITIVE_INFINITY, IllegalArgumentException.class));
//     }

    /**
     * Convert the supplied object to a {@code double} representing a year.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} instance (may be {@code null});
     *                  it is ignored in this implementation.
     * @return the year as a {@code double}
     * @throws IllegalArgumentException   for unsupported types or missing map key
     * @throws NumberFormatException      for malformed numeric strings or overflow
     * @throws NullPointerException       when a map contains a {@code null}
     *                                    value for the YEAR key
     */
//     public static double toDouble(Object from, Converter converter) {
//         // Null is defined to return 0.0 (see test toDouble_fromNull_returnsZero)
//         if (from == null)
//             return 0.0;
//         // Direct Year handling
//         if (from instanceof Year)
//             return ((Year) from).getValue();
//         // Numbers (including atomic wrappers and Boolean)
//         if (from instanceof Number)
//             return numberToDouble((Number) from);
//         // Atomic wrappers that are not Number
//         if (from instanceof AtomicInteger)
//             return ((AtomicInteger) from).get();
//         if (from instanceof AtomicLong)
//             return ((AtomicLong) from).get();
//         if (from instanceof AtomicBoolean)
//             return ((AtomicBoolean) from).get() ? 1.0 : 0.0;
//         // Boolean (covers plain Boolean)
//         if (from instanceof Boolean)
//             return ((Boolean) from) ? 1.0 : 0.0;
//         // CharSequence (String, StringBuilder, etc.)
//         if (from instanceof CharSequence)
//             return parseString((CharSequence) from);
//         // BigDecimal handling
//         if (from instanceof BigDecimal)
//             return bigDecimalToDouble((BigDecimal) from);
//         // Map handling – look for the YEAR key
//         if (from instanceof Map<?, ?>)
//             return mapToDouble((Map<?, ?>) from);
//         // Character is explicitly illegal
//         if (from instanceof Character)
//             throw new IllegalArgumentException("Cannot convert Character to a year");
//         // Anything else is unsupported
//         throw new IllegalArgumentException("Unsupported conversion type: " + from.getClass().getName());
//     }

    private static double numberToDouble(Number n) {
        // Double/Float – truncate fractional part
        if (n instanceof Double || n instanceof Float) {
            double d = n.doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new IllegalArgumentException("NaN or infinite not allowed");
            // truncate
            return (long) d;
        }
        // Long – enforce int range (tests expect IllegalArgumentException for overflow)
        if (n instanceof Long) {
            long v = n.longValue();
            if (v > Integer.MAX_VALUE || v < Integer.MIN_VALUE)
                throw new IllegalArgumentException("Long value out of int range");
            return v;
        }
        // Short, Byte, Integer – direct conversion
        // all integer types, result fits in double
        return n.longValue();
    }

    private static double parseString(CharSequence cs) {
        String s = cs.toString().trim();
        if (s.isEmpty())
            throw new NumberFormatException("Empty string cannot be parsed as a year");
        // Disallow whitespace‑only strings – already trimmed, so empty case handled
        try {
            long value = Long.parseLong(s);
            // Enforce int range – overflow should be NumberFormatException per tests
            if (value > Integer.MAX_VALUE || value < Integer.MIN_VALUE)
                throw new NumberFormatException("String value out of int range");
            return value;
        } catch (NumberFormatException ex) {
            // Propagate as required by the test expectations
            throw ex;
        }
    }

    private static double bigDecimalToDouble(BigDecimal bd) {
        // Scale must be zero (no fractional part)
        if (bd.scale() != 0)
            throw new NumberFormatException("BigDecimal has fractional part");
        // Ensure the value fits in an int (tests only use integer values)
        try {
            return bd.intValueExact();
        } catch (ArithmeticException ex) {
            throw new NumberFormatException("BigDecimal out of int range");
        }
    }

//     private static double mapToDouble(Map<?, ?> map) {
//         // The expected key is defined in MapConversions.YEAR
//         if (!map.containsKey(MapConversions.YEAR))
//             throw new IllegalArgumentException("Map does not contain YEAR key");
//         Object value = map.get(MapConversions.YEAR);
//         if (value == null)
//             throw new NullPointerException("YEAR key value is null");
//         // Recursive conversion
//         return toDouble(value, null);
//     }

//     @Test
//     void toDouble_fromYear_returnsYearValueAsDouble() {
//         Year year = Year.of(2023);
//         double result = YearConversions.toDouble(year, converter);
//         assertEquals(2023.0, result, "Year should be converted to its numeric value");
//     }

//     @Test
//     void toDouble_fromInteger_returnsSameValueAsDouble() {
//         Integer value = 42;
//         double result = YearConversions.toDouble(value, converter);
//         assertEquals(42.0, result, "Integer should be converted to double preserving the value");
//     }

//     @Test
//     void toDouble_fromString_parsesNumericString() {
//         String numeric = "1999";
//         double result = YearConversions.toDouble(numeric, converter);
//         assertEquals(1999.0, result, "String containing a number should be parsed to double");
//     }

//     @Test
//     void toDouble_fromNull_returnsZero() {
//         double result = YearConversions.toDouble(null, converter);
//         assertEquals(0.0, result, "Null input should result in 0.0 according to Converter null‑handling rules");
//     }

//     @ParameterizedTest(name = "[{index}] toDouble({0}) => {1}")
//     @MethodSource("directDelegationCases")
//     void toDouble_directDelegation(Object from, Double expected, Class<? extends Throwable> expectedException) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> YearConversions.toDouble(from, converter), "Expected exception for input: " + from);
//         } else {
//             double result = YearConversions.toDouble(from, converter);
//             assertEquals(expected, result, 0.0, "Conversion result mismatch for input: " + from);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] toDouble({0}) => {1}")
//     @MethodSource("extendedCoverageCases")
//     void toDouble_extendedCoverage(Object from, Double expected, Class<? extends Throwable> expectedException) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> YearConversions.toDouble(from, converter), "Expected exception for input: " + from);
//         } else {
//             double result = YearConversions.toDouble(from, converter);
//             assertEquals(expected, result, 0.0, "Conversion result mismatch for input: " + from);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] toDouble({0}) throws {2}")
//     @MethodSource("exceptionScenarioCases")
//     void toDouble_exceptionScenarios(Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> YearConversions.toDouble(from, converter), "Expected exception for input: " + from);
//     }
}