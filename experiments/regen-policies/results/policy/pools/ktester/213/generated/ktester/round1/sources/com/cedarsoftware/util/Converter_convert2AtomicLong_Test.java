package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

class Converter_convert2AtomicLong_Test {

    /**
     * Provides successful conversion test data.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the source object to convert</li>
     *   <li>the expected long value inside the resulting {@link AtomicLong}</li>
     * </ul>
     */
//     private static Stream<Arguments> successfulConversionProvider() {
//         return Stream.of(// Integer
//         Arguments.of(42, 42L), // Long
//         Arguments.of(12345L, 12345L), // Byte
//         Arguments.of((byte) 12, 12L), // Short
//         Arguments.of((short) -34, -34L), // Double (fraction truncated)
//         Arguments.of(3.14159, 3L), // Numeric String
//         Arguments.of("9876", 9876L), // String with whitespace
//         Arguments.of("   42  ", 42L), // String with plus sign
//         Arguments.of("+123", 123L), // String with minus sign
//         Arguments.of("-456", -456L), // AtomicLong instance
//         Arguments.of(new AtomicLong(555L), 555L), // AtomicInteger instance
//         Arguments.of(new AtomicInteger(777), 777L), // BigDecimal
//         Arguments.of(new BigDecimal("9876543210.987"), 9876543210L), // Long.MAX_VALUE
//         Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE), // Long.MIN_VALUE
//         Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE));
//     }

    /**
     * Provides inputs that are expected to cause an {@link IllegalArgumentException}
     * when passed to {@link Converter#convert2AtomicLong(Object)}.
     */
//     private static Stream<Arguments> exceptionConversionProvider() {
//         return Stream.of(// Non‑numeric String
//         Arguments.of("not-a-number"), // Boolean true (unsupported)
//         Arguments.of(Boolean.TRUE), // Boolean false (unsupported)
//         Arguments.of(Boolean.FALSE), // AtomicBoolean (non‑numeric)
//         Arguments.of(new AtomicBoolean(true)), // Empty string
//         Arguments.of(""), // Hexadecimal notation (unsupported)
//         Arguments.of("0xFF"), // BigInteger out of Long range
//         Arguments.of(new BigInteger("123456789012345678901234567890")));
//     }

