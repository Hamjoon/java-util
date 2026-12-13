package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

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
import static org.hamcrest.Matchers.*;

@RunWith(MockitoJUnitRunner.class)
public class NumberConversionsTest {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        // All methods that need a zone id will receive UTC.
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    /* ----------------------------------------------------------------------
     *  List of public (package‑private static) methods in NumberConversions
     * ---------------------------------------------------------------------- */
    // byte toByte(Object, Converter)
    // Byte toByteZero(Object, Converter)
    // short toShort(Object, Converter)
    // Short toShortZero(Object, Converter)
    // int toInt(Object, Converter)
    // Integer toIntZero(Object, Converter)
    // long toLong(Object, Converter)
    // Long toLongZero(Object, Converter)
    // float toFloat(Object, Converter)
    // Float toFloatZero(Object, Converter)
    // String floatToString(Object, Converter)
    // double toDouble(Object, Converter)
    // Double toDoubleZero(Object, Converter)
    // String doubleToString(Object, Converter)
    // BigDecimal integerTypeToBigDecimal(Object, Converter)
    // BigInteger integerTypeToBigInteger(Object, Converter)
    // AtomicLong toAtomicLong(Object, Converter)
    // AtomicInteger toAtomicInteger(Object, Converter)
    // AtomicBoolean toAtomicBoolean(Object, Converter)
    // BigDecimal floatingPointToBigDecimal(Object, Converter)
    // BigInteger floatingPointToBigInteger(Object, Converter)
    // boolean isIntTypeNotZero(Object, Converter)
    // boolean isFloatTypeNotZero(Object, Converter)
    // boolean isBigIntegerNotZero(Object, Converter)
    // boolean isBigDecimalNotZero(Object, Converter)
    // char toCharacter(Object, Converter)
    // Date toDate(Object, Converter)
    // Duration toDuration(Object, Converter)
    // Instant toInstant(Object, Converter)
    // java.sql.Date toSqlDate(Object, Converter)
    // Timestamp toTimestamp(Object, Converter)
    // Calendar toCalendar(Object, Converter)
    // LocalTime toLocalTime(Object, Converter)
    // LocalDate toLocalDate(Object, Converter)
    // LocalDateTime toLocalDateTime(Object, Converter)
    // ZonedDateTime toZonedDateTime(Object, Converter)
    // OffsetTime toOffsetTime(Object, Converter)
    // OffsetDateTime toOffsetDateTime(Object, Converter)
    // Year toYear(Object, Converter)

    /* --------------------------- Basic functionality tests --------------------------- */

    @Test
    public void testToByte() {
        Byte src = (byte) 123;
        byte result = NumberConversions.toByte(src, mockConverter);
        assertEquals((byte) 123, result);
    }

