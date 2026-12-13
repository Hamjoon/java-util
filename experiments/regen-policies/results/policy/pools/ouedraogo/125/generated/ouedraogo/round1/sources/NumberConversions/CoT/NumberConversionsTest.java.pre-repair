package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class NumberConversionsTest {

    /* ----------------------------------------------------------------------
     *  List of accessible methods (package‑private static) in NumberConversions
     * ---------------------------------------------------------------------- */
    // byte conversions
    // static byte toByte(Object from, Converter converter)
    // static Byte toByteZero(Object from, Converter converter)

    // short conversions
    // static short toShort(Object from, Converter converter)
    // static Short toShortZero(Object from, Converter converter)

    // int conversions
    // static int toInt(Object from, Converter converter)
    // static Integer toIntZero(Object from, Converter converter)

    // long conversions
    // static long toLong(Object from, Converter converter)
    // static Long toLongZero(Object from, Converter converter)

    // float conversions
    // static float toFloat(Object from, Converter converter)
    // static Float toFloatZero(Object from, Converter converter)
    // static String floatToString(Object from, Converter converter)

    // double conversions
    // static double toDouble(Object from, Converter converter)
    // static Double toDoubleZero(Object from, Converter converter)
    // static String doubleToString(Object from, Converter converter)

    // integer → BigDecimal / BigInteger
    // static BigDecimal integerTypeToBigDecimal(Object from, Converter converter)
    // static BigInteger integerTypeToBigInteger(Object from, Converter converter)

    // atomic wrappers
    // static AtomicLong toAtomicLong(Object from, Converter converter)
    // static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // static AtomicBoolean toAtomicBoolean(Object from, Converter converter)

    // floating‑point → BigDecimal / BigInteger
    // static BigDecimal floatingPointToBigDecimal(Object from, Converter converter)
    // static BigInteger floatingPointToBigInteger(Object from, Converter converter)

    // “is not zero” helpers
    // static boolean isIntTypeNotZero(Object from, Converter converter)
    // static boolean isFloatTypeNotZero(Object from, Converter converter)
    // static boolean isBigIntegerNotZero(Object from, Converter converter)
    // static boolean isBigDecimalNotZero(Object from, Converter converter)

    // character conversion
    // static char toCharacter(Object from, Converter converter)

    // date / time conversions
    // static Date toDate(Object from, Converter converter)
    // static Duration toDuration(Object from, Converter converter)
    // static Instant toInstant(Object from, Converter converter)
    // static java.sql.Date toSqlDate(Object from, Converter converter)
    // static Timestamp toTimestamp(Object from, Converter converter)
    // static Calendar toCalendar(Object from, Converter converter)
    // static LocalDate toLocalDate(Object from, Converter converter)
    // static LocalDateTime toLocalDateTime(Object from, Converter converter)
    // static ZonedDateTime toZonedDateTime(Object from, Converter converter)
    // static OffsetDateTime toOffsetDateTime(Object from, Converter converter)

    // year conversion
    // static Year toYear(Object from, Converter converter)

    /* ----------------------------------------------------------------------
     *  Helper – a generic Converter instance with default options.
     * ---------------------------------------------------------------------- */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * ---------------------------------------------------------------------- */

    // -------- byte ----------
    @Test
    public void testToByte() {
        assertEquals((byte) 123, NumberConversions.toByte((byte) 123, defaultConverter()));
        assertEquals((byte) -1, NumberConversions.toByte((short) -1, defaultConverter()));
        assertEquals((byte) 0, NumberConversions.toByte(0, defaultConverter()));
    }

    @Test
    public void testToByteZero() {
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero(null, defaultConverter()));
    }

    // -------- short ----------
    @Test
    public void testToShort() {
        assertEquals((short) 32000, NumberConversions.toShort((short) 32000, defaultConverter()));
        assertEquals((short) -123, NumberConversions.toShort((int) -123, defaultConverter()));
    }

    @Test
    public void testToShortZero() {
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(null, defaultConverter()));
    }

    // -------- int ----------
    @Test
    public void testToInt() {
        assertEquals(42, NumberConversions.toInt(Integer.valueOf(42), defaultConverter()));
        assertEquals(-1, NumberConversions.toInt(Long.valueOf(-1L), defaultConverter()));
    }

    @Test
    public void testToIntZero() {
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(null, defaultConverter()));
    }

    // -------- long ----------
    @Test
    public void testToLong() {
        assertEquals(123456789L, NumberConversions.toLong(Long.valueOf(123456789L), defaultConverter()));
        assertEquals(-1L, NumberConversions.toLong(Integer.valueOf(-1), defaultConverter()));
    }

    @Test
    public void testToLongZero() {
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, defaultConverter()));
    }

    // -------- float ----------
    @Test
    public void testToFloat() {
        assertEquals(3.14f, NumberConversions.toFloat(Float.valueOf(3.14f), defaultConverter()), 0.00001f);
        assertEquals(-2.5f, NumberConversions.toFloat(Double.valueOf(-2.5), defaultConverter()), 0.00001f);
    }

    @Test
    public void testToFloatZero() {
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(null, defaultConverter()));
    }

    @Test
    public void testFloatToString() {
        assertEquals("0", NumberConversions.floatToString(0f, defaultConverter()));
        assertEquals("1.23", NumberConversions.floatToString(1.23f, defaultConverter()));
    }

    // -------- double ----------
    @Test
    public void testToDouble() {
        assertEquals(2.71828, NumberConversions.toDouble(Double.valueOf(2.71828), defaultConverter()), 0.0000001);
        assertEquals(-1.0, NumberConversions.toDouble(Float.valueOf(-1.0f), defaultConverter()), 0.0000001);
    }

    @Test
    public void testToDoubleZero() {
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(null, defaultConverter()));
    }

    @Test
    public void testDoubleToString() {
        assertEquals("0", NumberConversions.doubleToString(0d, defaultConverter()));
        assertEquals("9.99", NumberConversions.doubleToString(9.99, defaultConverter()));
    }

    // -------- integer → BigDecimal / BigInteger ----------
    @Test
    public void testIntegerTypeToBigDecimal() {
        BigDecimal bd = NumberConversions.integerTypeToBigDecimal(Long.valueOf(12345L), defaultConverter());
        assertEquals(BigDecimal.valueOf(12345L), bd);
    }

    @Test
    public void testIntegerTypeToBigInteger() {
        BigInteger bi = NumberConversions.integerTypeToBigInteger(Integer.valueOf(6789), defaultConverter());
        assertEquals(BigInteger.valueOf(6789L), bi);
    }

    // -------- atomic wrappers ----------
    @Test
    public void testToAtomicLong() {
        AtomicLong al = NumberConversions.toAtomicLong(Long.valueOf(555L), defaultConverter());
        assertEquals(555L, al.get());
    }

    @Test
    public void testToAtomicInteger() {
        AtomicInteger ai = NumberConversions.toAtomicInteger(Integer.valueOf(42), defaultConverter());
        assertEquals(42, ai.get());
    }

    @Test
    public void testToAtomicBoolean() {
        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(Long.valueOf(1L), defaultConverter());
        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(Long.valueOf(0L), defaultConverter());
        assertTrue(abTrue.get());
        assertFalse(abFalse.get());
    }

    // -------- floating‑point → BigDecimal / BigInteger ----------
    @Test
    public void testFloatingPointToBigDecimal() {
        BigDecimal bd = NumberConversions.floatingPointToBigDecimal(Double.valueOf(12.34), defaultConverter());
        assertEquals(BigDecimal.valueOf(12.34), bd);
    }

    @Test
    public void testFloatingPointToBigInteger_RoundingPositive() {
        // 12.9 -> floor -> 12
        BigInteger bi = NumberConversions.floatingPointToBigInteger(Double.valueOf(12.9), defaultConverter());
        assertEquals(BigInteger.valueOf(12L), bi);
    }

    @Test
    public void testFloatingPointToBigInteger_RoundingNegative() {
        // -12.3 -> ceil -> -12
        BigInteger bi = NumberConversions.floatingPointToBigInteger(Double.valueOf(-12.3), defaultConverter());
        assertEquals(BigInteger.valueOf(-12L), bi);
    }

    // -------- “is not zero” helpers ----------
    @Test
    public void testIsIntTypeNotZero() {
        assertTrue(NumberConversions.isIntTypeNotZero(Long.valueOf(5L), defaultConverter()));
        assertFalse(NumberConversions.isIntTypeNotZero(Long.valueOf(0L), defaultConverter()));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(Double.valueOf(0.1), defaultConverter()));
        assertFalse(NumberConversions.isFloatTypeNotZero(Double.valueOf(0.0), defaultConverter()));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.ONE, defaultConverter()));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, defaultConverter()));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.TEN, defaultConverter()));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, defaultConverter()));
    }

    // -------- character conversion ----------
    @Test
    public void testToCharacter_ValidRange() {
        char c = NumberConversions.toCharacter(Integer.valueOf(65), defaultConverter());
        assertEquals('A', c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_NegativeThrows() {
        NumberConversions.toCharacter(Integer.valueOf(-1), defaultConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_TooLargeThrows() {
        NumberConversions.toCharacter(Long.valueOf(Character.MAX_VALUE + 1L), defaultConverter());
    }

    // -------- date / time ----------
    @Test
    public void testToDate() {
        long epoch = 1_600_000_000_000L; // arbitrary epoch millis
        Date d = NumberConversions.toDate(Long.valueOf(epoch), defaultConverter());
        assertEquals(epoch, d.getTime());
    }

    @Test
    public void testToDuration() {
        long millis = 12345L;
        Duration dur = NumberConversions.toDuration(Long.valueOf(millis), defaultConverter());
        assertEquals(millis, dur.toMillis());
    }

    @Test
    public void testToInstant() {
        long epoch = 2_000_000_000L;
        Instant instant = NumberConversions.toInstant(Long.valueOf(epoch), defaultConverter());
        assertEquals(epoch, instant.toEpochMilli());
    }

    @Test
    public void testToSqlDate() {
        long epoch = 3_000_000L;
        java.sql.Date sqlDate = NumberConversions.toSqlDate(Long.valueOf(epoch), defaultConverter());
        assertEquals(epoch, sqlDate.getTime());
    }

    @Test
    public void testToTimestamp() {
        long epoch = 4_000_000L;
        Timestamp ts = NumberConversions.toTimestamp(Long.valueOf(epoch), defaultConverter());
        assertEquals(epoch, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        long epoch = 5_555_555L;
        Calendar cal = NumberConversions.toCalendar(Long.valueOf(epoch), defaultConverter());
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTimeAndRelated() {
        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(Long.valueOf(epoch), defaultConverter());
        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());

        LocalDate ld = NumberConversions.toLocalDate(Long.valueOf(epoch), defaultConverter());
        assertEquals(zdt.toLocalDate(), ld);

        LocalDateTime ldt = NumberConversions.toLocalDateTime(Long.valueOf(epoch), defaultConverter());
        assertEquals(zdt.toLocalDateTime(), ldt);

        OffsetDateTime odt = NumberConversions.toOffsetDateTime(Long.valueOf(epoch), defaultConverter());
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    // -------- year ----------
    @Test
    public void testToYear() {
        Year y = NumberConversions.toYear(Short.valueOf((short) 2021), defaultConverter());
        assertEquals(2021, y.getValue());
    }

    /* ----------------------------------------------------------------------
     *  EDGE CASES & EXCEPTION SCENARIOS
     * ---------------------------------------------------------------------- */

    @Test
    public void testFloatingPointToBigInteger_Zero() {
        BigInteger bi = NumberConversions.floatingPointToBigInteger(Double.valueOf(0.0), defaultConverter());
        assertEquals(BigInteger.ZERO, bi);
    }

    @Test
    public void testFloatToString_NegativeZero() {
        // -0.0f should be considered zero by the == comparison
        assertEquals("0", NumberConversions.floatToString(-0.0f, defaultConverter()));
    }

    @Test
    public void testDoubleToString_NegativeZero() {
        // -0.0d should be considered zero by the == comparison
        assertEquals("0", NumberConversions.doubleToString(-0.0d, defaultConverter()));
    }

    @Test
    public void testToCharacter_UpperBoundary() {
        char c = NumberConversions.toCharacter(Integer.valueOf(Character.MAX_VALUE), defaultConverter());
        assertEquals((char) Character.MAX_VALUE, c);
    }

    @Test
    public void testToCharacter_LowerBoundary() {
        char c = NumberConversions.toCharacter(Integer.valueOf(0), defaultConverter());
        assertEquals((char) 0, c);
    }

    @Test(expected = ClassCastException.class)
    public void testToInt_WithNonNumberThrows() {
        // The method casts the argument to Number; a non‑Number should trigger ClassCastException.
        NumberConversions.toInt("not a number", defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimal_WithNonNumberThrows() {
        NumberConversions.integerTypeToBigDecimal("string", defaultConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_JustAboveUpperBoundary() {
        NumberConversions.toCharacter(Integer.valueOf(Character.MAX_VALUE + 1), defaultConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_JustBelowLowerBoundary() {
        NumberConversions.toCharacter(Integer.valueOf(-1), defaultConverter());
    }
}