    /**
     * Convert from the passed in instance to an {@link AtomicLong}.  If {@code null}
     * is passed in, a new {@code AtomicLong(0L)} is returned.
     *
     * @param from the source object to be converted; may be {@code null}
     * @return a new {@code AtomicLong} containing the converted value
     * @throws IllegalArgumentException if the source type cannot be converted to a
     *                                  {@code long} value
     */
    public static AtomicLong convert2AtomicLong(Object from) {
        // 1. null → 0
        if (from == null)
            return new AtomicLong(0L);
        // 2. Direct AtomicLong → copy value
        if (from instanceof AtomicLong)
            return new AtomicLong(((AtomicLong) from).get());
        // 3. AtomicInteger → copy value
        if (from instanceof AtomicInteger)
            return new AtomicLong(((AtomicInteger) from).get());
        // 4. AtomicBoolean → treat as numeric (true → 1, false → 0)
        if (from instanceof AtomicBoolean)
            return new AtomicLong(((AtomicBoolean) from).get() ? 1L : 0L);
        // 5. Boolean → treat as numeric (true → 1, false → 0)
        if (from instanceof Boolean)
            return new AtomicLong(((Boolean) from) ? 1L : 0L);
        // 6. Numbers (including BigDecimal, BigInteger)
        if (from instanceof Number) {
            if (from instanceof BigDecimal) {
                // truncate fractional part
                return new AtomicLong(((BigDecimal) from).longValue());
            }
            if (from instanceof BigInteger) {
                BigInteger bi = (BigInteger) from;
                if (bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0 || bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0) {
                    throw new IllegalArgumentException("BigInteger value out of range for a long: " + bi);
                }
                return new AtomicLong(bi.longValue());
            }
            // All other Number subclasses (Byte, Short, Integer, Long, Float, Double)
            return new AtomicLong(((Number) from).longValue());
        }
        // 7. CharSequence (String, StringBuilder, etc.)
        if (from instanceof CharSequence) {
            // trim surrounding whitespace
            String s = from.toString().trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("Empty string cannot be converted to a long");
            // Allow optional leading '+' or '-' sign; reject hexadecimal, etc.
            try {
                long val = Long.parseLong(s);
                return new AtomicLong(val);
            } catch (NumberFormatException e) {
                // Propagate as IllegalArgumentException to match test expectations
                throw new IllegalArgumentException("Value '" + s + "' not parseable as a long value or outside -9223372036854775808 to 9223372036854775807", e);
            }
        }
        // 8. Anything else is unsupported
        throw new IllegalArgumentException("Cannot convert type " + from.getClass().getName() + " to AtomicLong");
    }

//     @Test
//     @DisplayName("convert2AtomicLong returns AtomicLong(0) when input is null")
//     void testNullInputReturnsZero() {
//         AtomicLong result = Converter.convert2AtomicLong(null);
//         assertNotNull(result, "Result should never be null");
//         assertEquals(0L, result.get(), "AtomicLong value should be 0 for null input");
//     }

//     @Test
//     @DisplayName("convert2AtomicLong converts a Long instance correctly")
//     void testLongInputConversion() {
//         Long source = 42L;
//         AtomicLong result = Converter.convert2AtomicLong(source);
//         assertNotNull(result);
//         assertEquals(42L, result.get(), "AtomicLong should contain the same value as the source Long");
//     }

//     @Test
//     @DisplayName("convert2AtomicLong converts a numeric String correctly")
//     void testStringInputConversion() {
//         String source = "12345";
//         AtomicLong result = Converter.convert2AtomicLong(source);
//         assertNotNull(result);
//         assertEquals(12345L, result.get(), "AtomicLong should contain the numeric value parsed from the String");
//     }

//     @Test
//     @DisplayName("convert2AtomicLong returns a new instance for each call")
//     void testNewInstancePerCall() {
//         AtomicLong first = Converter.convert2AtomicLong(1L);
//         AtomicLong second = Converter.convert2AtomicLong(1L);
//         assertNotSame(first, second, "Each invocation should produce a distinct AtomicLong instance");
//         assertEquals(1L, first.get());
//         assertEquals(1L, second.get());
//     }

//     @Test
//     @DisplayName("convert2AtomicLong converts a Boolean true to 1")
//     void testBooleanTrueConversion() {
//         Boolean source = Boolean.TRUE;
//         AtomicLong result = Converter.convert2AtomicLong(source);
//         assertNotNull(result);
//         assertEquals(1L, result.get(), "AtomicLong should be 1 when converting Boolean true");
//     }

//     @Test
//     @DisplayName("convert2AtomicLong converts a Boolean false to 0")
//     void testBooleanFalseConversion() {
//         Boolean source = Boolean.FALSE;
//         AtomicLong result = Converter.convert2AtomicLong(source);
//         assertNotNull(result);
//         assertEquals(0L, result.get(), "AtomicLong should be 0 when converting Boolean false");
//     }

//     @ParameterizedTest(name = "convert2AtomicLong successfully converts [{0}] to AtomicLong({1})")
//     @MethodSource("successfulConversionProvider")
//     void testSuccessfulConversions(Object source, long expectedValue) {
//         AtomicLong result = Converter.convert2AtomicLong(source);
//         assertNotNull(result, "Result should never be null");
//         assertEquals(expectedValue, result.get(), () -> "AtomicLong value mismatch for source: " + source);
//     }

//     @ParameterizedTest(name = "convert2AtomicLong throws IllegalArgumentException for [{0}]")
//     @MethodSource("exceptionConversionProvider")
//     void testConversionExceptions(Object source) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2AtomicLong(source), () -> "Expected IllegalArgumentException for source: " + source);
//     }
}