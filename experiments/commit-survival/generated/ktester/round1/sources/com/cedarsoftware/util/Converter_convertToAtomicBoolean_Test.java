package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicBoolean_Test {

    /**
     * Supplies successful conversion scenarios.
     */
//     static Stream<Arguments> successCases() {
//         return Stream.of(// Boolean values
//         Arguments.of(Boolean.TRUE, true, "Boolean.TRUE should map to true"), Arguments.of(Boolean.FALSE, false, "Boolean.FALSE should map to false"), // String variations
//         Arguments.of("TrUe", true, "Mixed‑case string \"TrUe\" should be true"), Arguments.of("false", false, "Lower‑case string \"false\" should be false"), Arguments.of("  true  ", true, "String with surrounding whitespace should be trimmed and true"), Arguments.of("1", true, "Numeric string \"1\" should be interpreted as true"), // Numeric primitives and wrappers
//         Arguments.of(1, true, "Integer 1 should be true"), Arguments.of(0, false, "Integer 0 should be false"), Arguments.of(0.0, false, "Floating‑point zero should be false"), Arguments.of(3.14, true, "Non‑zero double should be true"), Arguments.of(Long.valueOf(123L), true, "Non‑zero Long should be true"), Arguments.of(Long.valueOf(0L), false, "Zero Long should be false"), // Atomic types
//         Arguments.of(new AtomicBoolean(true), true, "Existing AtomicBoolean(true) should return same instance (value true)"), Arguments.of(new AtomicBoolean(false), false, "Existing AtomicBoolean(false) should return same instance (value false)"), Arguments.of(new AtomicInteger(0), false, "AtomicInteger(0) should be false"), Arguments.of(new AtomicInteger(5), true, "AtomicInteger(5) should be true"), Arguments.of(new AtomicLong(0L), false, "AtomicLong(0) should be false"), Arguments.of(new AtomicLong(123L), true, "AtomicLong(123) should be true"), // BigInteger / BigDecimal
//         Arguments.of(new BigInteger("0"), false, "BigInteger zero should be false"), Arguments.of(new BigInteger("42"), true, "BigInteger non‑zero should be true"), Arguments.of(new BigDecimal("0.0"), false, "BigDecimal zero should be false"), Arguments.of(new BigDecimal("2.718"), true, "BigDecimal non‑zero should be true"));
//     }

    /**
     * Supplies inputs that are expected to raise {@code IllegalArgumentException}.
     */
//     static Stream<Arguments> exceptionCases() {
//         return Stream.of(Arguments.of("yes", "Unsupported textual value \"yes\" should cause IllegalArgumentException"), Arguments.of("", "Empty string should cause IllegalArgumentException"), Arguments.of("   ", "String containing only whitespace should cause IllegalArgumentException"), Arguments.of("null", "String literal \"null\" should cause IllegalArgumentException"), Arguments.of(Double.NaN, "Double.NaN should cause IllegalArgumentException"), Arguments.of(Float.NaN, "Float.NaN should cause IllegalArgumentException"), Arguments.of(new Object(), "Unsupported generic Object should cause IllegalArgumentException"), Arguments.of(new int[] { 1, 2 }, "Array type should cause IllegalArgumentException"), Arguments.of(Arrays.asList(true), "Collection (List) should cause IllegalArgumentException"), Arguments.of(DayOfWeek.MONDAY, "Enum type should cause IllegalArgumentException"));
//     }

    /**
     * Convert from the passed in instance to an {@link AtomicBoolean}.  If
     * {@code null} is passed in, {@code null} is returned.  Supported source
     * types are:
     * <ul>
     *   <li>{@link AtomicBoolean} – returned unchanged (identity equality)</li>
     *   <li>{@link Boolean}</li>
     *   <li>{@link String} – trimmed, case‑insensitive {@code "true"} /
     *        {@code "false"} or numeric {@code "1"} / {@code "0"}</li>
     *   <li>Any {@link Number} (including {@link AtomicInteger},
     *        {@link AtomicLong}, {@link BigInteger}, {@link BigDecimal}) –
     *        zero is {@code false}, any other value is {@code true}</li>
     * </ul>
     * All other source types result in an {@link IllegalArgumentException}.
     *
     * @param source the object to convert
     * @return an {@link AtomicBoolean} representing the converted value, or
     *         {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source cannot be converted
     */
    public static AtomicBoolean convertToAtomicBoolean(Object source) {
        if (source == null) {
            return null;
        }
        // Identity case – the caller already has an AtomicBoolean
        if (source instanceof AtomicBoolean) {
            return (AtomicBoolean) source;
        }
        // Simple Boolean wrapper
        if (source instanceof Boolean) {
            return new AtomicBoolean((Boolean) source);
        }
        // Strings – trim then interpret
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("Empty string cannot be converted to AtomicBoolean");
            }
            // true / false (case‑insensitive)
            if (s.equalsIgnoreCase("true")) {
                return new AtomicBoolean(true);
            }
            if (s.equalsIgnoreCase("false")) {
                return new AtomicBoolean(false);
            }
            // numeric strings "1" and "0"
            if (s.equals("1")) {
                return new AtomicBoolean(true);
            }
            if (s.equals("0")) {
                return new AtomicBoolean(false);
            }
            // Anything else is unsupported
            throw new IllegalArgumentException("Unsupported textual value \"" + s + "\" for AtomicBoolean conversion");
        }
        // Numbers – include all numeric wrappers and atomic numeric types
        if (source instanceof Number) {
            // Special handling for NaN values
            if (source instanceof Double) {
                double d = ((Double) source).doubleValue();
                if (Double.isNaN(d)) {
                    throw new IllegalArgumentException("NaN cannot be converted to AtomicBoolean");
                }
                return new AtomicBoolean(d != 0.0);
            }
            if (source instanceof Float) {
                float f = ((Float) source).floatValue();
                if (Float.isNaN(f)) {
                    throw new IllegalArgumentException("NaN cannot be converted to AtomicBoolean");
                }
                return new AtomicBoolean(f != 0.0f);
            }
            // BigInteger – compare to zero
            if (source instanceof BigInteger) {
                return new AtomicBoolean(!BigInteger.ZERO.equals(source));
            }
            // BigDecimal – compare to zero
            if (source instanceof BigDecimal) {
                return new AtomicBoolean(((BigDecimal) source).compareTo(BigDecimal.ZERO) != 0);
            }
            // All other Numbers (including AtomicInteger, AtomicLong, Integer,
            // Long, Short, Byte, etc.) – use doubleValue for the zero check
            double d = ((Number) source).doubleValue();
            return new AtomicBoolean(d != 0.0);
        }
        // If we reach here the type is not supported
        throw new IllegalArgumentException("Cannot convert type " + source.getClass().getName() + " to AtomicBoolean");
    }

