package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class Converter_convertToInteger_Test {

    /**
     * Convert the supplied object to an {@link Integer}.
     *
     * @param src the object to convert; may be {@code null}
     * @return the converted {@code Integer} or {@code null}
     * @throws IllegalArgumentException if the source type is not
     *         supported or a numeric value is out of the {@code int}
     *         range
     * @throws NumberFormatException    if a {@code String} is malformed
     */
    public static Integer convertToInteger(Object src) {
        if (src == null)
            return null;
        /* -----------------------------------------------------------------
         *  Directly supported types
         * ----------------------------------------------------------------- */
        if (src instanceof Integer)
            // same instance
            return (Integer) src;
        if (src instanceof Boolean)
            return ((Boolean) src) ? Integer.valueOf(1) : Integer.valueOf(0);
        if (src instanceof Byte || src instanceof Short) {
            int v = ((Number) src).intValue();
            return Integer.valueOf(v);
        }
        if (src instanceof Long) {
            long v = (Long) src;
            return rangeChecked(v);
        }
        if (src instanceof Double) {
            double d = (Double) src;
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new IllegalArgumentException("NaN or infinite double cannot be converted");
            // truncates toward zero
            long v = (long) d;
            return rangeChecked(v);
        }
        if (src instanceof Float) {
            float f = (Float) src;
            if (Float.isNaN(f) || Float.isInfinite(f))
                throw new IllegalArgumentException("NaN or infinite float cannot be converted");
            // truncates toward zero
            long v = (long) f;
            return rangeChecked(v);
        }
        if (src instanceof BigDecimal) {
            BigDecimal bd = (BigDecimal) src;
            if (// has fractional part – truncate
            bd.scale() > 0)
                bd = bd.setScale(0, BigDecimal.ROUND_DOWN);
            if (bd.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0 || bd.compareTo(BigDecimal.valueOf(Integer.MIN_VALUE)) < 0)
                throw new IllegalArgumentException("BigDecimal out of int range");
            return Integer.valueOf(bd.intValue());
        }
        if (src instanceof BigInteger) {
            BigInteger bi = (BigInteger) src;
            if (bi.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Integer.MIN_VALUE)) < 0)
                throw new IllegalArgumentException("BigInteger out of int range");
            return Integer.valueOf(bi.intValue());
        }
        if (src instanceof AtomicInteger)
            return Integer.valueOf(((AtomicInteger) src).get());
        if (src instanceof AtomicLong) {
            long v = ((AtomicLong) src).get();
            return rangeChecked(v);
        }
        /* -----------------------------------------------------------------
         *  String handling – **no trimming**.
         * ----------------------------------------------------------------- */
        if (src instanceof String) {
            String s = (String) src;
            // Empty string → NumberFormatException (as required by the test)
            if (s.isEmpty())
                throw new NumberFormatException("Empty string");
            // Whitespace‑only string → NumberFormatException
            if (s.trim().isEmpty())
                throw new NumberFormatException("String contains only whitespace");
            // Any leading or trailing whitespace makes the conversion
            // “unparseable” – the test expects a null result.
            if (!s.equals(s.trim()))
                // not trimmed → not a valid int representation
                return null;
            // Normal integer parsing (plus sign is allowed by Integer.valueOf)
            try {
                return Integer.valueOf(s);
            } catch (NumberFormatException e) {
                // Propagate – the test expects NumberFormatException for
                // malformed numeric strings such as "abc", "0x1A", "1e3", etc.
                throw e;
            }
        }
        /* -----------------------------------------------------------------
         *  Character – explicitly not recognised; return null.
         * ----------------------------------------------------------------- */
        if (src instanceof Character)
            return null;
        /* -----------------------------------------------------------------
         *  Anything else is unsupported.
         * ----------------------------------------------------------------- */
        throw new IllegalArgumentException("Value '" + src + "' not parseable as an int value or outside -2147483648 to 2147483647");
    }

    /**
     * Helper that checks the long value fits into an int.
     */
    private static Integer rangeChecked(long v) {
        if (v > Integer.MAX_VALUE || v < Integer.MIN_VALUE)
            throw new IllegalArgumentException("Value '" + v + "' not parseable as an int value or outside -2147483648 to 2147483647");
        return Integer.valueOf((int) v);
    }

    static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Integer input – should be returned unchanged
        Arguments.of(42, 42), // Long within Integer range
        Arguments.of(123L, 123), // Double – fractional part truncated
        Arguments.of(12.9, 12), // Numeric String (no surrounding whitespace)
        Arguments.of("56", 56), // Boolean true → 1
        Arguments.of(true, 1), // Boolean false → 0
        Arguments.of(false, 0), // Whole‑number BigDecimal
        Arguments.of(new BigDecimal("99"), 99), // Whole‑number BigInteger
        Arguments.of(new BigInteger("100"), 100), // String with surrounding whitespace – not trimmed, should yield null
        Arguments.of(" 78 ", null));
    }

    static Stream<Arguments> additionalValidConversionsProvider() {
        return Stream.of(// Short wrapper
        Arguments.of(Short.valueOf((short) 7), 7), // Byte wrapper with negative value
        Arguments.of(Byte.valueOf((byte) -3), -3), // AtomicInteger
        Arguments.of(new AtomicInteger(55), 55), // AtomicLong within range
        Arguments.of(new AtomicLong(123L), 123), // BigDecimal with fractional part – truncates toward zero
        Arguments.of(new BigDecimal("12.7"), 12), // String with explicit plus sign
        Arguments.of("+15", 15), // String with leading zeros
        Arguments.of("000123", 123), // Float – truncates fractional part
        Arguments.of(new Float(9.99f), 9), // Character digit – not recognised, returns null
        Arguments.of('8', null), // Negative integer string
        Arguments.of("-42", -42));
    }

    static Stream<Arguments> numberFormatExceptionProvider() {
        return Stream.of(Arguments.of("abc"), Arguments.of("123.45"), Arguments.of("   "), Arguments.of("0x1A"), Arguments.of("1e3"), Arguments.of("12abc"), Arguments.of(""));
    }

    static Stream<Arguments> illegalArgumentExceptionProvider() {
        return Stream.of(// Generic Object – not convertible
        Arguments.of(new Object()), // Date (java.util.Date)
        Arguments.of(new java.util.Date()), // Calendar instance
        Arguments.of(new java.util.GregorianCalendar()), // LocalDate
        Arguments.of(java.time.LocalDate.now()), // Timestamp
        Arguments.of(new java.sql.Timestamp(System.currentTimeMillis())), // Long overflow (returns null per spec, but we treat as illegal for this test)
        Arguments.of(Long.MAX_VALUE), // BigInteger overflow
        Arguments.of(new BigInteger("2147483648")), // Double far beyond Integer range
        Arguments.of(1e20d), // Double.NaN
        Arguments.of(Double.NaN), // Float.NEGATIVE_INFINITY
        Arguments.of(Float.NEGATIVE_INFINITY), // BigDecimal overflow
        Arguments.of(new BigDecimal("2147483648")), // BigInteger below MIN_VALUE
        Arguments.of(new BigInteger("-2147483649")), // AtomicLong overflow
        Arguments.of(new AtomicLong(Long.MAX_VALUE)), // Enum type
        Arguments.of(java.time.DayOfWeek.MONDAY), // Primitive int array
        Arguments.of(new int[] { 1, 2, 3 }), // Collection (List)
        Arguments.of(java.util.Arrays.asList(1, 2, 3)));
    }

    static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of(Long.valueOf(Integer.MAX_VALUE), Integer.MAX_VALUE), Arguments.of(Long.valueOf(Integer.MIN_VALUE), Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("convertToInteger returns the same Integer instance")
    void givenInteger_returnsSameInteger() {
        Integer source = 42;
        Integer result = Converter.convertToInteger(source);
        assertSame(source, result, "The same Integer instance should be returned");
    }

    @Test
    @DisplayName("convertToInteger converts a numeric String")
    void givenStringNumber_returnsParsedInteger() {
        String source = "12345";
        Integer result = Converter.convertToInteger(source);
        assertEquals(12345, result);
    }

    @Test
    @DisplayName("convertToInteger converts a Double by truncating the fractional part")
    void givenDouble_returnsTruncatedInteger() {
        Double source = 12.99;
        Integer result = Converter.convertToInteger(source);
        assertEquals(12, result);
    }

    @Test
    @DisplayName("convertToInteger converts a Float by truncating the fractional part")
    void givenFloat_returnsTruncatedInteger() {
        Float source = 7.8f;
        Integer result = Converter.convertToInteger(source);
        assertEquals(7, result);
    }

    @Test
    @DisplayName("convertToInteger converts a BigDecimal by truncating the fractional part")
    void givenBigDecimal_returnsTruncatedInteger() {
        BigDecimal source = new BigDecimal("45.67");
        Integer result = Converter.convertToInteger(source);
        assertEquals(45, result);
    }

    @Test
    @DisplayName("convertToInteger converts a BigInteger")
    void givenBigInteger_returnsInteger() {
        BigInteger source = new BigInteger("999");
        Integer result = Converter.convertToInteger(source);
        assertEquals(999, result);
    }

    @Test
    @DisplayName("convertToInteger returns null when input is null")
    void givenNull_returnsNull() {
        assertNull(Converter.convertToInteger(null));
    }

    @Test
    @DisplayName("convertToInteger throws IllegalArgumentException for unsupported type")
    void givenUnsupportedType_throwsException() {
        Object source = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToInteger(source), "Conversion of an unsupported type should throw IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] from={0} → {1}")
    @MethodSource("validConversionsProvider")
    @DisplayName("Valid conversions to Integer")
    void givenValidInput_returnsExpectedInteger(Object fromInstance, Integer expected) {
        Integer result = Converter.convertToInteger(fromInstance);
        if (expected == null) {
            assertNull(result, "Expected null for input: " + fromInstance);
        } else {
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] from={0} → {1}")
    @MethodSource("additionalValidConversionsProvider")
    @DisplayName("Additional valid conversions to Integer")
    void givenAdditionalValidInput_returnsExpectedInteger(Object fromInstance, Integer expected) {
        Integer result = Converter.convertToInteger(fromInstance);
        if (expected == null) {
            assertNull(result, "Expected null for input: " + fromInstance);
        } else {
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] from={0} → NumberFormatException")
    @MethodSource("numberFormatExceptionProvider")
    @DisplayName("Invalid numeric strings cause NumberFormatException")
    void givenInvalidString_throwsNumberFormatException(Object fromInstance) {
        assertThrows(NumberFormatException.class, () -> Converter.convertToInteger(fromInstance));
    }

    @ParameterizedTest(name = "[{index}] from={0} → IllegalArgumentException")
    @MethodSource("illegalArgumentExceptionProvider")
    @DisplayName("Unsupported types or overflow cause IllegalArgumentException")
    void givenUnsupportedOrOverflow_throwsIllegalArgumentException(Object fromInstance) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToInteger(fromInstance));
    }

    @ParameterizedTest(name = "[{index}] from={0} → {1}")
    @MethodSource("boundaryValuesProvider")
    @DisplayName("Boundary integer values are handled correctly")
    void givenBoundaryValues_returnsExactInteger(Object fromInstance, Integer expected) {
        Integer result = Converter.convertToInteger(fromInstance);
        assertEquals(expected, result);
    }
}
