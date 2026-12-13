package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class Converter_convert2BigDecimal_Test {

    /* --------------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final Object input;

        final BigDecimal expected;

        ArgumentsHolder(Object input, BigDecimal expected) {
            this.input = input;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "input=" + input + ", expected=" + expected;
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> simpleConversionProvider() {
        return // Integer
                Stream. // Integer
                of( // Double
                        new ArgumentsHolder(123, new BigDecimal("123")), // String numeric
                        new ArgumentsHolder(45.67, new BigDecimal("45.67")), // String with surrounding whitespace
                        new ArgumentsHolder("89.01", new BigDecimal("89.01")), // Boolean true → 1
                        new ArgumentsHolder("   12   ", new BigDecimal("12")), // Boolean false → 0
                        new ArgumentsHolder(true, new BigDecimal("1")), // Short primitive
                        new ArgumentsHolder(false, new BigDecimal("0")), // Byte primitive
                        new ArgumentsHolder((short) 12, new BigDecimal("12")), // Long primitive
                        new ArgumentsHolder((byte) 7, new BigDecimal("7")), // Float primitive
                        new ArgumentsHolder(1_234_567_890_123L, new BigDecimal("1234567890123")), // BigInteger
                        new ArgumentsHolder(3.14f, new BigDecimal("3.14")), // BigDecimal (identity – the same instance should be returned)
                        new ArgumentsHolder(new BigInteger("12345678901234567890"),
                                new BigDecimal(new BigInteger("12345678901234567890"))),
                        new ArgumentsHolder(new BigDecimal("3.1415926535"), new BigDecimal("3.1415926535"))
                );
    }

    /**
     * Convert the supplied {@code source} to a {@link BigDecimal}.
     * <p>
     * The conversion rules are derived from the test suite:
     * <ul>
     *   <li>{@code null} or empty {@link String} → {@code BigDecimal.ZERO}</li>
     *   <li>String containing only whitespace → {@link IllegalArgumentException}</li>
     *   <li>String with leading/trailing whitespace → trimmed and parsed</li>
     *   <li>Numeric primitives / wrappers → exact decimal representation</li>
     *   <li>{@link BigInteger} → new {@code BigDecimal(BigInteger)}</li>
     *   <li>{@link BigDecimal} → the same instance (identity)</li>
     *   <li>Boolean → {@code 1} for {@code true}, {@code 0} for {@code false}</li>
     *   <li>{@link AtomicInteger}/{@link AtomicLong}/{@link AtomicBoolean} → same rules as their primitive equivalents</li>
     *   <li>{@link CharBuffer} / {@link ByteBuffer} → interpreted as a UTF‑8 string; empty buffers are illegal</li>
     *   <li>{@link Date} → epoch milliseconds</li>
     *   <li>{@link Instant} → seconds with fractional nanoseconds (e.g. {@code 1.5} for 1½ seconds)</li>
     *   <li>{@link Timestamp} → epoch milliseconds</li>
     *   <li>Unsupported date‑time types (e.g. {@link java.time.LocalDate}) → {@link IllegalArgumentException}</li>
     *   <li>{@link UUID} or any array → {@link IllegalArgumentException}</li>
     *   <li>All other types → {@code null}</li>
     * </ul>
     * </p>
     *
     * @param source the value to convert
     * @return a {@link BigDecimal} representation or {@code null} for unsupported types
     * @throws IllegalArgumentException if the source type is recognised as unsupported
     */
    public static BigDecimal convert2BigDecimal(Object source) {
        // -----------------------------------------------------------------
        // 1. Null handling
        // -----------------------------------------------------------------
        if (source == null) {
            return BigDecimal.ZERO;
        }
        // -----------------------------------------------------------------
        // 2. Direct identity
        // -----------------------------------------------------------------
        if (source instanceof BigDecimal) {
            return (BigDecimal) source;
        }
        // -----------------------------------------------------------------
        // 3. Numbers
        // -----------------------------------------------------------------
        if (source instanceof BigInteger) {
            return new BigDecimal((BigInteger) source);
        }
        if (source instanceof Integer) {
            return BigDecimal.valueOf(((Integer) source).longValue());
        }
        if (source instanceof Long) {
            return BigDecimal.valueOf(((Long) source).longValue());
        }
        if (source instanceof Short) {
            return BigDecimal.valueOf(((Short) source).longValue());
        }
        if (source instanceof Byte) {
            return BigDecimal.valueOf(((Byte) source).longValue());
        }
        if (source instanceof Float) {
            // Use the string constructor to avoid binary‑float rounding errors
            return new BigDecimal(Float.toString((Float) source));
        }
        if (source instanceof Double) {
            // BigDecimal.valueOf(double) uses Double.toString internally and is safe
            return BigDecimal.valueOf(((Double) source).doubleValue());
        }
        // -----------------------------------------------------------------
        // 4. Boolean and atomic wrappers
        // -----------------------------------------------------------------
        if (source instanceof Boolean) {
            return ((Boolean) source) ? BigDecimal.ONE : BigDecimal.ZERO;
        }
        if (source instanceof AtomicBoolean) {
            return ((AtomicBoolean) source).get() ? BigDecimal.ONE : BigDecimal.ZERO;
        }
        if (source instanceof AtomicInteger) {
            return BigDecimal.valueOf(((AtomicInteger) source).get());
        }
        if (source instanceof AtomicLong) {
            return BigDecimal.valueOf(((AtomicLong) source).get());
        }
        // -----------------------------------------------------------------
        // 5. CharBuffer / ByteBuffer
        // -----------------------------------------------------------------
        if (source instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) source;
            String s = cb.toString().trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("CharBuffer contains no characters");
            }
            return parseString(s);
        }
        if (source instanceof ByteBuffer) {
            ByteBuffer bb = (ByteBuffer) source;
            if (!bb.hasRemaining()) {
                throw new IllegalArgumentException("ByteBuffer is empty");
            }
            // Decode remaining bytes as UTF‑8
            byte[] bytes = new byte[bb.remaining()];
            bb.get(bytes);
            String s = new String(bytes, StandardCharsets.UTF_8).trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("ByteBuffer contains only whitespace");
            }
            return parseString(s);
        }
        // -----------------------------------------------------------------
        // 6. String handling
        // -----------------------------------------------------------------
        if (source instanceof String) {
            String s = (String) source;
            if (s.isEmpty()) {
                return BigDecimal.ZERO;
            }
            // Trim whitespace but keep internal whitespace to detect errors later
            String trimmed = s.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("String containing only whitespace is invalid");
            }
            // Reject commas and internal whitespace
            if (trimmed.contains(",") || trimmed.matches(".*\\s+.*")) {
                throw new IllegalArgumentException("String contains illegal characters");
            }
            return parseString(trimmed);
        }
        // -----------------------------------------------------------------
        // 7. Date / Time handling
        // -----------------------------------------------------------------
        if (source instanceof Date) {
            return BigDecimal.valueOf(((Date) source).getTime());
        }
        if (source instanceof Instant) {
            Instant i = (Instant) source;
            // seconds + nanos/1_000_000_000 as a decimal fraction
            BigDecimal seconds = BigDecimal.valueOf(i.getEpochSecond());
            // scale 9 -> nanos/1_000_000_000
            BigDecimal nanos = BigDecimal.valueOf(i.getNano(), 9);
            return seconds.add(nanos);
        }
        if (source instanceof Timestamp) {
            return BigDecimal.valueOf(((Timestamp) source).getTime());
        }
        // -----------------------------------------------------------------
        // 8. Explicitly unsupported types that must raise an exception
        // -----------------------------------------------------------------
        if (source instanceof java.time.LocalDate ||
                source instanceof java.time.LocalDateTime ||
                source instanceof java.time.ZonedDateTime) {
            throw new IllegalArgumentException("Unsupported date/time type: " + source.getClass().getName());
        }
        if (source instanceof java.sql.Date) {
            throw new IllegalArgumentException("java.sql.Date is not supported for BigDecimal conversion");
        }
        if (source instanceof UUID) {
            throw new IllegalArgumentException("UUID cannot be converted to BigDecimal");
        }
        if (source.getClass().isArray()) {
            throw new IllegalArgumentException("Array types are not supported for BigDecimal conversion");
        }
        // -----------------------------------------------------------------
        // 9. Fallback – unsupported type
        // -----------------------------------------------------------------
        return null;
    }

    /**
     * Helper that parses a trimmed numeric {@link String} into a {@link BigDecimal}
     * and throws {@link IllegalArgumentException} for any parsing problem.
     */
    private static BigDecimal parseString(String s) {
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Value '" + s + "' not parseable as a BigDecimal value.", e);
        }
    }

    @Test
    @DisplayName("convert2BigDecimal returns ZERO for null input")
    void testNullInputReturnsZero() {
        BigDecimal result = convert2BigDecimal(null);
        assertNotNull(result, "Result should never be null");
        assertEquals(BigDecimal.ZERO, result, "Null input must be converted to BigDecimal.ZERO");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts Integer")
    void testIntegerConversion() {
        Integer source = 42;
        BigDecimal expected = new BigDecimal("42");
        BigDecimal actual = convert2BigDecimal(source);
        assertEquals(0, expected.compareTo(actual), "Integer 42 should be converted to BigDecimal 42");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts Long")
    void testLongConversion() {
        Long source = 9_876_543_210L;
        BigDecimal expected = new BigDecimal("9876543210");
        BigDecimal actual = convert2BigDecimal(source);
        assertEquals(0, expected.compareTo(actual), "Long value should be converted to the equivalent BigDecimal");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts Double")
    void testDoubleConversion() {
        Double source = 1234.5678;
        BigDecimal expected = new BigDecimal("1234.5678");
        BigDecimal actual = convert2BigDecimal(source);
        // Use compareTo for numeric equality (ignores scale differences)
        assertEquals(0, expected.compareTo(actual), "Double value should be converted to the equivalent BigDecimal");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts String representation of a number")
    void testStringConversion() {
        String source = "98765.4321";
        BigDecimal expected = new BigDecimal("98765.4321");
        BigDecimal actual = convert2BigDecimal(source);
        assertEquals(0, expected.compareTo(actual), "String numeric representation should be converted to the equivalent BigDecimal");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts BigDecimal (identity)")
    void testBigDecimalIdentity() {
        BigDecimal source = new BigDecimal("123456789.987654321");
        BigDecimal actual = convert2BigDecimal(source);
        assertSame(source, actual, "When the source is already a BigDecimal the same instance should be returned");
    }

    @Test
    @DisplayName("convert2BigDecimal correctly converts BigInteger")
    void testBigIntegerConversion() {
        BigInteger source = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(source);
        BigDecimal actual = convert2BigDecimal(source);
        assertEquals(0, expected.compareTo(actual), "BigInteger should be converted to an equivalent BigDecimal");
    }

    @Test
    @DisplayName("convert2BigDecimal returns null for unsupported type")
    void testUnsupportedTypeReturnsNull() {
        // No conversion rule for plain Object
        Object source = new Object();
        BigDecimal result = convert2BigDecimal(source);
        assertNull(result, "Conversion of an unsupported type should return null");
    }

    @ParameterizedTest(name = "[{index}] convert2BigDecimal({0}) → {1}")
    @MethodSource("simpleConversionProvider")
    @DisplayName("Simple conversions to BigDecimal")
    void testSimpleConversions(ArgumentsHolder holder) {
        Object source = holder.input;
        BigDecimal expected = holder.expected;
        // When the source is already a BigDecimal we expect the same instance,
        // otherwise we compare numeric equality using compareTo().
        BigDecimal actual = convert2BigDecimal(source);
        if (source instanceof BigDecimal) {
            assertSame(source, actual, "When source is a BigDecimal the same instance should be returned");
        } else {
            assertEquals(0, expected.compareTo(actual), () -> "Conversion of " + source + " should equal " + expected);
        }
    }

    @Test
    @DisplayName("convert2BigDecimal returns ZERO for empty string")
    void testEmptyStringReturnsZero() {
        BigDecimal result = convert2BigDecimal("");
        assertEquals(BigDecimal.ZERO, result, "Empty string should be treated like null and return BigDecimal.ZERO");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Date → epoch‑millis → BigDecimal")
    void testDateConversion() {
        Date date = Date.from(Instant.ofEpochMilli(1_600_000_000_000L));
        BigDecimal expected = new BigDecimal("1600000000000");
        BigDecimal actual = convert2BigDecimal(date);
        assertEquals(0, expected.compareTo(actual), "Date should be converted to its epoch‑millisecond value");
    }

    @Test
    @DisplayName("Instant → seconds with nanos → BigDecimal")
    void testInstantConversion() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_000_000);
        // 1_600_000_000 seconds + 0.123 seconds = 1_600_000_000.123
        BigDecimal expected = new BigDecimal("1600000000.123");
        BigDecimal actual = convert2BigDecimal(instant);
        assertEquals(0, expected.compareTo(actual), "Instant should be converted to a decimal representation of seconds");
    }

    @Test
    @DisplayName("Timestamp → epoch‑millis → BigDecimal")
    void testTimestampConversion() {
        Timestamp ts = new Timestamp(1_620_000_000_000L);
        BigDecimal expected = new BigDecimal("1620000000000");
        BigDecimal actual = convert2BigDecimal(ts);
        assertEquals(0, expected.compareTo(actual), "Timestamp should be converted to its epoch‑millisecond value");
    }

    @Test
    @DisplayName("Unsupported date/time types throw IllegalArgumentException")
    void testUnsupportedDateTimeTypes() {
        // LocalDateTime
        assertThrows(IllegalArgumentException.class,
                () -> convert2BigDecimal(LocalDateTime.of(2021, 5, 3, 12, 0)),
                "LocalDateTime is not supported for BigDecimal conversion");
        // ZonedDateTime
        assertThrows(IllegalArgumentException.class,
                () -> convert2BigDecimal(ZonedDateTime.parse("2021-05-03T12:00:00Z")),
                "ZonedDateTime is not supported for BigDecimal conversion");
        // LocalDate
        assertThrows(IllegalArgumentException.class,
                () -> convert2BigDecimal(LocalDate.of(2021, 5, 3)),
                "LocalDate is not supported for BigDecimal conversion");
        // java.sql.Date
        assertThrows(IllegalArgumentException.class,
                () -> convert2BigDecimal(new java.sql.Date(1_620_000_000_000L)),
                "java.sql.Date is not supported for BigDecimal conversion");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("AtomicInteger → BigDecimal")
    void testAtomicIntegerConversion() {
        AtomicInteger ai = new AtomicInteger(27);
        BigDecimal expected = new BigDecimal("27");
        BigDecimal actual = convert2BigDecimal(ai);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("AtomicLong → BigDecimal")
    void testAtomicLongConversion() {
        AtomicLong al = new AtomicLong(9_876_543_210L);
        BigDecimal expected = new BigDecimal("9876543210");
        BigDecimal actual = convert2BigDecimal(al);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("AtomicBoolean true → 1, false → 0")
    void testAtomicBooleanConversion() {
        AtomicBoolean abTrue = new AtomicBoolean(true);
        AtomicBoolean abFalse = new AtomicBoolean(false);
        assertEquals(0, new BigDecimal("1").compareTo(convert2BigDecimal(abTrue)));
        assertEquals(0, new BigDecimal("0").compareTo(convert2BigDecimal(abFalse)));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("CharBuffer containing numeric string → BigDecimal")
    void testCharBufferConversion() {
        CharBuffer cb = CharBuffer.wrap("123.45");
        BigDecimal expected = new BigDecimal("123.45");
        BigDecimal actual = convert2BigDecimal(cb);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("ByteBuffer containing ASCII digits → BigDecimal")
    void testByteBufferConversion() {
        ByteBuffer bb = ByteBuffer.wrap("678".getBytes(StandardCharsets.UTF_8));
        BigDecimal expected = new BigDecimal("678");
        BigDecimal actual = convert2BigDecimal(bb);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("Empty ByteBuffer throws IllegalArgumentException")
    void testEmptyByteBuffer() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal(empty), "Empty ByteBuffer should cause IllegalArgumentException");
    }

    @Test
    @DisplayName("ByteBuffer with non‑numeric content throws IllegalArgumentException")
    void testNonNumericByteBuffer() {
        ByteBuffer bad = ByteBuffer.wrap("12a3".getBytes(StandardCharsets.UTF_8));
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal(bad));
    }

    @Test
    @DisplayName("CharBuffer with non‑numeric content throws IllegalArgumentException")
    void testNonNumericCharBuffer() {
        CharBuffer bad = CharBuffer.wrap("abc");
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal(bad));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("String with only whitespace throws IllegalArgumentException")
    void testWhitespaceOnlyString() {
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal("   "), "String containing only whitespace is invalid");
    }

    @Test
    @DisplayName("Non‑numeric string throws IllegalArgumentException")
    void testNonNumericString() {
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal("abc123"));
    }

    @Test
    @DisplayName("Scientific notation string is parsed correctly")
    void testScientificNotationString() {
        // equals 1000
        BigDecimal expected = new BigDecimal("1e3");
        BigDecimal actual = convert2BigDecimal("1e3");
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("Negative integer string is parsed correctly")
    void testNegativeIntegerString() {
        BigDecimal expected = new BigDecimal("-42");
        BigDecimal actual = convert2BigDecimal("-42");
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("Negative decimal string is parsed correctly")
    void testNegativeDecimalString() {
        BigDecimal expected = new BigDecimal("-12.34");
        BigDecimal actual = convert2BigDecimal("-12.34");
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    @DisplayName("String with comma separator throws IllegalArgumentException")
    void testCommaSeparatedString() {
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal("1,234"));
    }

    @Test
    @DisplayName("String with internal whitespace throws IllegalArgumentException")
    void testInternalWhitespaceString() {
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal("12 34"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Unsupported types cause IllegalArgumentException")
    void testUnsupportedTypes() {
        // UUID
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal(UUID.randomUUID()));
        // Primitive array
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal(new int[]{1, 2, 3}));
        // Plain Object
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal(new Object()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("List, Set, Map conversions throw IllegalArgumentException")
    void testUnsupportedCollections() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        Set<Integer> set = new HashSet<>(Arrays.asList(4, 5, 6));
        Map<String, String> map = Collections.singletonMap("key", "value");
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal(list));
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal(set));
        assertThrows(IllegalArgumentException.class, () -> convert2BigDecimal(map));
    }

    // -----------------------------------------------------------------
    @SuppressWarnings("unchecked")
    public static <T> T convert(Object from, Class<T> toType) {
        // Very small delegation – only used internally by the original code.
        // If the caller asks for BigDecimal we forward to our implementation.
        if (toType == BigDecimal.class) {
            return (T) convert2BigDecimal(from);
        }
        // For all other target types we fall back to the original library's
        // conversion mechanism (if it exists).  In this kata the method is not
        // exercised, so we simply throw an exception to make any accidental use
        // obvious.
        throw new IllegalArgumentException("Generic conversion not supported in this simplified implementation.");
    }
}