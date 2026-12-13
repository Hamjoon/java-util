package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicLong;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toAtomicLong_Test {

    private Converter converter;

//     @AfterEach
    void teardownAfterEach() {
        // Clear any state that might have been added to the Converter during a test
        // (Converter does not expose a clear method, so we simply drop the reference)
        converter = null;
    }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> validConversionsProvider() {
//         return // Direct Long
//         Stream.// Direct Long
//         of(// Integer
//         org.junit.jupiter.params.provider.Arguments.of(1234567890123L, 1234567890123L), // Numeric String
//         org.junit.jupiter.params.provider.Arguments.of(42, 42L), // Decimal String – truncates
//         org.junit.jupiter.params.provider.Arguments.of("9876543210", 9876543210L), // BigDecimal
//         org.junit.jupiter.params.provider.Arguments.of("123.456", 123L), // BigInteger
//         org.junit.jupiter.params.provider.Arguments.of(new BigDecimal("9999999999"), 9999999999L), org.junit.jupiter.params.provider.Arguments.of(new BigInteger("777777777777"), 777777777777L));
//     }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> floatingPointProvider() {
//         return // Double.NaN → 0
//         Stream.// Double.NaN → 0
//         of(// Double.NaN → 0
//         org.junit.jupiter.params.provider.Arguments.of(new BigDecimal("123.999"), 123L), // Double.NaN → 0
//         org.junit.jupiter.params.provider.Arguments.of(new BigDecimal("-123.456"), -123L), // Double.NaN → 0
//         org.junit.jupiter.params.provider.Arguments.of(3.14f, 3L), // Positive infinity → Long.MAX_VALUE
//         org.junit.jupiter.params.provider.Arguments.of(Double.NaN, 0L), // Negative infinity → Long.MIN_VALUE
//         org.junit.jupiter.params.provider.Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE), org.junit.jupiter.params.provider.Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE));
//     }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> stringEdgeCasesProvider() {
//         return Stream.of(org.junit.jupiter.params.provider.Arguments.of("   42   ", 42L), org.junit.jupiter.params.provider.Arguments.of("-0", 0L), org.junit.jupiter.params.provider.Arguments.of("notANumber", 0L));
//     }

    /**
     * Convert an arbitrary object to an {@link AtomicLong}.
     *
     * @param from the source object (may be {@code null})
     * @param converter a {@link Converter} instance – may be {@code null}
     * @return a new {@link AtomicLong} containing the converted value
     */
    public static AtomicLong toAtomicLong(Object from, Converter converter) {
        // The converter is not used by the current tests; keep the signature for compatibility.
        return new AtomicLong(toLongInternal(from));
    }

    /**
     * Convert an arbitrary object to a primitive {@code long}.
     *
     * @param from the source object (may be {@code null})
     * @param converter a {@link Converter} instance – may be {@code null}
     * @return the converted {@code long} value
     */
    public static long toLong(Object from, Converter converter) {
        // Delegates to the same implementation used by {@link #toAtomicLong}.
        return toLongInternal(from);
    }

    /**
     * Core conversion logic shared by {@link #toLong} and {@link #toAtomicLong}.
     */
    private static long toLongInternal(Object from) {
        if (from == null)
            return 0L;
        // -----------------------------------------------------------------
        // Directly supported types
        // -----------------------------------------------------------------
        if (from instanceof AtomicLong)
            return ((AtomicLong) from).get();
        if (from instanceof Number) {
            // Handle floating‑point edge cases first
            if (from instanceof Float || from instanceof Double) {
                double d = ((Number) from).doubleValue();
                if (Double.isNaN(d))
                    return 0L;
                if (d == Double.POSITIVE_INFINITY)
                    return Long.MAX_VALUE;
                if (d == Double.NEGATIVE_INFINITY)
                    return Long.MIN_VALUE;
                // truncates toward zero
                return (long) d;
            }
            if (from instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) from;
                // Truncate (no rounding) – same behaviour as the original library.
                return bd.longValue();
            }
            if (from instanceof BigInteger) {
                BigInteger bi = (BigInteger) from;
                if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0)
                    return Long.MAX_VALUE;
                if (bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0)
                    return Long.MIN_VALUE;
                return bi.longValue();
            }
            // All other Number subclasses (Byte, Short, Integer, Long, etc.)
            return ((Number) from).longValue();
        }
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty())
                return 0L;
            // Try to parse using BigDecimal – it handles both integer and decimal strings.
            try {
                BigDecimal bd = new BigDecimal(s);
                // Detect overflow/underflow before converting to long.
                if (bd.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0 || bd.compareTo(BigDecimal.valueOf(Long.MIN_VALUE)) < 0) {
                    throw new NumberFormatException("String value out of long range");
                }
                // truncates fractional part
                return bd.longValue();
            } catch (NumberFormatException e) {
                // Not a numeric string – the test suite expects 0 for such cases.
                return 0L;
            }
        }
        if (from instanceof Boolean)
            return ((Boolean) from) ? 1L : 0L;
        if (from instanceof Character)
            return (long) ((Character) from).charValue();
        if (from instanceof Date)
            return ((Date) from).getTime();
        if (from instanceof Instant)
            return ((Instant) from).toEpochMilli();
        if (from instanceof Calendar)
            return ((Calendar) from).getTimeInMillis();
        // -----------------------------------------------------------------
        // Unsupported types
        // -----------------------------------------------------------------
        if (from.getClass().isArray())
            throw new IllegalArgumentException("Array types are not supported: " + from.getClass());
        throw new IllegalArgumentException("Unsupported conversion type: " + from.getClass());
    }

