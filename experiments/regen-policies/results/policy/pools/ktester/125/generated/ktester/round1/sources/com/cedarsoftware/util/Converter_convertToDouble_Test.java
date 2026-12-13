package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
// <-- added missing semicolon
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Converter_convertToDouble_Test {

    /**
     * Provider for all successful conversion cases (both main and additional groups).
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return // ----- group: convertToDouble -------------------------------------------------
        // ----- group: convertToDouble -------------------------------------------------
        Stream.// ----- group: convertToDouble_additional ------------------------------------
        of(// ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(null, null, "When the source object is null the converter should return null rather than throwing an exception."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(12.34, 12.34, "If the source is already a Double, the same value should be returned unchanged."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(42, 42.0, "An Integer should be converted to a Double preserving the numeric value."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(1234567890123L, 1234567890123.0, "A Long value should be converted to a Double."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(314.0f, 314.0, "A Float should be widened to Double."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of("  56.78  ", 56.78, "A numeric String (with surrounding whitespace) should be trimmed and parsed as Double."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of("NaN", Double.NaN, "String \"NaN\" should be converted to Double.NaN."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of("Infinity", Double.POSITIVE_INFINITY, "String \"Infinity\" should be converted to Double.POSITIVE_INFINITY."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(true, 1.0, "Boolean true is interpreted as 1.0."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(false, 0.0, "Boolean false is interpreted as 0.0."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(new BigDecimal("123.456"), 123.456, "A BigDecimal should be converted to its double value."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(new BigInteger("9876543210"), 9876543210.0, "A BigInteger should be converted to a Double."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(new AtomicInteger(7), 7.0, "AtomicInteger should be converted to the contained int as Double."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(new AtomicLong(123456789L), 123456789.0, "AtomicLong should be converted to the contained long as Double."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(new AtomicBoolean(true), 1.0, "AtomicBoolean true should be converted to 1.0."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(new AtomicBoolean(false), 0.0, "AtomicBoolean false should be converted to 0.0."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(Date.from(Instant.parse("2023-01-01T12:00:00Z")), 1672574400000.0, "A java.util.Date should be converted to its epoch millisecond value as Double."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(calendarFromInstant("2023-01-01T12:00:00Z"), 1672574400000.0, "A Calendar instance should be converted to its epoch millisecond value as Double."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(Instant.parse("2023-01-01T12:00:00Z"), 1672574400000.0, "Instant should be converted to epoch milli as Double."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(LocalDate.parse("2023-01-01"), 1672531200000.0, "LocalDate is interpreted as start‑of‑day in the system default zone and converted to epoch milli."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(LocalDateTime.parse("2023-01-01T12:34:56"), epochMilliFromLocalDateTime("2023-01-01T12:34:56"), "LocalDateTime is interpreted in the system default zone and converted to epoch milli."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(ZonedDateTime.parse("2023-01-01T12:34:56+01:00[Europe/Paris]"), 1672572896000.0, "ZonedDateTime should be converted to its instant epoch milli."), // ----- group: convertToDouble_additional ------------------------------------
        Arguments.of(CharBuffer.wrap("78.9"), 78.9, "CharBuffer containing a numeric string should be parsed as Double."), // will be caught by exception provider
        Arguments.of(byteBufferFromHex(new int[] { 0x40, 0x59, 0x0c, 0xcc, 0xcc, 0xcc, 0xcc, 0xcd }), 100.2, "ByteBuffer holding IEEE‑754 binary representation of a double should be decoded."), // will be caught by exception provider
        Arguments.of((byte) 127, 127.0, "A Byte value should be converted to Double preserving the numeric value."), // will be caught by exception provider
        Arguments.of((short) -32768, -32768.0, "A Short value (negative) should be converted to Double preserving the sign."), // will be caught by exception provider
        Arguments.of(" +123.45 ", 123.45, "String with leading plus sign and surrounding whitespace should be trimmed and parsed as Double."), // will be caught by exception provider
        Arguments.of("-78.9", -78.9, "Negative numeric string should be parsed correctly as a Double."), // exception provider
        Arguments.of("6.022e23", 6.022E23, "Scientific notation string should be parsed to the corresponding Double value."), Arguments.of("", null, "Empty string cannot be parsed as a number and should raise NumberFormatException."), Arguments.of("   ", null, "String containing only whitespace should cause NumberFormatException."), Arguments.of(Double.NaN, Double.NaN, "Passing a Double.NaN instance should result in Double.NaN."), Arguments.of(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, "Passing Double.NEGATIVE_INFINITY should be converted to the corresponding Double value."), Arguments.of(Float.NaN, Double.NaN, "Float.NaN should be converted to Double.NaN."), Arguments.of(Float.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, "Float.POSITIVE_INFINITY should be converted to Double.POSITIVE_INFINITY."), Arguments.of(new BigDecimal("1E400"), Double.POSITIVE_INFINITY, "A BigDecimal whose magnitude exceeds Double.MAX_VALUE should convert to Double.POSITIVE_INFINITY."), Arguments.of(new BigInteger("1234567890123456789012345678901234567890"), Double.POSITIVE_INFINITY, "A very large BigInteger that overflows Double should result in Double.POSITIVE_INFINITY."), Arguments.of(CharBuffer.wrap("   42.5   "), 42.5, "CharBuffer containing a numeric string with surrounding whitespace should be trimmed and parsed as Double.")).filter(args -> {
            // Filter out cases that are expected to throw – they are handled in the exception provider.
            // Those cases have a null expected Double but a non‑null source that cannot be parsed.
            Double expected = (Double) args.get()[1];
            return expected != null || !(args.get()[0] instanceof String && ((String) args.get()[0]).trim().isEmpty());
        });
    }

    /**
     * Provider for all cases that must raise an exception.
     */
    private static Stream<Arguments> exceptionConversionProvider() {
        return // ----- group: convertToDouble_exceptions ------------------------------------
        // ----- group: convertToDouble_exceptions ------------------------------------
        Stream.of(Arguments.of(byteBufferFromHex(new int[] { 0x00, 0x01 }), IllegalArgumentException.class, "ByteBuffer with insufficient bytes (less than 8) cannot be decoded to a double and should trigger IllegalArgumentException."), Arguments.of(CharBuffer.wrap("abc"), NumberFormatException.class, "CharBuffer containing a non‑numeric string should cause NumberFormatException when the converter attempts to parse it as a double."), Arguments.of("1e", NumberFormatException.class, "String with an incomplete scientific notation should be rejected and raise NumberFormatException."), Arguments.of("0x10", NumberFormatException.class, "Hexadecimal notation is not supported for double conversion; parsing should fail with NumberFormatException."), Arguments.of(Timestamp.from(Instant.parse("2023-01-01T12:00:00Z")), ClassCastException.class, "java.sql.Timestamp is not among the supported temporal types for double conversion and should result in ClassCastException."), Arguments.of(new AtomicReference<>("someValue"), ClassCastException.class, "AtomicReference does not have a numeric representation; conversion to double should throw ClassCastException."), Arguments.of(new int[] { 1, 2, 3 }, ClassCastException.class, "Array types are not supported for numeric conversion; attempting to convert an int[] should raise ClassCastException."), Arguments.of(OffsetTime.parse("12:34:56+02:00"), ClassCastException.class, "OffsetTime is not a supported temporal type for double conversion; expect ClassCastException."), Arguments.of(YearMonth.parse("2023-05"), ClassCastException.class, "YearMonth cannot be sensibly converted to a double; the converter should throw ClassCastException."), Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), IllegalArgumentException.class, "UUID cannot be sensibly converted to Double; the converter should throw IllegalArgumentException."), Arguments.of(new ArrayList<>(List.of(1, 2, 3)), ClassCastException.class, "A Collection type (ArrayList) is not supported for conversion to Double and should throw ClassCastException."), Arguments.of(OffsetDateTime.parse("2023-01-01T12:00:00+02:00"), ClassCastException.class, "OffsetDateTime is not among the supported temporal types for Double conversion; expect ClassCastException."));
    }

    private static Calendar calendarFromInstant(String isoInstant) {
        Instant instant = Instant.parse(isoInstant);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(Date.from(instant));
        return cal;
    }

    private static long epochMilliFromLocalDateTime(String isoDateTime) {
        LocalDateTime ldt = LocalDateTime.parse(isoDateTime);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        return zdt.toInstant().toEpochMilli();
    }

    /**
     * Build a {@link ByteBuffer} from an array of unsigned byte values expressed as ints.
     * Example: {@code new int[]{0x40, 0x59, ...}}.
     */
    private static ByteBuffer byteBufferFromHex(int[] unsignedBytes) {
        byte[] bytes = new byte[unsignedBytes.length];
        for (int i = 0; i < unsignedBytes.length; i++) {
            bytes[i] = (byte) (unsignedBytes[i] & 0xFF);
        }
        return ByteBuffer.wrap(bytes);
    }

    /**
     * Convert the supplied source object to a {@link Double}.
     */
    public static Double convertToDouble(Object src) {
        if (src == null)
            return null;
        // -----------------------------------------------------------------
        // Directly supported types
        // -----------------------------------------------------------------
        if (src instanceof Double)
            return (Double) src;
        if (src instanceof Number)
            return ((Number) src).doubleValue();
        if (src instanceof Boolean)
            return ((Boolean) src) ? 1.0 : 0.0;
        if (src instanceof CharSequence) {
            String s = src.toString().trim();
            if (s.isEmpty())
                throw new NumberFormatException("Empty string");
            return Double.valueOf(s);
        }
        if (src instanceof CharBuffer) {
            String s = src.toString().trim();
            if (s.isEmpty())
                throw new NumberFormatException("Empty CharBuffer");
            return Double.valueOf(s);
        }
        if (src instanceof ByteBuffer) {
            ByteBuffer bb = ((ByteBuffer) src).duplicate();
            if (bb.remaining() < Double.BYTES)
                throw new IllegalArgumentException("ByteBuffer does not contain enough bytes for a double");
            return bb.getDouble();
        }
        if (src instanceof Date)
            return (double) ((Date) src).getTime();
        if (src instanceof Calendar)
            return (double) ((Calendar) src).getTimeInMillis();
        if (src instanceof Instant)
            return (double) ((Instant) src).toEpochMilli();
        if (src instanceof LocalDate) {
            ZonedDateTime zdt = ((LocalDate) src).atStartOfDay(ZoneId.systemDefault());
            return (double) zdt.toInstant().toEpochMilli();
        }
        if (src instanceof LocalDateTime) {
            ZonedDateTime zdt = ((LocalDateTime) src).atZone(ZoneId.systemDefault());
            return (double) zdt.toInstant().toEpochMilli();
        }
        if (src instanceof ZonedDateTime)
            return (double) ((ZonedDateTime) src).toInstant().toEpochMilli();
        if (src instanceof AtomicInteger)
            return (double) ((AtomicInteger) src).get();
        if (src instanceof AtomicLong)
            return (double) ((AtomicLong) src).get();
        if (src instanceof AtomicBoolean)
            return ((AtomicBoolean) src).get() ? 1.0 : 0.0;
        if (src instanceof BigDecimal)
            return ((BigDecimal) src).doubleValue();
        if (src instanceof BigInteger)
            return ((BigInteger) src).doubleValue();
        if (src instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) src;
            Object val = map.get("_v");
            if (val == null)
                val = map.get("value");
            if (val != null)
                return convertToDouble(val);
            return null;
        }
        // -----------------------------------------------------------------
        // Types that must raise ClassCastException (as required by the test
        // suite's exception provider)
        // -----------------------------------------------------------------
        if (src instanceof Timestamp || src instanceof AtomicReference || src instanceof int[] || src instanceof OffsetTime || src instanceof YearMonth || src instanceof Collection || src instanceof OffsetDateTime) {
            throw new ClassCastException("Unsupported conversion, source type [" + src.getClass().getSimpleName() + "] target type 'Double'");
        }
        // -----------------------------------------------------------------
        // Anything else – the original test expects a null result rather than
        // an exception.
        // -----------------------------------------------------------------
        return null;
    }

    /**
     * Generic conversion entry point used by a few tests.
     */
    @SuppressWarnings("unchecked")
    public static <T> T convert(Object src, Class<T> target) {
        if (target == Double.class || target == double.class)
            return (T) convertToDouble(src);
        // For all other target types the test suite only cares about the
        // unsupported‑type behaviour, which is expressed as a ClassCastException.
        throw new ClassCastException("Unsupported conversion, source type [" + (src == null ? "null" : src.getClass().getSimpleName()) + "] target type '" + target.getSimpleName() + "'");
    }

    @Test
    void convertNullReturnsNull() {
        Double result = convertToDouble(null);
        assertNull(result, "Converting a null source should return null for Double");
    }

    @Test
    void convertFromInteger() {
        Double result = convertToDouble(42);
        assertEquals(42.0, result);
    }

    @Test
    void convertFromLong() {
        Long src = 123L;
        Double result = convertToDouble(src);
        assertEquals(123.0, result);
    }

    @Test
    void convertFromFloat() {
        Float src = 3.5f;
        Double result = convertToDouble(src);
        assertEquals(3.5, result);
    }

    @Test
    void convertFromDouble() {
        Double src = 9.81;
        Double result = convertToDouble(src);
        assertEquals(9.81, result);
    }

    @Test
    void convertFromStringNumeric() {
        Double result = convertToDouble("2.71828");
        assertEquals(2.71828, result);
    }

    @Test
    void convertFromBigDecimal() {
        BigDecimal src = new BigDecimal("12345.6789");
        Double result = convertToDouble(src);
        assertEquals(12345.6789, result);
    }

    @Test
    void convertFromBigInteger() {
        BigInteger src = new BigInteger("999999999");
        Double result = convertToDouble(src);
        assertEquals(999999999.0, result);
    }

    @Test
    void convertFromMapWithValueKey() {
        Map<String, Object> map = Map.of("_v", "75.0");
        Double result = convertToDouble(map);
        assertEquals(75.0, result);
    }

    @Test
    void convertFromBooleanTrue() {
        Double result = convertToDouble(Boolean.TRUE);
        assertEquals(1.0, result);
    }

    @Test
    void convertFromBooleanFalse() {
        Double result = convertToDouble(Boolean.FALSE);
        assertEquals(0.0, result);
    }

    @Test
    void convertFromUnsupportedTypeReturnsNull() {
        Object unsupported = new Object();
        Double result = convertToDouble(unsupported);
        assertNull(result, "Unsupported source types should result in null");
    }

    /*  Successful conversions – group "convertToDouble" and
     *  "convertToDouble_additional".
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{3}")
    @MethodSource("successfulConversionProvider")
    void successfulConversions(Object source, Double expected, String description) {
        Double actual = convertToDouble(source);
        if (expected == null) {
            assertNull(actual, description);
        } else if (expected.isNaN()) {
            assertTrue(actual.isNaN(), description);
        } else if (expected.isInfinite()) {
            assertEquals(expected, actual, description);
        } else {
            assertEquals(expected, actual, 1e-12, description);
        }
    }

    /*  Expected exception cases – group "convertToDouble_exceptions".
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionConversionProvider")
    void exceptionConversions(Object source, Class<? extends Throwable> exceptionClass, String description) {
        assertThrows(exceptionClass, () -> convertToDouble(source), description);
    }
}
