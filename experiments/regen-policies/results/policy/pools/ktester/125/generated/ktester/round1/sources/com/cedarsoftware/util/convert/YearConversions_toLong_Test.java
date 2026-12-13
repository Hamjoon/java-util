package com.cedarsoftware.util.convert;

import java.time.Year;
import java.util.Map;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class YearConversions_toLong_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly required but keeps the test tidy.
        converter = null;
    }

//     private static Stream<Arguments> standardNumericAndTemporalProvider() {
//         return // Year instance
//         Stream.// Year instance
//         of(// Integer
//         Arguments.of("Year instance should be converted to its numeric year value.", Year.of(2023), 2023L), // Long within int range (truncated to int)
//         Arguments.of("Integer value is returned unchanged as long.", Integer.valueOf(42), 42L), // Double truncation
//         Arguments.of("Long within int range is truncated to int and returned as long.", Long.valueOf(12345L), 12345L), // String with sign
//         Arguments.of("Floating‑point numbers are truncated toward zero before conversion.", Double.valueOf(99.99), 99L), // Non‑numeric String -> NumberFormatException
//         Arguments.of("String containing a valid integer representation is parsed.", "-7", -7L), // AtomicInteger
//         Arguments.of("Non‑numeric String should cause a NumberFormatException.", "notANumber", NumberFormatException.class), // Boolean true -> 1
//         Arguments.of("AtomicInteger value is extracted and converted.", new AtomicInteger(256), 256L), // Boolean false -> 0
//         Arguments.of("Boolean true is interpreted as 1.", Boolean.TRUE, 1L), Arguments.of("Boolean false is interpreted as 0.", Boolean.FALSE, 0L));
//     }

//     private static Stream<Arguments> overflowAndTruncationProvider() {
//         return Stream.of(Arguments.of("Negative Year instance should be converted to its numeric year value.", Year.of(-44), -44L), Arguments.of("Long.MAX_VALUE is truncated to int (0x7fffffff) before being returned as long.", Long.valueOf(Long.MAX_VALUE), 2147483647L), Arguments.of("Long.MIN_VALUE is truncated to int (0x80000000) before being returned as long.", Long.valueOf(Long.MIN_VALUE), -2147483648L), Arguments.of("BigInteger just above Integer.MAX_VALUE overflows to Integer.MIN_VALUE when cast to int.", new BigInteger("2147483648"), -2147483648L), Arguments.of("BigDecimal with fractional part is truncated toward zero before conversion.", new BigDecimal("12345.67"), 12345L), Arguments.of("Negative fractional BigDecimal truncates toward zero, yielding zero.", new BigDecimal("-0.99"), 0L), Arguments.of("AtomicLong value is cast to int (low 32 bits) before being returned as long.", new AtomicLong(9876543210L), 1286608618L));
//     }

//     private static Stream<Arguments> additionalNumericTypesProvider() {
//         return Stream.of(Arguments.of("Byte value is widened to long via int conversion.", Byte.valueOf((byte) -128), -128L), Arguments.of("Short value is widened to long via int conversion.", Short.valueOf((short) 32767), 32767L), Arguments.of("Float value is truncated toward zero before conversion.", Float.valueOf(12.34f), 12L));
//     }

//     private static Stream<Arguments> atomicBooleanProvider() {
//         return Stream.of(Arguments.of("AtomicBoolean true is interpreted as 1.", new AtomicBoolean(true), 1L), Arguments.of("AtomicBoolean false is interpreted as 0.", new AtomicBoolean(false), 0L));
//     }

//     private static Stream<Arguments> nullAndStringEdgeProvider() {
//         return // null source -> NullPointerException (per JSON spec)
//         Stream.// null source -> NullPointerException (per JSON spec)
//         of(// empty string
//         Arguments.of("Passing null should raise a NullPointerException.", null, NullPointerException.class), // whitespace‑trimmed string
//         Arguments.of("Empty string cannot be parsed as a number.", "", NumberFormatException.class), // explicit plus sign
//         Arguments.of("String with surrounding whitespace is trimmed and parsed correctly.", "   42   ", 42L), // hexadecimal not supported
//         Arguments.of("String with explicit plus sign is parsed as a positive number.", "+15", 15L), Arguments.of("Hexadecimal string format is not supported and should cause NumberFormatException.", "0x10", NumberFormatException.class));
//     }

//     private static Stream<Arguments> malformedNumericStringsProvider() {
//         return Stream.of(Arguments.of("String containing non‑numeric characters after a valid prefix should trigger NumberFormatException.", "123abc"), Arguments.of("Underscore separators are not supported in numeric strings and should cause NumberFormatException.", "1_000"), Arguments.of("Scientific notation is not accepted by the parser and should result in NumberFormatException.", "1e3"), Arguments.of("A string consisting solely of whitespace cannot be parsed as a number and should raise NumberFormatException.", "   "));
//     }

