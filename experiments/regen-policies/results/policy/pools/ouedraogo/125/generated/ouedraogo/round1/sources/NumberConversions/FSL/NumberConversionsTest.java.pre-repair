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

    // Helper to create a Converter with default options
    private static Converter newDefaultConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToByteAndZero() {
        Converter c = newDefaultConverter();
        assertEquals((byte) 123, NumberConversions.toByte((byte) 123, c));
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero(null, c));
    }

    @Test
    public void testToShortAndZero() {
        Converter c = newDefaultConverter();
        assertEquals((short) 32000, NumberConversions.toShort((short) 32000, c));
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(null, c));
    }

    @Test
    public void testToIntAndZero() {
        Converter c = newDefaultConverter();
        assertEquals(42, NumberConversions.toInt(42, c));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(null, c));
    }

    @Test
    public void testToLongAndZero() {
        Converter c = newDefaultConverter();
        assertEquals(123456789L, NumberConversions.toLong(123456789L, c));
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, c));
    }

    @Test
    public void testToFloatAndZero() {
        Converter c = newDefaultConverter();
        assertEquals(3.14f, NumberConversions.toFloat(3.14f, c), 0.00001f);
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(null, c));
    }

    @Test
    public void testFloatToString() {
        Converter c = newDefaultConverter();
        assertEquals("0", NumberConversions.floatToString(0.0f, c));
        assertEquals("1.5", NumberConversions.floatToString(1.5f, c));
    }

    @Test
    public void testToDoubleAndZero() {
        Converter c = newDefaultConverter();
        assertEquals(2.71828, NumberConversions.toDouble(2.71828, c), 0.0000001);
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(null, c));
    }

    @Test
    public void testDoubleToString() {
        Converter c = newDefaultConverter();
        assertEquals("0", NumberConversions.doubleToString(0.0d, c));
        assertEquals("6.022e23", NumberConversions.doubleToString(6.022e23, c));
    }

    @Test
    public void testIntegerTypeToBigDecimalAndBigInteger() {
        Converter c = newDefaultConverter();
        long value = 9876543210L;
        assertEquals(BigDecimal.valueOf(value), NumberConversions.integerTypeToBigDecimal(value, c));
        assertEquals(BigInteger.valueOf(value), NumberConversions.integerTypeToBigInteger(value, c));
    }

    @Test
    public void testAtomicConversions() {
        Converter c = newDefaultConverter();
        AtomicLong al = NumberConversions.toAtomicLong(123L, c);
        assertEquals(123L, al.get());

        AtomicInteger ai = NumberConversions.toAtomicInteger(42, c);
        assertEquals(42, ai.get());

        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(1L, c);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(0L, c);
        assertFalse(abFalse.get());
    }

    @Test
    public void testFloatingPointToBigDecimalAndBigInteger() {
        Converter c = newDefaultConverter();
        double d = 12345.6789;
        assertEquals(BigDecimal.valueOf(d), NumberConversions.floatingPointToBigDecimal(d, c));

        // Positive value should floor
        assertEquals(BigInteger.valueOf(12345), NumberConversions.floatingPointToBigInteger(12345.9, c));
        // Negative value should ceil
        assertEquals(BigInteger.valueOf(-12345), NumberConversions.floatingPointToBigInteger(-12345.1, c));
    }

    @Test
    public void testIsIntTypeNotZero() {
        Converter c = newDefaultConverter();
        assertTrue(NumberConversions.isIntTypeNotZero(5, c));
        assertFalse(NumberConversions.isIntTypeNotZero(0, c));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        Converter c = newDefaultConverter();
        assertTrue(NumberConversions.isFloatTypeNotZero(0.1, c));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0, c));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.valueOf(7), null));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, null));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.valueOf(-3.14), null));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, null));
    }

    @Test
    public void testToCharacterWithinRange() {
        Converter c = newDefaultConverter();
        assertEquals('A', NumberConversions.toCharacter(65L, c));
        assertEquals('\u0000', NumberConversions.toCharacter(0L, c));
        assertEquals(Character.MAX_VALUE, NumberConversions.toCharacter((long) Character.MAX_VALUE, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterOutOfRangeNegative() {
        Converter c = newDefaultConverter();
        NumberConversions.toCharacter(-1L, c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterOutOfRangeTooLarge() {
        Converter c = newDefaultConverter();
        NumberConversions.toCharacter((long) Character.MAX_VALUE + 1, c);
    }

    @Test
    public void testDateAndTimeConversions() {
        Converter c = newDefaultConverter();
        long epochMilli = 1_600_000_000_000L; // 2020-09-13T12:26:40Z

        Date date = NumberConversions.toDate(epochMilli, c);
        assertEquals(new Date(epochMilli), date);

        Duration duration = NumberConversions.toDuration(epochMilli, c);
        assertEquals(Duration.ofMillis(epochMilli), duration);

        Instant instant = NumberConversions.toInstant(epochMilli, c);
        assertEquals(Instant.ofEpochMilli(epochMilli), instant);

        java.sql.Date sqlDate = NumberConversions.toSqlDate(epochMilli, c);
        assertEquals(new java.sql.Date(epochMilli), sqlDate);

        Timestamp timestamp = NumberConversions.toTimestamp(epochMilli, c);
        assertEquals(new Timestamp(epochMilli), timestamp);

        Calendar calendar = NumberConversions.toCalendar(epochMilli, c);
        assertNotNull(calendar);
        assertEquals(epochMilli, calendar.getTimeInMillis());
    }

    @Test
    public void testZonedAndOffsetDateTimeConversions() {
        Converter c = newDefaultConverter();
        long epochMilli = 1_600_000_000_000L; // 2020-09-13T12:26:40Z

        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epochMilli, c);
        ZoneId zone = c.getOptions().getZoneId();
        assertEquals(Instant.ofEpochMilli(epochMilli).atZone(zone), zdt);

        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epochMilli, c);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testLocalDateAndLocalDateTimeConversions() {
        Converter c = newDefaultConverter();
        long epochMilli = 1_600_000_000_000L; // 2020-09-13T12:26:40Z

        LocalDate ld = NumberConversions.toLocalDate(epochMilli, c);
        LocalDate expectedDate = NumberConversions.toZonedDateTime(epochMilli, c).toLocalDate();
        assertEquals(expectedDate, ld);

        LocalDateTime ldt = NumberConversions.toLocalDateTime(epochMilli, c);
        LocalDateTime expectedDateTime = NumberConversions.toZonedDateTime(epochMilli, c).toLocalDateTime();
        assertEquals(expectedDateTime, ldt);
    }

    @Test
    public void testToYear() {
        Converter c = newDefaultConverter();
        short yearShort = 2022;
        Year year = NumberConversions.toYear(yearShort, c);
        assertEquals(Year.of(2022), year);
    }
}
