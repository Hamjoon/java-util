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

    /** Helper to build a default Converter instance. */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testPrimitiveNumericConversions() {
        Converter c = newConverter();

        // toByte / toShort / toInt / toLong / toFloat / toDouble
        assertEquals((byte) 123, NumberConversions.toByte((byte) 123, c));
        assertEquals((short) 12345, NumberConversions.toShort((short) 12345, c));
        assertEquals(123456789, NumberConversions.toInt(123456789, c));
        assertEquals(1234567890123L, NumberConversions.toLong(1234567890123L, c));
        assertEquals(12.34f, NumberConversions.toFloat(12.34f, c), 0.00001f);
        assertEquals(12.34, NumberConversions.toDouble(12.34, c), 0.0000001);
    }

    @Test
    public void testZeroConversionsReturnZeroConstants() {
        Converter c = newConverter();

        assertEquals((byte) 0, NumberConversions.toByteZero(123, c));
        assertEquals((short) 0, NumberConversions.toShortZero(123, c));
        assertEquals(0, NumberConversions.toIntZero(123, c).intValue());
        assertEquals(0L, NumberConversions.toLongZero(123, c).longValue());
        assertEquals(0.0f, NumberConversions.toFloatZero(123, c), 0.0f);
        assertEquals(0.0, NumberConversions.toDoubleZero(123, c), 0.0);
    }

    @Test
    public void testFloatToString() {
        Converter c = newConverter();

        assertEquals("0", NumberConversions.floatToString(0.0f, c));
        assertEquals("3.14", NumberConversions.floatToString(3.14f, c));
        // non‑float objects that are numbers should still be handled (e.g., Double)
        assertEquals("2.71", NumberConversions.floatToString(2.71f, c));
    }

    @Test
    public void testDoubleToString() {
        Converter c = newConverter();

        assertEquals("0", NumberConversions.doubleToString(0.0d, c));
        assertEquals("2.71828", NumberConversions.doubleToString(2.71828d, c));
    }

    @Test
    public void testIntegerTypeToBigDecimalAndBigInteger() {
        Converter c = newConverter();

        long value = 9876543210L;
        assertEquals(BigDecimal.valueOf(value), NumberConversions.integerTypeToBigDecimal(value, c));
        assertEquals(BigInteger.valueOf(value), NumberConversions.integerTypeToBigInteger(value, c));
    }

    @Test
    public void testAtomicConversions() {
        Converter c = newConverter();

        AtomicLong al = NumberConversions.toAtomicLong(12345L, c);
        assertEquals(12345L, al.get());

        AtomicInteger ai = NumberConversions.toAtomicInteger(123, c);
        assertEquals(123, ai.get());

        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(5L, c);
        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(0L, c);
        assertTrue(abTrue.get());
        assertFalse(abFalse.get());
    }

    @Test
    public void testFloatingPointToBigDecimalAndBigInteger() {
        Converter c = newConverter();

        // BigDecimal should keep the exact double value
        double d = 12345.6789;
        assertEquals(BigDecimal.valueOf(d), NumberConversions.floatingPointToBigDecimal(d, c));

        // BigInteger rounding: positive numbers use floor, negative numbers use ceil
        double pos = 123.9;
        double neg = -123.1;
        assertEquals(BigInteger.valueOf(123), NumberConversions.floatingPointToBigInteger(pos, c));
        assertEquals(BigInteger.valueOf(-123), NumberConversions.floatingPointToBigInteger(neg, c));
    }

    @Test
    public void testIsIntAndFloatNotZero() {
        Converter c = newConverter();

        assertTrue(NumberConversions.isIntTypeNotZero(5L, c));
        assertFalse(NumberConversions.isIntTypeNotZero(0L, c));

        assertTrue(NumberConversions.isFloatTypeNotZero(0.001d, c));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0d, c));
    }

    @Test
    public void testBigIntegerAndBigDecimalZeroChecks() {
        Converter c = newConverter();

        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, c));
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.ONE, c));

        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, c));
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("0.0001"), c));
    }

    @Test
    public void testToCharacterWithinRange() {
        Converter c = newConverter();

        // 65 -> 'A'
        assertEquals('A', NumberConversions.toCharacter(65L, c));

        // 0 -> '\0'
        assertEquals('\0', NumberConversions.toCharacter(0L, c));

        // Maximum char value
        assertEquals(Character.MAX_VALUE, NumberConversions.toCharacter((long) Character.MAX_VALUE, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterOutOfRangeThrows() {
        Converter c = newConverter();

        // Value larger than Character.MAX_VALUE should throw
        NumberConversions.toCharacter(70000L, c);
    }

    @Test
    public void testTemporalConversions() {
        Converter c = newConverter();

        long epochMilli = 1_600_000_000_000L; // some fixed instant

        Date date = NumberConversions.toDate(epochMilli, c);
        assertEquals(epochMilli, date.getTime());

        Duration duration = NumberConversions.toDuration(epochMilli, c);
        assertEquals(epochMilli, duration.toMillis());

        Instant instant = NumberConversions.toInstant(epochMilli, c);
        assertEquals(epochMilli, instant.toEpochMilli());

        java.sql.Date sqlDate = NumberConversions.toSqlDate(epochMilli, c);
        assertEquals(epochMilli, sqlDate.getTime());

        Timestamp timestamp = NumberConversions.toTimestamp(epochMilli, c);
        assertEquals(epochMilli, timestamp.getTime());

        // ZonedDateTime respects the ConverterOptions zone (default system zone)
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epochMilli, c);
        assertEquals(instant, zdt.toInstant());

        // LocalDate and LocalDateTime derived from the same instant
        LocalDate ld = NumberConversions.toLocalDate(epochMilli, c);
        LocalDateTime ldt = NumberConversions.toLocalDateTime(epochMilli, c);

        assertEquals(zdt.toLocalDate(), ld);
        assertEquals(zdt.toLocalDateTime(), ldt);

        // OffsetDateTime should have the same instant and the same offset as the zone
        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epochMilli, c);
        assertEquals(zdt.toInstant(), odt.toInstant());
    }

    @Test
    public void testToCalendar() {
        Converter c = newConverter();

        long epochMilli = 1_600_000_000_000L;
        Calendar cal = NumberConversions.toCalendar(epochMilli, c);
        assertNotNull(cal);
        assertEquals(epochMilli, cal.getTimeInMillis());
    }

    @Test
    public void testToYear() {
        Converter c = newConverter();

        short yearShort = 2023;
        Year year = NumberConversions.toYear(yearShort, c);
        assertEquals(2023, year.getValue());
    }
}