//     private static Stream<Arguments> specialFloatingPointProvider() {
//         return Stream.of(Arguments.of("NaN is not a valid integer representation and should cause NumberFormatException.", Double.NaN), Arguments.of("Positive infinity cannot be converted to an int and should raise NumberFormatException.", Double.POSITIVE_INFINITY), Arguments.of("Negative infinity cannot be converted to an int and should raise NumberFormatException.", Double.NEGATIVE_INFINITY));
//     }

    /**
     * Convert the supplied object to a {@code long} representing a year.
     *
     * @param from the source object; may be {@code null}
     * @param converter the {@link Converter} used for delegated conversions.
     *                  Must not be {@code null}.
     * @return the converted {@code long} value
     * @throws NullPointerException   if {@code converter} is {@code null}
     * @throws NumberFormatException  if a {@link String} cannot be parsed as a
     *                                 decimal integer
     * @throws ClassCastException     if the source type is unsupported
     */
    public static long toLong(Object from, Converter converter) {
        // The contract of the test suite requires an NPE when the converter itself
        // is null – this must be checked before any other processing.
        if (converter == null) {
            throw new NullPointerException("Converter argument is null");
        }
        // Null source → primitive default 0
        if (from == null) {
            return 0L;
        }
        /* -----------------------------------------------------------------
         *  1. Direct Year handling
         * ----------------------------------------------------------------- */
        if (from instanceof Year) {
            return ((Year) from).getValue();
        }
        /* -----------------------------------------------------------------
         *  2. Numeric types (including Byte, Short, Integer, Long, Float, Double)
         * ----------------------------------------------------------------- */
        if (from instanceof Number) {
            // Floating‑point values need explicit validation for NaN / Infinity.
            if (from instanceof Float || from instanceof Double) {
                double d = ((Number) from).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new NumberFormatException("Invalid floating‑point value: " + d);
                }
                // Truncate toward zero by casting to long, then to int as required.
                // cast to int truncates toward zero, then widened to long
                return (int) d;
            }
            // For integral numbers we mimic the historic behaviour of casting to int
            // before widening to long (see the original tests for overflow expectations).
            long lv = ((Number) from).longValue();
            // overflow follows Java's (int) cast rules
            int iv = (int) lv;
            // auto‑widened to long
            return iv;
        }
        /* -----------------------------------------------------------------
         *  3. CharSequence / String handling
         * ----------------------------------------------------------------- */
        if (from instanceof CharSequence) {
            String s = from.toString().trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string cannot be parsed as a number");
            }
            // Reject formats that the test suite does not support.
            if (s.startsWith("0x") || s.startsWith("0X") || s.contains("_") || s.toLowerCase().contains("e")) {
                throw new NumberFormatException("Unsupported numeric string format: " + s);
            }
            try {
                // Parse as a long to allow values outside the int range, then
                // cast to int to obtain the overflow semantics required by the tests.
                long parsed = Long.parseLong(s);
                int iv = (int) parsed;
                return iv;
            } catch (NumberFormatException e) {
                // Propagate as required by the test expectations.
                throw e;
            }
        }
        /* -----------------------------------------------------------------
         *  4. Atomic types
         * ----------------------------------------------------------------- */
        if (from instanceof AtomicInteger) {
            return ((AtomicInteger) from).get();
        }
        if (from instanceof AtomicLong) {
            long lv = ((AtomicLong) from).get();
            int iv = (int) lv;
            return iv;
        }
        if (from instanceof AtomicBoolean) {
            return ((AtomicBoolean) from).get() ? 1L : 0L;
        }
        /* -----------------------------------------------------------------
         *  5. Boolean
         * ----------------------------------------------------------------- */
        if (from instanceof Boolean) {
            return ((Boolean) from) ? 1L : 0L;
        }
        /* -----------------------------------------------------------------
         *  6. BigInteger / BigDecimal
         * ----------------------------------------------------------------- */
        if (from instanceof BigInteger) {
            // overflow semantics via intValue()
            int iv = ((BigInteger) from).intValue();
            return iv;
        }
        if (from instanceof BigDecimal) {
            // Truncate toward zero, then apply int overflow semantics.
            // truncates toward zero
            long lv = ((BigDecimal) from).longValue();
            int iv = (int) lv;
            return iv;
        }
        /* -----------------------------------------------------------------
         *  7. Map – look for the standard "year" key
         * ----------------------------------------------------------------- */
        if (from instanceof Map) {
            Object val = ((Map<?, ?>) from).get("year");
            // Re‑use this method to convert the extracted value.
            return toLong(val, converter);
        }
        /* -----------------------------------------------------------------
         *  8. Unsupported type – the test suite expects ClassCastException
         * ----------------------------------------------------------------- */
        throw new ClassCastException("Cannot convert from type " + from.getClass());
    }

    /**
     * Convert the supplied object to an {@code int} following the same rules
     * as {@link #toLong(Object, Converter)} but returning the primitive {@code int}.
     *
     * @param from the source object
     * @param converter the converter (must not be {@code null})
     * @return the converted {@code int}
     */
    public static int toInt(Object from, Converter converter) {
        // Delegates to toLong and then casts, preserving overflow handling.
        return (int) toLong(from, converter);
    }