//     @Test
//     void convertNullReturnsNull() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(null);
//         assertNull(result, "Converting null should return null");
//     }

//     @Test
//     void convertBooleanTrue() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(Boolean.TRUE);
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should be true when source is Boolean.TRUE");
//     }

//     @Test
//     void convertBooleanFalse() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(Boolean.FALSE);
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false when source is Boolean.FALSE");
//     }

//     @Test
//     void convertStringTrue() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean("true");
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should be true when source is the string \"true\"");
//     }

//     @Test
//     void convertStringFalse() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean("false");
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false when source is the string \"false\"");
//     }

//     @Test
//     void convertIntegerOne() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(Integer.valueOf(1));
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should be true when source is integer 1");
//     }

//     @Test
//     void convertIntegerZero() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(Integer.valueOf(0));
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false when source is integer 0");
//     }

//     @Test
//     void convertLongNonZero() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(Long.valueOf(123L));
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should be true for any non‑zero long value");
//     }

//     @Test
//     void convertLongZero() {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(Long.valueOf(0L));
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false for zero long value");
//     }

    /**
     * Covers all conversions that should succeed and return a non‑null
     * {@link AtomicBoolean}. The expected boolean value is asserted via
     * {@link AtomicBoolean#get()}.
     */
//     @ParameterizedTest(name = "{index}: convertToAtomicBoolean({0}) => {1}")
//     @MethodSource("successCases")
//     void convertToAtomicBoolean_success(Object input, Boolean expectedValue, String description) {
//         AtomicBoolean result = Converter.convertToAtomicBoolean(input);
//         assertNotNull(result, description);
//         assertEquals(expectedValue, result.get(), description);
//     }

    /**
     * Ensures that when the source is already an {@link AtomicBoolean},
     * the same instance is returned (identity equality).
     */
//     @Test
//     void convertAtomicBoolean_returnsSameInstance() {
//         AtomicBoolean original = new AtomicBoolean(true);
//         AtomicBoolean result = Converter.convertToAtomicBoolean(original);
//         assertSame(original, result, "Method should return the same AtomicBoolean instance");
//     }

    /**
     * Verifies that unsupported inputs cause an {@link IllegalArgumentException}.
     */
//     @ParameterizedTest(name = "{index}: convertToAtomicBoolean({0}) throws IllegalArgumentException")
//     @MethodSource("exceptionCases")
//     void convertToAtomicBoolean_throws(Object input, String description) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToAtomicBoolean(input), description);
//     }
}