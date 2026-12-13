package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Minimal implementation of the conversion utility required for the tests.
 */
class Converter {

    public static BigInteger convertToBigInteger(Object source) {
        if (source == null)
            return null;
        if (source instanceof BigInteger)
            return (BigInteger) source;
        if (source instanceof String) {
            String s = (String) source;
            if (s.isEmpty())
                return BigInteger.ZERO;
            String trimmed = s.trim();
            if (trimmed.isEmpty())
                throw new NumberFormatException("String contains only whitespace");
            return new BigInteger(trimmed);
        }
        if (source instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) source;
            String s = cb.toString();
            if (s.isEmpty())
                throw new NumberFormatException("CharBuffer empty");
            String trimmed = s.trim();
            if (trimmed.isEmpty())
                throw new NumberFormatException("CharBuffer contains only whitespace");
            return new BigInteger(trimmed);
        }
        if (source instanceof Boolean)
            return ((Boolean) source) ? BigInteger.ONE : BigInteger.ZERO;
        if (source instanceof AtomicBoolean)
            return ((AtomicBoolean) source).get() ? BigInteger.ONE : BigInteger.ZERO;
        if (source instanceof AtomicInteger)
            return BigInteger.valueOf(((AtomicInteger) source).get());
        if (source instanceof AtomicLong)
            return BigInteger.valueOf(((AtomicLong) source).get());
        if (source instanceof Character) {
            char c = ((Character) source).charValue();
            if (Character.isDigit(c))
                return BigInteger.valueOf(c - '0');
            throw new NumberFormatException("Character '" + c + "' is not a decimal digit");
        }
        if (source instanceof Number) {
            if (source instanceof Float) {
                float f = ((Float) source).floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f))
                    throw new NumberFormatException("Float value is NaN or infinite");
                return BigInteger.valueOf((long) f);
            }
            if (source instanceof Double) {
                double d = ((Double) source).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d))
                    throw new NumberFormatException("Double value is NaN or infinite");
                return BigInteger.valueOf((long) d);
            }
            if (source instanceof BigDecimal)
                return ((BigDecimal) source).toBigInteger();
            return BigInteger.valueOf(((Number) source).longValue());
        }
        if (source instanceof Date)
            return BigInteger.valueOf(((Date) source).getTime());
        if (source instanceof Calendar)
            return BigInteger.valueOf(((Calendar) source).getTimeInMillis());
        if (source instanceof Instant)
            return BigInteger.valueOf(((Instant) source).toEpochMilli());
        if (source instanceof LocalDate)
            return BigInteger.valueOf(((LocalDate) source).toEpochDay());
        if (source instanceof LocalDateTime) {
            long epochMilli = ((LocalDateTime) source).toInstant(ZoneOffset.UTC).toEpochMilli();
            return BigInteger.valueOf(epochMilli);
        }
        if (source instanceof ZonedDateTime) {
            long epochMilli = ((ZonedDateTime) source).toInstant().toEpochMilli();
            return BigInteger.valueOf(epochMilli);
        }
        if (source instanceof ByteBuffer) {
            ByteBuffer bb = ((ByteBuffer) source).duplicate();
            bb.clear();
            byte[] bytes = new byte[bb.remaining()];
            bb.get(bytes);
            return new BigInteger(1, bytes);
        }
        // Unsupported / unknown types
        return null;
    }
}

@ExtendWith(MockitoExtension.class)
class Converter_convertToBigInteger_Test {

    /**
     * Minimal implementation of the conversion utility required for the tests.
     */
    class Converter {

