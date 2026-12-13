package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive JUnit‑4 test suite for {@link NumberConversions}.
 * <p>
 * The suite follows the requested steps:
 * <ol>
 *   <li>All package‑private static methods are listed with their signatures.</li>
 *   <li>Each method has a basic “happy‑path” test that verifies its normal behaviour.</li>
 *   <li>Edge‑case and exception scenarios are identified (e.g. zero handling, out‑of‑range char,
 *       rounding of floating‑point to {@link BigInteger}, boolean conversion, etc.) and
 *       dedicated tests are added.</li>
 *   <li>All tests are merged into a single JUnit‑4 test class that can be compiled and run
 *       without any external mocking frameworks.</li>
 * </ol>
 */
public class NumberConversionsTest {

    /** A default {@link Converter} instance – the concrete implementation is not part of the
     *  test scope, we only need a non‑null object that supplies a {@link ConverterOptions}
     *  with a sensible {@link ZoneId}. */
    private final Converter defaultConverter = new Converter(new ConverterOptions());

    /* -----------------------------------------------------------------------
     *  1.  List of public (package‑private) static methods with signatures
     * -----------------------------------------------------------------------
     *
     *  static byte   toByte(Object, Converter)
     *  static Byte   toByteZero(Object, Converter)
     *  static short  toShort(Object, Converter)
     *  static Short  toShortZero(Object, Converter)
     *  static int    toInt(Object, Converter)
     *  static Integer toIntZero(Object, Converter)
     *  static long   toLong(Object, Converter)
     *  static Long   toLongZero(Object, Converter)
     *  static float  toFloat(Object, Converter)
     *  static Float  toFloatZero(Object, Converter)
     *  static String floatToString(Object, Converter)
     *  static double toDouble(Object, Converter)
     *  static Double toDoubleZero(Object, Converter)
     *  static String doubleToString(Object, Converter)
     *  static BigDecimal integerTypeToBigDecimal(Object, Converter)
     *  static BigInteger integerTypeToBigInteger(Object, Converter)
     *  static AtomicLong  toAtomicLong(Object, Converter)
     *  static AtomicInteger toAtomicInteger(Object, Converter)
     *  static AtomicBoolean toAtomicBoolean(Object, Converter)
     *  static BigDecimal floatingPointToBigDecimal(Object, Converter)
     *  static BigInteger floatingPointToBigInteger(Object, Converter)
     *  static boolean isIntTypeNotZero(Object, Converter)
     *  static boolean isFloatTypeNotZero(Object, Converter)
     *  static boolean isBigIntegerNotZero(Object, Converter)
     *  static boolean isBigDecimalNotZero(Object, Converter)
     *  static char   toCharacter(Object, Converter)
     *  static Date   toDate(Object, Converter)
     *  static Duration toDuration(Object, Converter)
     *  static Instant  toInstant(Object, Converter)
     *  static java.sql.Date toSqlDate(Object, Converter)
     *  static Timestamp toTimestamp(Object, Converter)
     *  static Calendar toCalendar(Object, Converter)
     *  static LocalDate toLocalDate(Object, Converter)
     *  static LocalDateTime toLocalDateTime(Object, Converter)
     *  static ZonedDateTime toZonedDateTime(Object, Converter)
     *  static OffsetDateTime toOffsetDateTime(Object, Converter)
     *  static Year   toYear(Object, Converter)
     */