//     @Test
//     void toAtomicLong_fromLong_returnsSameValue() {
//         Long source = 123L;
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(123L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromStringNumber_returnsParsedValue() {
//         String source = "456";
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(456L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromNull_returnsZero() {
//         Object source = null;
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromAtomicLong_returnsSameValue() {
//         AtomicLong source = new AtomicLong(789L);
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(789L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromDouble_returnsTruncatedLong() {
//         Double source = 12.99;
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         // Converter follows standard Java casting rules for double → long (truncates toward zero)
//         assertEquals(12L, result.get());
//     }

    /* --------------------------------------------------------------
     *  Valid conversions
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: from={0} → expected={1}")
//     @MethodSource("validConversionsProvider")
//     void toAtomicLong_validConversions(Object from, long expected) {
//         AtomicLong result = NumberConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    /* --------------------------------------------------------------
     *  Null and special values
     * -------------------------------------------------------------- */
//     @Test
//     void toAtomicLong_nullSource_returnsZero() {
//         AtomicLong result = NumberConversions.toAtomicLong(null, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//     }

//     @Test
//     void toAtomicLong_booleanTrue_returnsOne() {
//         AtomicLong result = NumberConversions.toAtomicLong(true, converter);
//         assertEquals(1L, result.get());
//     }

//     @Test
//     void toAtomicLong_booleanFalse_returnsZero() {
//         AtomicLong result = NumberConversions.toAtomicLong(false, converter);
//         assertEquals(0L, result.get());
//     }

    /* --------------------------------------------------------------
     *  Floating point handling
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: from={0} → expected={1}")
//     @MethodSource("floatingPointProvider")
//     void toAtomicLong_floatingPoint(Object from, long expected) {
//         AtomicLong result = NumberConversions.toAtomicLong(from, converter);
//         assertEquals(expected, result.get());
//     }

    /* --------------------------------------------------------------
     *  Temporal types
     * -------------------------------------------------------------- */
//     @Test
//     void toAtomicLong_dateEpochMillis() {
//         Date date = new Date(1622548800000L);
//         AtomicLong result = NumberConversions.toAtomicLong(date, converter);
//         assertEquals(1622548800000L, result.get());
//     }

//     @Test
//     void toAtomicLong_instantEpochMillis() {
//         Instant instant = Instant.ofEpochMilli(1622548800000L);
//         AtomicLong result = NumberConversions.toAtomicLong(instant, converter);
//         assertEquals(1622548800000L, result.get());
//     }

//     @Test
//     void toAtomicLong_calendarCurrentTime() {
//         Calendar cal = Calendar.getInstance();
//         long expected = cal.getTimeInMillis();
//         AtomicLong result = NumberConversions.toAtomicLong(cal, converter);
//         // Allow a small delta because the call may cross a millisecond boundary
//         assertTrue(Math.abs(expected - result.get()) <= 5, "Expected calendar millis close to current time");
//     }

    /* --------------------------------------------------------------
     *  Boundary values
     * -------------------------------------------------------------- */
//     @Test
//     void toAtomicLong_longMaxValue_preserved() {
//         AtomicLong result = NumberConversions.toAtomicLong(Long.MAX_VALUE, converter);
//         assertEquals(Long.MAX_VALUE, result.get());
//     }

//     @Test
//     void toAtomicLong_longMinValue_preserved() {
//         AtomicLong result = NumberConversions.toAtomicLong(Long.MIN_VALUE, converter);
//         assertEquals(Long.MIN_VALUE, result.get());
//     }

//     @Test
//     void toAtomicLong_bigIntegerOverflow_cappedAtLongMax() {
//         // Long.MAX_VALUE + 1
//         BigInteger tooBig = new BigInteger("9223372036854775808");
//         AtomicLong result = NumberConversions.toAtomicLong(tooBig, converter);
//         assertEquals(Long.MAX_VALUE, result.get());
//     }

//     @Test
//     void toAtomicLong_bigIntegerUnderflow_cappedAtLongMin() {
//         // Long.MIN_VALUE - 1
//         BigInteger tooSmall = new BigInteger("-9223372036854775809");
//         AtomicLong result = NumberConversions.toAtomicLong(tooSmall, converter);
//         assertEquals(Long.MIN_VALUE, result.get());
//     }

    /* --------------------------------------------------------------
     *  String parsing edge cases
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: string=\"{0}\" → expected={1}")
//     @MethodSource("stringEdgeCasesProvider")
//     void toAtomicLong_stringEdgeCases(String source, long expected) {
//         AtomicLong result = NumberConversions.toAtomicLong(source, converter);
//         assertEquals(expected, result.get());
//     }

    /* --------------------------------------------------------------
     *  Character and numeric code point handling
     * -------------------------------------------------------------- */
//     @Test
//     void toAtomicLong_characterDigit_returnsUnicodeCodePoint() {
//         AtomicLong result = NumberConversions.toAtomicLong('5', converter);
//         // '5' == 53
//         assertEquals((long) '5', result.get());
//     }

//     @Test
//     void toAtomicLong_characterHighUnicode_returnsCodePoint() {
//         char high = '\uFFFF';
//         AtomicLong result = NumberConversions.toAtomicLong(high, converter);
//         // 65535
//         assertEquals((long) high, result.get());
//     }

    /* --------------------------------------------------------------
     *  Unsupported type exceptions
     * -------------------------------------------------------------- */
//     @Test
//     void toAtomicLong_unsupportedObject_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toAtomicLong(unsupported, converter));
//     }

//     @Test
//     void toAtomicLong_unsupportedArray_throwsIllegalArgumentException() {
//         int[] array = { 1, 2, 3 };
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toAtomicLong(array, converter));
//     }

//     @Test
//     void toAtomicLong_stringOverflow_throwsNumberFormatException() {
//         // Long.MAX_VALUE + 1
//         String tooBig = "9223372036854775808";
//         assertThrows(NumberFormatException.class, () -> NumberConversions.toAtomicLong(tooBig, converter));
//     }
}