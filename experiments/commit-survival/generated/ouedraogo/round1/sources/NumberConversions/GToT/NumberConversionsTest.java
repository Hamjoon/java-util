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

    // Helper to create a minimal Converter with default options.
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /* ---------------------------------------------------------------------- */
    /* Basic conversion tests (happy path)                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToByte() {
        Byte expected = (byte) 123;
        assertEquals(expected.byteValue(), NumberConversions.toByte(expected, CONVERTER));
    }

    @Test
    public void testToByteZero() {
        // Input value is irrelevant – method always returns zero.
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero("any", CONVERTER));
    }

    @Test
    public void testToShort() {
        Short src = (short) 32000;
        assertEquals(src.shortValue(), NumberConversions.toShort(src, CONVERTER));
    }

    @Test
    public void testToShortZero() {
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero("ignored", CONVERTER));
    }

    @Test
    public void testToInt() {
        Integer src = 123456;
        assertEquals(src.intValue(), NumberConversions.toInt(src, CONVERTER));
    }

    @Test
    public void testToIntZero() {
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero("blah", CONVERTER));
    }

    @Test
    public void testToLong() {
        Long src = 9876543210L;
        assertEquals(src.longValue(), NumberConversions.toLong(src, CONVERTER));
    }

    @Test
    public void testToLongZero() {
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero("x", CONVERTER));
    }

    @Test
    public void testToFloat() {
        Float src = 12.34f;
        assertEquals(src.floatValue(), NumberConversions.toFloat(src, CONVERTER), 0f);
    }

    @Test
    public void testToFloatZero() {
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero("y", CONVERTER));
    }

    @Test
    public void testFloatToString() {
        assertEquals("0", NumberConversions.floatToString(0f, CONVERTER));
        assertEquals("3.14", NumberConversions.floatToString(3.14f, CONVERTER));
    }

    @Test
    public void testToDouble() {
        Double src = 12345.6789;
        assertEquals(src.doubleValue(), NumberConversions.toDouble(src, CONVERTER), 0d);
    }

    @Test
    public void testToDoubleZero() {
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero("z", CONVERTER));
    }

    @Test
    public void testDoubleToString() {
        assertEquals("0", NumberConversions.doubleToString(0d, CONVERTER));
        assertEquals("2.718", NumberConversions.doubleToString(2.718, CONVERTER));
    }

    @Test
    public void testIntegerTypeToBigDecimal() {
        Long src = 123456789L;
        BigDecimal expected = BigDecimal.valueOf(src);
        assertEquals(expected, NumberConversions.integerTypeToBigDecimal(src, CONVERTER));
    }

    @Test
    public void testIntegerTypeToBigInteger() {
        Long src = 987654321L;
        BigInteger expected = BigInteger.valueOf(src);
        assertEquals(expected, NumberConversions.integerTypeToBigInteger(src, CONVERTER));
    }

    @Test
    public void testToAtomicLong() {
        Long src = 42L;
        AtomicLong al = NumberConversions.toAtomicLong(src, CONVERTER);
        assertEquals(src.longValue(), al.get());
    }

    @Test
    public void testToAtomicInteger() {
        Integer src = 42;
        AtomicInteger ai = NumberConversions.toAtomicInteger(src, CONVERTER);
        assertEquals(src.intValue(), ai.get());
    }

    @Test
    public void testToAtomicBoolean() {
        assertFalse(NumberConversions.toAtomicBoolean(0L, CONVERTER).get());
        assertTrue(NumberConversions.toAtomicBoolean(5L, CONVERTER).get());
    }

    @Test
    public void testFloatingPointToBigDecimal() {
        Double src = 123.456;
        BigDecimal expected = BigDecimal.valueOf(src);
        assertEquals(expected, NumberConversions.floatingPointToBigDecimal(src, CONVERTER));
    }

    @Test
    public void testFloatingPointToBigInteger_Positive() {
        Double src = 123.9; // floor => 123
        BigInteger expected = BigInteger.valueOf(123);
        assertEquals(expected, NumberConversions.floatingPointToBigInteger(src, CONVERTER));
    }

    @Test
    public void testFloatingPointToBigInteger_Negative() {
        Double src = -123.1; // ceil => -123
        BigInteger expected = BigInteger.valueOf(-123);
        assertEquals(expected, NumberConversions.floatingPointToBigInteger(src, CONVERTER));
    }

    @Test
    public void testIsIntTypeNotZero() {
        assertTrue(NumberConversions.isIntTypeNotZero(5L, CONVERTER));
        assertFalse(NumberConversions.isIntTypeNotZero(0L, CONVERTER));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(0.1, CONVERTER));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0, CONVERTER));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.TEN, CONVERTER));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, CONVERTER));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("1.23"), CONVERTER));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, CONVERTER));
    }

    @Test
    public void testToCharacter_Valid() {
        char expected = 'A';
        long val = (long) expected;
        assertEquals(expected, NumberConversions.toCharacter(val, CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_OutOfRange_Negative() {
        NumberConversions.toCharacter(-1L, CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_OutOfRange_TooLarge() {
        NumberConversions.toCharacter((long) Character.MAX_VALUE + 1, CONVERTER);
    }

    @Test
    public void testToDate() {
        long epoch = 1609459200000L; // 2021-01-01T00:00:00Z
        Date d = NumberConversions.toDate(epoch, CONVERTER);
        assertEquals(epoch, d.getTime());
    }

    @Test
    public void testToDuration() {
        long millis = 12345L;
        Duration dur = NumberConversions.toDuration(millis, CONVERTER);
        assertEquals(millis, dur.toMillis());
    }

    @Test
    public void testToInstant() {
        long epoch = 999999L;
        Instant instant = NumberConversions.toInstant(epoch, CONVERTER);
        assertEquals(epoch, instant.toEpochMilli());
    }

    @Test
    public void testToSqlDate() {
        long epoch = 86400000L; // 1970-01-02
        java.sql.Date sqlDate = NumberConversions.toSqlDate(epoch, CONVERTER);
        assertEquals(epoch, sqlDate.getTime());
    }

    @Test
    public void testToTimestamp() {
        long epoch = 5555555L;
        Timestamp ts = NumberConversions.toTimestamp(epoch, CONVERTER);
        assertEquals(epoch, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        long epoch = 1622505600000L; // 2021-06-01T00:00:00Z
        Calendar cal = NumberConversions.toCalendar(epoch, CONVERTER);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalDate() {
        // Epoch corresponds to 1970-01-01 UTC, but zone may shift. Use UTC zone for deterministic result.
        Converter utcConverter = new Converter(new ConverterOptions().withZoneId(ZoneId.of("UTC")));
        LocalDate ld = NumberConversions.toLocalDate(0L, utcConverter);
        assertEquals(LocalDate.ofEpochDay(0), ld);
    }

    @Test
    public void testToLocalDateTime() {
        Converter utcConverter = new Converter(new ConverterOptions().withZoneId(ZoneId.of("UTC")));
        LocalDateTime ldt = NumberConversions.toLocalDateTime(0L, utcConverter);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToZonedDateTime() {
        Converter utcConverter = new Converter(new ConverterOptions().withZoneId(ZoneId.of("UTC")));
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(0L, utcConverter);
        assertEquals(Instant.ofEpochMilli(0L), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testToOffsetDateTime() {
        Converter utcConverter = new Converter(new ConverterOptions().withZoneId(ZoneId.of("UTC")));
        OffsetDateTime odt = NumberConversions.toOffsetDateTime(0L, utcConverter);
        assertEquals(Instant.ofEpochMilli(0L), odt.toInstant());
        assertEquals(ZoneOffset.UTC, odt.getOffset());
    }

    @Test
    public void testToYear() {
        Short src = (short) 2022;
        Year y = NumberConversions.toYear(src, CONVERTER);
        assertEquals(2022, y.getValue());
    }

    /* ---------------------------------------------------------------------- */
    /* Edge‑case & exception tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFloatToString_NaN_and_Infinite() {
        assertEquals("NaN", NumberConversions.floatToString(Float.NaN, CONVERTER));
        assertEquals("Infinity", NumberConversions.floatToString(Float.POSITIVE_INFINITY, CONVERTER));
        assertEquals("-Infinity", NumberConversions.floatToString(Float.NEGATIVE_INFINITY, CONVERTER));
    }

    @Test
    public void testDoubleToString_NaN_and_Infinite() {
        assertEquals("NaN", NumberConversions.doubleToString(Double.NaN, CONVERTER));
        assertEquals("Infinity", NumberConversions.doubleToString(Double.POSITIVE_INFINITY, CONVERTER));
        assertEquals("-Infinity", NumberConversions.doubleToString(Double.NEGATIVE_INFINITY, CONVERTER));
    }

    @Test
    public void testFloatingPointToBigInteger_RoundingEdge() {
        // Exactly .5 should round towards zero after the format's floor/ceil logic.
        assertEquals(BigInteger.valueOf(5), NumberConversions.floatingPointToBigInteger(5.5, CONVERTER));
        assertEquals(BigInteger.valueOf(-5), NumberConversions.floatingPointToBigInteger(-5.5, CONVERTER));
    }

    @Test
    public void testToAtomicBoolean_ZeroLongObject() {
        Long zero = 0L;
        AtomicBoolean ab = NumberConversions.toAtomicBoolean(zero, CONVERTER);
        assertFalse(ab.get());
    }

    @Test
    public void testIsIntTypeNotZero_WithNegativeNumber() {
        assertTrue(NumberConversions.isIntTypeNotZero(-123L, CONVERTER));
    }

    @Test
    public void testIsFloatTypeNotZero_WithNegativeZero() {
        // -0.0 is considered equal to 0.0, should return false.
        assertFalse(NumberConversions.isFloatTypeNotZero(-0.0, CONVERTER));
    }

    @Test
    public void testToCharacter_Boundaries() {
        assertEquals((char) 0, NumberConversions.toCharacter(0L, CONVERTER));
        assertEquals(Character.MAX_VALUE, NumberConversions.toCharacter((long) Character.MAX_VALUE, CONVERTER));
    }
}