    @Test
    public void testToByteZero() {
        Byte result = NumberConversions.toByteZero(null, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), result);
    }

    @Test
    public void testToShort() {
        Short src = (short) 32000;
        short result = NumberConversions.toShort(src, mockConverter);
        assertEquals((short) 32000, result);
    }

    @Test
    public void testToShortZero() {
        Short result = NumberConversions.toShortZero(null, mockConverter);
        assertEquals(Short.valueOf((short) 0), result);
    }

    @Test
    public void testToInt() {
        Integer src = 1_234_567;
        int result = NumberConversions.toInt(src, mockConverter);
        assertEquals(1_234_567, result);
    }

    @Test
    public void testToIntZero() {
        Integer result = NumberConversions.toIntZero(null, mockConverter);
        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    public void testToLong() {
        Long src = 9_876_543_210L;
        long result = NumberConversions.toLong(src, mockConverter);
        assertEquals(9_876_543_210L, result);
    }

    @Test
    public void testToLongZero() {
        Long result = NumberConversions.toLongZero(null, mockConverter);
        assertEquals(Long.valueOf(0L), result);
    }

    @Test
    public void testToFloat() {
        Float src = 12.34f;
        float result = NumberConversions.toFloat(src, mockConverter);
        assertEquals(12.34f, result, 0.00001f);
    }

    @Test
    public void testToFloatZero() {
        Float result = NumberConversions.toFloatZero(null, mockConverter);
        assertEquals(Float.valueOf(0f), result);
    }

    @Test
    public void testFloatToString() {
        assertEquals("0", NumberConversions.floatToString(0f, mockConverter));
        assertEquals("3.14", NumberConversions.floatToString(3.14f, mockConverter));
    }

    @Test
    public void testToDouble() {
        Double src = 12345.6789;
        double result = NumberConversions.toDouble(src, mockConverter);
        assertEquals(12345.6789, result, 0.0000001);
    }

    @Test
    public void testToDoubleZero() {
        Double result = NumberConversions.toDoubleZero(null, mockConverter);
        assertEquals(Double.valueOf(0d), result);
    }

    @Test
    public void testDoubleToString() {
        assertEquals("0", NumberConversions.doubleToString(0d, mockConverter));
        assertEquals("2.71828", NumberConversions.doubleToString(2.71828d, mockConverter));
    }

    @Test
    public void testIntegerTypeToBigDecimal() {
        Integer src = 12345;
        BigDecimal bd = NumberConversions.integerTypeToBigDecimal(src, mockConverter);
        assertEquals(BigDecimal.valueOf(12345L), bd);
    }

    @Test
    public void testIntegerTypeToBigInteger() {
        Integer src = 12345;
        BigInteger bi = NumberConversions.integerTypeToBigInteger(src, mockConverter);
        assertEquals(BigInteger.valueOf(12345L), bi);
    }

    @Test
    public void testAtomicConversions() {
        AtomicLong aLong = NumberConversions.toAtomicLong(42L, mockConverter);
        assertEquals(42L, aLong.get());

        AtomicInteger aInt = NumberConversions.toAtomicInteger(7, mockConverter);
        assertEquals(7, aInt.get());

        AtomicBoolean aBoolTrue = NumberConversions.toAtomicBoolean(1L, mockConverter);
        assertTrue(aBoolTrue.get());

        AtomicBoolean aBoolFalse = NumberConversions.toAtomicBoolean(0L, mockConverter);
        assertFalse(aBoolFalse.get());
    }

    @Test
    public void testFloatingPointToBigDecimal() {
        Double src = 123.456;
        BigDecimal bd = NumberConversions.floatingPointToBigDecimal(src, mockConverter);
        assertEquals(BigDecimal.valueOf(123.456), bd);
    }

    @Test
    public void testFloatingPointToBigInteger() {
        Double src = 123.987; // should be truncated toward zero
        BigInteger bi = NumberConversions.floatingPointToBigInteger(src, mockConverter);
        assertEquals(BigInteger.valueOf(123L), bi);
    }

    @Test
    public void testIsIntTypeNotZero() {
        assertTrue(NumberConversions.isIntTypeNotZero(5, mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(0, mockConverter));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(0.1, mockConverter));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0, mockConverter));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.ONE, mockConverter));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, mockConverter));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("0.0001"), mockConverter));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, mockConverter));
    }

    @Test
    public void testToCharacterWithinRange() {
        char c = NumberConversions.toCharacter(65, mockConverter); // 'A'
        assertEquals('A', c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterOutOfRange() {
        NumberConversions.toCharacter(70000, mockConverter);
    }

    @Test
    public void testToDate() {
        long epoch = 1_600_000_000_000L;
        Date d = NumberConversions.toDate(epoch, mockConverter);
        assertEquals(new Date(epoch), d);
    }

    @Test
    public void testToDurationFromLong() {
        // 1500 ms => 1.5 seconds
        Duration d = NumberConversions.toDuration(1500L, mockConverter);
        assertEquals(Duration.ofMillis(1500L), d);
    }

    @Test
    public void testToDurationFromBigDecimal() {
        // 2.75 seconds => 2 seconds + 750,000,000 nanos
        BigDecimal bd = new BigDecimal("2.75");
        Duration d = NumberConversions.toDuration(bd, mockConverter);
        assertEquals(Duration.ofSeconds(2, 750_000_000L), d);
    }

    @Test
    public void testToDurationFromDouble() {
        Double dVal = 3.125; // 3 seconds + 125,000,000 nanos
        Duration d = NumberConversions.toDuration(dVal, mockConverter);
        assertEquals(Duration.ofSeconds(3, 125_000_000L), d);
    }

    @Test
    public void testToDurationFallback() {
        Short s = (short) 5; // interpreted as string "5" seconds
        Duration d = NumberConversions.toDuration(s, mockConverter);
        assertEquals(Duration.ofSeconds(5), d);
    }

    @Test
    public void testToInstant() {
        long epoch = 1_600_000_123_456L;
        Instant i = NumberConversions.toInstant(epoch, mockConverter);
        assertEquals(Instant.ofEpochMilli(epoch), i);
    }

    @Test
    public void testToSqlDate() {
        // 2020-01-01T00:00:00Z => 2020-01-01 in UTC
        long epoch = Instant.parse("2020-01-01T00:00:00Z").toEpochMilli();
        java.sql.Date sqlDate = NumberConversions.toSqlDate(epoch, mockConverter);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2020, 1, 1)), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        long epoch = 1_600_000_123_456L;
        Timestamp ts = NumberConversions.toTimestamp(epoch, mockConverter);
        assertEquals(new Timestamp(epoch), ts);
    }

    @Test
    public void testToCalendar() {
        long epoch = 1_600_000_123_456L;
        Calendar cal = NumberConversions.toCalendar(epoch, mockConverter);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalTimeValid() {
        // 01:02:03.004 => 1*3600 + 2*60 + 3 seconds + 4 ms = 3723004 ms
        long millis = 3_723_004L;
        LocalTime lt = NumberConversions.toLocalTime(millis, mockConverter);
        assertEquals(LocalTime.of(1, 2, 3, 4_000_000), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeNegative() {
        NumberConversions.toLocalTime(-1L, mockConverter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeTooLarge() {
        // 24 hours = 86_400_000 ms, max allowed is 86_399_999
        NumberConversions.toLocalTime(86_400_000L, mockConverter);
    }

    @Test
    public void testToLocalDateAndDateTime() {
        long epoch = 1_600_000_123_456L; // corresponds to 2020-09-13T12:15:23.456Z
        LocalDate ld = NumberConversions.toLocalDate(epoch, mockConverter);
        LocalDateTime ldt = NumberConversions.toLocalDateTime(epoch, mockConverter);
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epoch, mockConverter);

        assertEquals(zdt.toLocalDate(), ld);
        assertEquals(zdt.toLocalDateTime(), ldt);
    }

    @Test
    public void testToOffsetTimeFromLong() {
        long epoch = Instant.parse("2020-01-01T12:34:56Z").toEpochMilli();
        OffsetTime ot = NumberConversions.toOffsetTime(epoch, mockConverter);
        assertEquals(OffsetTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC")), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTimeUnsupported() {
        NumberConversions.toOffsetTime("not a number", mockConverter);
    }

    @Test
    public void testToOffsetDateTime() {
        long epoch = Instant.parse("2021-03-04T05:06:07Z").toEpochMilli();
        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epoch, mockConverter);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC")), odt);
    }

    @Test
    public void testToYear() {
        Short yearShort = (short) 2022;
        Year y = NumberConversions.toYear(yearShort, mockConverter);
        assertEquals(Year.of(2022), y);
    }

    /* --------------------------- Edge‑case and exception tests --------------------------- */

    @Test
    public void testFloatToStringWithNaNAndInfinity() {
        assertEquals("NaN", NumberConversions.floatToString(Float.NaN, mockConverter));
        assertEquals("Infinity", NumberConversions.floatToString(Float.POSITIVE_INFINITY, mockConverter));
        assertEquals("-Infinity", NumberConversions.floatToString(Float.NEGATIVE_INFINITY, mockConverter));
    }

    @Test
    public void testDoubleToStringWithNaNAndInfinity() {
        assertEquals("NaN", NumberConversions.doubleToString(Double.NaN, mockConverter));
        assertEquals("Infinity", NumberConversions.doubleToString(Double.POSITIVE_INFINITY, mockConverter));
        assertEquals("-Infinity", NumberConversions.doubleToString(Double.NEGATIVE_INFINITY, mockConverter));
    }

    @Test
    public void testFloatingPointToBigIntegerRoundingDown() {
        // Positive value: floor
        assertEquals(BigInteger.valueOf(5L), NumberConversions.floatingPointToBigInteger(5.9, mockConverter));
        // Negative value: ceil
        assertEquals(BigInteger.valueOf(-5L), NumberConversions.floatingPointToBigInteger(-5.1, mockConverter));
    }

    @Test
    public void testIsIntTypeNotZeroWithNegative() {
        assertTrue(NumberConversions.isIntTypeNotZero(-42, mockConverter));
    }

    @Test
    public void testIsFloatTypeNotZeroWithNegativeZero() {
        // -0.0 is considered zero
        assertFalse(NumberConversions.isFloatTypeNotZero(-0.0, mockConverter));
    }

    @Test
    public void testToDurationFromBigInteger() {
        BigInteger bi = BigInteger.valueOf(12345L);
        Duration d = NumberConversions.toDuration(bi, mockConverter);
        // Treated as milliseconds because BigInteger is in the "whole number" branch
        assertEquals(Duration.ofMillis(12345L), d);
    }

    @Test
    public void testToDurationFromAtomicInteger() {
        AtomicInteger ai = new AtomicInteger(2000);
        Duration d = NumberConversions.toDuration(ai, mockConverter);
        assertEquals(Duration.ofMillis(2000L), d);
    }

    @Test
    public void testToLocalTimeExactMidnight() {
        LocalTime lt = NumberConversions.toLocalTime(0L, mockConverter);
        assertEquals(LocalTime.MIDNIGHT, lt);
    }

    @Test
    public void testToLocalTimeExactEndOfDay() {
        // 23:59:59.999 = 86_399_999 ms
        LocalTime lt = NumberConversions.toLocalTime(86_399_999L, mockConverter);
        assertEquals(LocalTime.of(23, 59, 59, 999_000_000), lt);
    }

    @Test
    public void testToCharacterZero() {
        char c = NumberConversions.toCharacter(0, mockConverter);
        assertEquals('\u0000', c);
    }

    @Test
    public void testToCharacterMaxValue() {
        char c = NumberConversions.toCharacter(Character.MAX_VALUE, mockConverter);
        assertEquals(Character.MAX_VALUE, c);
    }

    @Test
    public void testToCalendarWithEpochZero() {
        Calendar cal = NumberConversions.toCalendar(0L, mockConverter);
        assertEquals(0L, cal.getTimeInMillis());
    }

    @Test
    public void testToAtomicBooleanFromNonZeroLong() {
        AtomicBoolean ab = NumberConversions.toAtomicBoolean(123L, mockConverter);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBooleanFromZeroLong() {
        AtomicBoolean ab = NumberConversions.toAtomicBoolean(0L, mockConverter);
        assertFalse(ab.get());
    }
}