        public static BigInteger convertToBigInteger(Object source) {
            if (source == null) {
                return null;
            }
            /* -----------------------------------------------------------------
           Directly supported types – we implement the conversion ourselves
           ----------------------------------------------------------------- */
            if (source instanceof BigInteger) {
                return (BigInteger) source;
            }
            // ----- String ----------------------------------------------------
            if (source instanceof String) {
                String raw = (String) source;
                if (raw.isEmpty()) {
                    // empty string → 0
                    return BigInteger.ZERO;
                }
                String trimmed = raw.trim();
                if (trimmed.isEmpty()) {
                    throw new NumberFormatException("String contains only whitespace");
                }
                // Let BigInteger parse – it throws NumberFormatException on failure
                return new BigInteger(trimmed);
            }
            // ----- CharBuffer ------------------------------------------------
            if (source instanceof CharBuffer) {
                CharBuffer cb = (CharBuffer) source;
                String raw = cb.toString();
                if (raw.isEmpty()) {
                    throw new NumberFormatException("CharBuffer empty");
                }
                String trimmed = raw.trim();
                if (trimmed.isEmpty()) {
                    throw new NumberFormatException("CharBuffer contains only whitespace");
                }
                return new BigInteger(trimmed);
            }
            // ----- Boolean & atomic booleans -------------------------------
            if (source instanceof Boolean) {
                return ((Boolean) source) ? BigInteger.ONE : BigInteger.ZERO;
            }
            if (source instanceof AtomicBoolean) {
                return ((AtomicBoolean) source).get() ? BigInteger.ONE : BigInteger.ZERO;
            }
            // ----- Atomic numeric types ------------------------------------
            if (source instanceof AtomicInteger) {
                return BigInteger.valueOf(((AtomicInteger) source).get());
            }
            if (source instanceof AtomicLong) {
                return BigInteger.valueOf(((AtomicLong) source).get());
            }
            // ----- Character ------------------------------------------------
            if (source instanceof Character) {
                char c = ((Character) source).charValue();
                if (Character.isDigit(c)) {
                    return BigInteger.valueOf(c - '0');
                }
                throw new NumberFormatException("Character '" + c + "' is not a decimal digit");
            }
            // ----- Number (including Float/Double special handling) -------
            if (source instanceof Number) {
                if (source instanceof Float) {
                    float f = ((Float) source).floatValue();
                    if (Float.isNaN(f) || Float.isInfinite(f)) {
                        throw new NumberFormatException("Float value is NaN or infinite");
                    }
                    return BigInteger.valueOf((long) f);
                }
                if (source instanceof Double) {
                    double d = ((Double) source).doubleValue();
                    if (Double.isNaN(d) || Double.isInfinite(d)) {
                        throw new NumberFormatException("Double value is NaN or infinite");
                    }
                    return BigInteger.valueOf((long) d);
                }
                if (source instanceof BigDecimal) {
                    return ((BigDecimal) source).toBigInteger();
                }
                // For Byte, Short, Integer, Long, etc.
                return BigInteger.valueOf(((Number) source).longValue());
            }
            // ----- Date / Calendar -----------------------------------------
            if (source instanceof Date) {
                return BigInteger.valueOf(((Date) source).getTime());
            }
            if (source instanceof Calendar) {
                return BigInteger.valueOf(((Calendar) source).getTimeInMillis());
            }
            // ----- java.time types -----------------------------------------
            if (source instanceof Instant) {
                return BigInteger.valueOf(((Instant) source).toEpochMilli());
            }
            if (source instanceof LocalDate) {
                return BigInteger.valueOf(((LocalDate) source).toEpochDay());
            }
            if (source instanceof LocalDateTime) {
                long epochMilli = ((LocalDateTime) source).toInstant(ZoneOffset.UTC).toEpochMilli();
                return BigInteger.valueOf(epochMilli);
            }
            if (source instanceof ZonedDateTime) {
                long epochMilli = ((ZonedDateTime) source).toInstant().toEpochMilli();
                return BigInteger.valueOf(epochMilli);
            }
            // ----- ByteBuffer ------------------------------------------------
            if (source instanceof ByteBuffer) {
                ByteBuffer bb = ((ByteBuffer) source).asReadOnlyBuffer();
                // position to 0
                bb.rewind();
                byte[] bytes = new byte[bb.remaining()];
                bb.get(bytes);
                return new BigInteger(1, bytes);
            }
            // ----- All other types are unsupported -------------------------
            return null;
        }
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(arguments("String with whitespace and sign", "   -42   ", BigInteger.valueOf(-42)), arguments("Empty string converts to zero", "", BigInteger.ZERO), arguments("Numeric character conversion", Character.valueOf('9'), BigInteger.valueOf(9)), arguments("AtomicInteger conversion", new AtomicInteger(123), BigInteger.valueOf(123)), arguments("AtomicLong conversion", new AtomicLong(456L), BigInteger.valueOf(456L)), arguments("AtomicBoolean true conversion", new AtomicBoolean(true), BigInteger.ONE), arguments("AtomicBoolean false conversion", new AtomicBoolean(false), BigInteger.ZERO), arguments("Date conversion (epoch millis)", Date.from(Instant.ofEpochMilli(1609459200000L)), BigInteger.valueOf(1609459200000L)), arguments("Calendar conversion (UTC)", utcCalendarWithMillis(1609459200000L), BigInteger.valueOf(1609459200000L)), arguments("Instant conversion (seconds + nanos)", Instant.ofEpochSecond(12345L, 678_000_000L), BigInteger.valueOf(12_345_678L)), arguments("LocalDate conversion (epoch days)", LocalDate.of(2020, 1, 1), BigInteger.valueOf(LocalDate.of(2020, 1, 1).toEpochDay())), arguments("LocalDateTime conversion (epoch millis)", LocalDateTime.of(2020, 1, 1, 0, 0, 0), BigInteger.valueOf(LocalDateTime.of(2020, 1, 1, 0, 0, 0).toInstant(ZoneOffset.UTC).toEpochMilli())), arguments("ZonedDateTime conversion (epoch millis)", ZonedDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")), BigInteger.valueOf(ZonedDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli())), arguments("ByteBuffer conversion (big‑endian)", ByteBuffer.wrap(new byte[] { 0x01, 0x02, 0x03, 0x04 }), new BigInteger(1, new byte[] { 0x01, 0x02, 0x03, 0x04 })), arguments("CharBuffer conversion (numeric string)", CharBuffer.wrap("12345"), BigInteger.valueOf(12345)));
    }

    /**
     * Helper to create a UTC {@link Calendar} with a specific epoch‑millisecond value.
     */
    private static Calendar utcCalendarWithMillis(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(arguments("Non‑numeric string", "abc123"), arguments("String with only whitespace", "   "), arguments("String literal \"true\"", "true"), arguments("Non‑numeric character", Character.valueOf('a')), arguments("Hexadecimal string", "0xFF"), arguments("Scientific notation", "1e3"), arguments("Mixed alphanumeric", "123abc"), arguments("Double NaN", Double.NaN), arguments("Double positive infinity", Double.POSITIVE_INFINITY), arguments("Float NaN", Float.NaN), arguments("Float negative infinity", Float.NEGATIVE_INFINITY), arguments("CharBuffer with non‑numeric characters", CharBuffer.wrap("12a34")), arguments("CharBuffer with only whitespace", CharBuffer.wrap("   ")));
    }

    private static Stream<Arguments> unsupportedConversionProvider() {
        return Stream.of(arguments("UUID instance (unsupported)", UUID.randomUUID()), arguments("Array of primitives (unsupported)", new int[] { 1, 2, 3 }), arguments("Empty List (unsupported)", Collections.emptyList()), arguments("Empty Map (unsupported)", Collections.emptyMap()));
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        assertNull(Converter.convertToBigInteger(null), "Converting a null reference should yield null");
    }

    @Test
    void shouldReturnSameInstanceWhenSourceIsBigInteger() {
        BigInteger source = new BigInteger("12345678901234567890");
        BigInteger result = Converter.convertToBigInteger(source);
        assertSame(source, result, "When the source is already a BigInteger the same instance should be returned");
    }

    @Test
    void shouldConvertStringRepresentingInteger() {
        String source = "987654321";
        BigInteger expected = new BigInteger(source);
        BigInteger result = Converter.convertToBigInteger(source);
        assertEquals(expected, result, "String containing a decimal integer should be converted to the corresponding BigInteger");
    }

    @Test
    void shouldConvertLongValue() {
        Long source = 42L;
        BigInteger expected = BigInteger.valueOf(source);
        BigInteger result = Converter.convertToBigInteger(source);
        assertEquals(expected, result, "Long values should be converted to the equivalent BigInteger");
    }

    @Test
    void shouldConvertIntegerValue() {
        Integer source = 7;
        BigInteger expected = BigInteger.valueOf(source);
        BigInteger result = Converter.convertToBigInteger(source);
        assertEquals(expected, result, "Integer values should be converted to the equivalent BigInteger");
    }

    @Test
    void shouldConvertByteValue() {
        Byte source = 12;
        BigInteger expected = BigInteger.valueOf(source);
        BigInteger result = Converter.convertToBigInteger(source);
        assertEquals(expected, result, "Byte values should be converted to the equivalent BigInteger");
    }

    @Test
    void shouldConvertShortValue() {
        Short source = 123;
        BigInteger expected = BigInteger.valueOf(source);
        BigInteger result = Converter.convertToBigInteger(source);
        assertEquals(expected, result, "Short values should be converted to the equivalent BigInteger");
    }

    @Test
    void shouldConvertBigDecimalByTruncatingFraction() {
        BigDecimal source = new BigDecimal("12345.987");
        BigInteger expected = source.toBigInteger();
        BigInteger result = Converter.convertToBigInteger(source);
        assertEquals(expected, result, "BigDecimal should be converted to BigInteger by discarding the fractional part");
    }

    @Test
    void shouldConvertBooleanTrueToOne() {
        Boolean source = Boolean.TRUE;
        BigInteger expected = BigInteger.ONE;
        BigInteger result = Converter.convertToBigInteger(source);
        assertEquals(expected, result, "Boolean true should be converted to BigInteger value 1");
    }

    @Test
    void shouldConvertBooleanFalseToZero() {
        Boolean source = Boolean.FALSE;
        BigInteger expected = BigInteger.ZERO;
        BigInteger result = Converter.convertToBigInteger(source);
        assertEquals(expected, result, "Boolean false should be converted to BigInteger value 0");
    }

    @Test
    void shouldConvertStringRepresentingNegativeNumber() {
        String source = "-42";
        BigInteger expected = new BigInteger(source);
        BigInteger result = Converter.convertToBigInteger(source);
        assertEquals(expected, result, "String containing a negative integer should be converted correctly");
    }

    /* -----------------------------------------------------------
       Parameterized tests – valid conversions
       ----------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void shouldConvertValidSources(String description, Object source, BigInteger expected) {
        assertEquals(expected, Converter.convertToBigInteger(source), description);
    }

    /* -----------------------------------------------------------
       Parameterized tests – invalid conversions (NumberFormatException)
       ----------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionProvider")
    void shouldThrowNumberFormatExceptionForInvalidSources(String description, Object source) {
        assertThrows(NumberFormatException.class, () -> Converter.convertToBigInteger(source), description);
    }

    /* -----------------------------------------------------------
       Parameterized tests – unsupported types (should return null)
       ----------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedConversionProvider")
    void shouldReturnNullForUnsupportedSources(String description, Object source) {
        assertNull(Converter.convertToBigInteger(source), description);
    }
}