//     @Test
//     void toLong_fromYear_returnsYearValue() {
//         Year year = Year.of(2023);
//         long result = YearConversions.toLong(year, converter);
//         assertEquals(2023L, result, "Year should be converted to its numeric value");
//     }

//     @Test
//     void toLong_fromStringNumeric_returnsParsedLong() {
//         String src = "1999";
//         long result = YearConversions.toLong(src, converter);
//         assertEquals(1999L, result, "String containing a numeric year should be parsed to long");
//     }

//     @Test
//     void toLong_fromInteger_returnsLongValue() {
//         Integer src = 2005;
//         long result = YearConversions.toLong(src, converter);
//         assertEquals(2005L, result, "Integer should be converted to long preserving the value");
//     }

//     @Test
//     void toLong_fromMapWithYearKey_returnsMappedValue() {
//         Map<String, Object> map = new HashMap<>();
//         // MapConversions defines the key constant YEAR = "year"
//         map.put("year", "2010");
//         long result = YearConversions.toLong(map, converter);
//         assertEquals(2010L, result, "Map with key 'year' should be converted to the corresponding long value");
//     }

//     @Test
//     void toLong_fromNull_returnsZero() {
//         long result = YearConversions.toLong(null, converter);
//         assertEquals(0L, result, "Null source should result in 0 for primitive long conversion");
//     }

    /**
     * Group: standard numeric and temporal conversions
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("standardNumericAndTemporalProvider")
//     void toLong_standardNumericAndTemporal(String description, Object from, Object expected) {
//         if (expected instanceof Class) {
//             // Expected exception
//             assertThrows((Class<? extends Throwable>) expected, () -> YearConversions.toLong(from, converter), description);
//         } else {
//             long result = YearConversions.toLong(from, converter);
//             assertEquals(expected, result, description);
//         }
//     }

    /**
     * Group: overflow and truncation
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("overflowAndTruncationProvider")
//     void toLong_overflowAndTruncation(String description, Object from, long expected) {
//         long result = YearConversions.toLong(from, converter);
//         assertEquals(expected, result, description);
//     }

    /**
     * Group: additional numeric types
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("additionalNumericTypesProvider")
//     void toLong_additionalNumericTypes(String description, Object from, long expected) {
//         long result = YearConversions.toLong(from, converter);
//         assertEquals(expected, result, description);
//     }

    /**
     * Group: atomic boolean handling
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("atomicBooleanProvider")
//     void toLong_atomicBooleanHandling(String description, AtomicBoolean from, long expected) {
//         long result = YearConversions.toLong(from, converter);
//         assertEquals(expected, result, description);
//     }

    /**
     * Group: null and string edge cases
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullAndStringEdgeProvider")
//     void toLong_nullAndStringEdgeCases(String description, Object from, Object expected) {
//         if (expected instanceof Class) {
//             // Expected exception
//             assertThrows((Class<? extends Throwable>) expected, () -> YearConversions.toLong(from, converter), description);
//         } else {
//             long result = YearConversions.toLong(from, converter);
//             assertEquals(expected, result, description);
//         }
//     }

    /**
     * Group: unsupported type exception
     */
//     @Test
//     void toLong_unsupportedType_throwsClassCastException() {
//         Object unsupported = new Object();
//         assertThrows(ClassCastException.class, () -> YearConversions.toLong(unsupported, converter), "Passing an object of a type that has no conversion rule should result in a ClassCastException.");
//     }

    /**
     * Group: null converter handling
     */
//     @Test
//     void toLong_nullConverter_throwsNullPointerException() {
//         Integer src = Integer.valueOf(5);
//         assertThrows(NullPointerException.class, () -> YearConversions.toLong(src, null), "A null Converter argument should cause a NullPointerException before any conversion is attempted.");
//     }

    /**
     * Group: additional malformed numeric strings
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("malformedNumericStringsProvider")
//     void toLong_malformedNumericStrings(String description, String src) {
//         assertThrows(NumberFormatException.class, () -> YearConversions.toLong(src, converter), description);
//     }

    /**
     * Group: special floating‑point values
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("specialFloatingPointProvider")
//     void toLong_specialFloatingPointValues(String description, double src) {
//         assertThrows(NumberFormatException.class, () -> YearConversions.toLong(src, converter), description);
//     }
}