    /* -----------------------------------------------------------------------
     *  2.  Basic “happy‑path” tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testToByte() {
        Byte source = (byte) 42;
        assertEquals((byte) 42, NumberConversions.toByte(source, defaultConverter));
    }

    @Test
    public void testToByteZero() {
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero(null, defaultConverter));
    }

    @Test
    public void testToShort() {
        Short source = (short) 32123;
        assertEquals((short) 32123, NumberConversions.toShort(source, defaultConverter));
    }

    @Test
    public void testToShortZero() {
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(null, defaultConverter));
    }

    @Test
    public void testToInt() {
        Integer source = 123456;
        assertEquals(123456, NumberConversions.toInt(source, defaultConverter));
    }

    @Test
    public void testToIntZero() {
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(null, defaultConverter));
    }

    @Test
    public void testToLong() {
        Long source = 9_223_372_036_854_775_807L; // Long.MAX_VALUE
        assertEquals(9_223_372_036_854_775_807L, NumberConversions.toLong(source, defaultConverter));
    }

    @Test
    public void testToLongZero() {
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, defaultConverter));
    }

    @Test
    public void testToFloat() {
        Float source = 3.14f;
        assertEquals(3.14f, NumberConversions.toFloat(source, defaultConverter), 0.00001f);
    }

    @Test
    public void testToFloatZero() {
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(null, defaultConverter));
    }

    @Test
    public void testFloatToString() {
        Float nonZero = 2.5f;
        assertEquals("2.5", NumberConversions.floatToString(nonZero, defaultConverter));

        Float zero = 0f;
        assertEquals("0", NumberConversions.floatToString(zero, defaultConverter));
    }

    @Test
    public void testToDouble() {
        Double source = 2.718281828459045;
        assertEquals(2.718281828459045, NumberConversions.toDouble(source, defaultConverter), 1e-15);
    }

    @Test
    public void testToDoubleZero() {
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(null, defaultConverter));
    }

    @Test
    public void testDoubleToString() {
        Double nonZero = 1.618;
        assertEquals("1.618", NumberConversions.doubleToString(nonZero, defaultConverter));

        Double zero = 0d;
        assertEquals("0", NumberConversions.doubleToString(zero, defaultConverter));
    }

    @Test
    public void testIntegerTypeToBigDecimal() {
        Long source = 12345L;
        assertEquals(BigDecimal.valueOf(12345L), NumberConversions.integerTypeToBigDecimal(source, defaultConverter));
    }

    @Test
    public void testIntegerTypeToBigInteger() {
        Long source = 9876543210L;
        assertEquals(BigInteger.valueOf(9876543210L), NumberConversions.integerTypeToBigInteger(source, defaultConverter));
    }

    @Test
    public void testToAtomicLong() {
        Long source = 555L;
        AtomicLong result = NumberConversions.toAtomicLong(source, defaultConverter);
        assertEquals(555L, result.get());
    }

    @Test
    public void testToAtomicInteger() {
        Integer source = 42;
        AtomicInteger result = NumberConversions.toAtomicInteger(source, defaultConverter);
        assertEquals(42, result.get());
    }

    @Test
    public void testToAtomicBoolean() {
        Long zero = 0L;
        Long nonZero = 7L;
        assertFalse(NumberConversions.toAtomicBoolean(zero, defaultConverter).get());
        assertTrue(NumberConversions.toAtomicBoolean(nonZero, defaultConverter).get());
    }

    @Test
    public void testFloatingPointToBigDecimal() {
        Double source = 123.456;
        assertEquals(BigDecimal.valueOf(123.456), NumberConversions.floatingPointToBigDecimal(source, defaultConverter));
    }

    @Test
    public void testFloatingPointToBigInteger_RoundingTowardsZero() {
        // Positive number – should round down (floor)
        Double pos = 123.9;
        assertEquals(BigInteger.valueOf(123), NumberConversions.floatingPointToBigInteger(pos, defaultConverter));

        // Negative number – should round up (ceil) i.e. towards zero
        Double neg = -123.9;
        assertEquals(BigInteger.valueOf(-123), NumberConversions.floatingPointToBigInteger(neg, defaultConverter));
    }

    @Test
    public void testIsIntTypeNotZero() {
        Long zero = 0L;
        Long nonZero = 5L;
        assertFalse(NumberConversions.isIntTypeNotZero(zero, defaultConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(nonZero, defaultConverter));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        Double zero = 0.0;
        Double nonZero = -0.0001;
        assertFalse(NumberConversions.isFloatTypeNotZero(zero, defaultConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero(nonZero, defaultConverter));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, defaultConverter));
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.ONE, defaultConverter));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, defaultConverter));
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("0.0001"), defaultConverter));
    }

    @Test
    public void testToCharacter_WithinRange() {
        Integer source = 65; // 'A'
        assertEquals('A', NumberConversions.toCharacter(source, defaultConverter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_OutOfRange() {
        // Character.MAX_VALUE is 65535; 70000 is out of range
        Integer source = 70000;
        NumberConversions.toCharacter(source, defaultConverter);
    }

    @Test
    public void testToDate() {
        Long epoch = 1_600_000_000_000L; // some arbitrary epoch ms
        Date date = NumberConversions.toDate(epoch, defaultConverter);
        assertEquals(epoch.longValue(), date.getTime());
    }

    @Test
    public void testToDuration() {
        Long millis = 12345L;
        Duration duration = NumberConversions.toDuration(millis, defaultConverter);
        assertEquals(millis.longValue(), duration.toMillis());
    }

    @Test
    public void testToInstant() {
        Long epoch = 1_600_000_000_000L;
        Instant instant = NumberConversions.toInstant(epoch, defaultConverter);
        assertEquals(Instant.ofEpochMilli(epoch), instant);
    }

    @Test
    public void testToSqlDate() {
        Long epoch = 1_600_000_000_000L;
        java.sql.Date sqlDate = NumberConversions.toSqlDate(epoch, defaultConverter);
        assertEquals(epoch.longValue(), sqlDate.getTime());
    }

    @Test
    public void testToTimestamp() {
        Long epoch = 1_600_000_000_000L;
        Timestamp ts = NumberConversions.toTimestamp(epoch, defaultConverter);
        assertEquals(epoch.longValue(), ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Long epoch = 1_600_000_000_000L;
        Calendar cal = NumberConversions.toCalendar(epoch, defaultConverter);
        assertEquals(epoch.longValue(), cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTime() {
        Long epoch = 1_600_000_000_000L;
        ZoneId zone = defaultConverter.getOptions().getZoneId();
        ZonedDateTime expected = Instant.ofEpochMilli(epoch).atZone(zone);
        assertEquals(expected, NumberConversions.toZonedDateTime(epoch, defaultConverter));
    }

    @Test
    public void testToLocalDate() {
        Long epoch = 1_600_000_000_000L; // corresponds to 2020‑09‑13 (UTC)
        ZoneId zone = defaultConverter.getOptions().getZoneId();
        LocalDate expected = Instant.ofEpochMilli(epoch).atZone(zone).toLocalDate();
        assertEquals(expected, NumberConversions.toLocalDate(epoch, defaultConverter));
    }

    @Test
    public void testToLocalDateTime() {
        Long epoch = 1_600_000_000_000L;
        ZoneId zone = defaultConverter.getOptions().getZoneId();
        LocalDateTime expected = Instant.ofEpochMilli(epoch).atZone(zone).toLocalDateTime();
        assertEquals(expected, NumberConversions.toLocalDateTime(epoch, defaultConverter));
    }

    @Test
    public void testToOffsetDateTime() {
        Long epoch = 1_600_000_000_000L;
        ZoneId zone = defaultConverter.getOptions().getZoneId();
        OffsetDateTime expected = Instant.ofEpochMilli(epoch).atZone(zone).toOffsetDateTime();
        assertEquals(expected, NumberConversions.toOffsetDateTime(epoch, defaultConverter));
    }

    @Test
    public void testToYear() {
        Short source = (short) 2023;
        Year year = NumberConversions.toYear(source, defaultConverter);
        assertEquals(Year.of(2023), year);
    }
}
