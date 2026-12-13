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

    /** Helper to obtain a minimal, functional Converter instance. */
    private static Converter defaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        // The default zone is used for date‑time conversions.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToByteAndZero() {
        Converter c = defaultConverter();
        assertEquals((byte) 123, NumberConversions.toByte((byte) 123, c));
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero(null, c));
    }

    @Test
    public void testToShortAndZero() {
        Converter c = defaultConverter();
        assertEquals((short) 321, NumberConversions.toShort((short) 321, c));
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(null, c));
    }

    @Test
    public void testToIntAndZero() {
        Converter c = defaultConverter();
        assertEquals(42, NumberConversions.toInt(42, c));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(null, c));
    }

    @Test
    public void testToLongAndZero() {
        Converter c = defaultConverter();
        assertEquals(9_999L, NumberConversions.toLong(9_999L, c));
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, c));
    }

    @Test
    public void testToFloatAndZeroAndString() {
        Converter c = defaultConverter();
        assertEquals(3.14f, NumberConversions.toFloat(3.14f, c), 0.00001f);
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(null, c));

        // floatToString – zero should be "0"
        assertEquals("0", NumberConversions.floatToString(0f, c));
        // non‑zero should preserve original toString()
        assertEquals("2.5", NumberConversions.floatToString(2.5f, c));
    }

    @Test
    public void testToDoubleAndZeroAndString() {
        Converter c = defaultConverter();
        assertEquals(6.283185307179586, NumberConversions.toDouble(Math.PI, c), 1e-12);
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(null, c));

        // doubleToString – zero should be "0"
        assertEquals("0", NumberConversions.doubleToString(0d, c));
        // non‑zero should preserve original toString()
        assertEquals("1.23", NumberConversions.doubleToString(1.23d, c));
    }

    @Test
    public void testIntegerTypeToBigDecimalAndBigInteger() {
        Converter c = defaultConverter();
        long value = 123456789L;
        assertEquals(BigDecimal.valueOf(value), NumberConversions.integerTypeToBigDecimal(value, c));
        assertEquals(BigInteger.valueOf(value), NumberConversions.integerTypeToBigInteger(value, c));
    }

    @Test
    public void testAtomicConversions() {
        Converter c = defaultConverter();
        assertEquals(new AtomicLong(555L), NumberConversions.toAtomicLong(555L, c));
        assertEquals(new AtomicInteger(42), NumberConversions.toAtomicInteger(42, c));
        assertEquals(new AtomicBoolean(true), NumberConversions.toAtomicBoolean(1L, c));
        assertEquals(new AtomicBoolean(false), NumberConversions.toAtomicBoolean(0L, c));
    }

    @Test
    public void testFloatingPointToBigDecimalAndBigInteger() {
        Converter c = defaultConverter();

        // BigDecimal conversion – simple double
        assertEquals(BigDecimal.valueOf(2.5), NumberConversions.floatingPointToBigDecimal(2.5d, c));

        // BigInteger conversion – positive floor
        assertEquals(BigInteger.valueOf(2), NumberConversions.floatingPointToBigInteger(2.9d, c));
        // BigInteger conversion – negative ceil
        assertEquals(BigInteger.valueOf(-2), NumberConversions.floatingPointToBigInteger(-2.1d, c));
    }

    @Test
    public void testIsNotZeroChecks() {
        Converter c = defaultConverter();

        assertTrue(NumberConversions.isIntTypeNotZero(5, c));
        assertFalse(NumberConversions.isIntTypeNotZero(0, c));

        assertTrue(NumberConversions.isFloatTypeNotZero(0.0001d, c));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0d, c));

        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.valueOf(7), c));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, c));

        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("3.14"), c));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, c));
    }

    @Test
    public void testToCharacterValidAndInvalid() {
        Converter c = defaultConverter();

        // within range
        assertEquals('A', NumberConversions.toCharacter(65, c));

        // upper bound
        assertEquals(Character.MAX_VALUE, NumberConversions.toCharacter((int) Character.MAX_VALUE, c));

        // out of range should throw
        try {
            NumberConversions.toCharacter((long) Character.MAX_VALUE + 1, c);
            fail("Expected IllegalArgumentException for value out of char range");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testToDateAndInstant() {
        Converter c = defaultConverter();
        long epochMilli = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z

        Date date = NumberConversions.toDate(epochMilli, c);
        assertEquals(epochMilli, date.getTime());

        Instant instant = NumberConversions.toInstant(epochMilli, c);
        assertEquals(epochMilli, instant.toEpochMilli());
    }

    @Test
    public void testToDurationVariousTypes() {
        Converter c = defaultConverter();

        // Long interpreted as milliseconds
        Duration d1 = NumberConversions.toDuration(1500L, c);
        assertEquals(Duration.ofMillis(1500L), d1);

        // Integer interpreted as milliseconds
        Duration d2 = NumberConversions.toDuration(2000, c);
        assertEquals(Duration.ofMillis(2000L), d2);

        // BigDecimal interpreted as seconds with fraction
        Duration d3 = NumberConversions.toDuration(new BigDecimal("2.5"), c);
        assertEquals(Duration.ofSeconds(2, 500_000_000L), d3);

        // Double interpreted as seconds with fraction
        Duration d4 = NumberConversions.toDuration(3.75d, c);
        assertEquals(Duration.ofSeconds(3, 750_000_000L), d4);

        // Fallback (Short) – string parsing path (treated as seconds)
        Duration d5 = NumberConversions.toDuration((short) 4, c);
        assertEquals(Duration.ofSeconds(4L), d5);
    }

    @Test
    public void testToSqlDate() {
        Converter c = defaultConverter();
        // 2021‑01‑01T00:00:00Z (epoch milli for UTC midnight)
        long epochMilli = Instant.parse("2021-01-01T00:00:00Z").toEpochMilli();

        java.sql.Date sqlDate = NumberConversions.toSqlDate(epochMilli, c);
        assertEquals(java.sql.Date.valueOf("2021-01-01"), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        Converter c = defaultConverter();
        long epochMilli = 1_610_000_000_000L;
        Timestamp ts = NumberConversions.toTimestamp(epochMilli, c);
        assertEquals(epochMilli, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter c = defaultConverter();
        long epochMilli = 1_620_000_000_000L;
        Calendar cal = NumberConversions.toCalendar(epochMilli, c);
        assertNotNull(cal);
        assertEquals(epochMilli, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalTimeValidAndInvalid() {
        Converter c = defaultConverter();

        // 01:23:45.678 => 1*3600+23*60+45 = 5025 seconds => 5025*1000 = 5_025_000 ms
        long millis = 5_025_678L; // 5,025.678 seconds -> 5,025,678 ms
        LocalTime lt = NumberConversions.toLocalTime(millis, c);
        assertEquals(LocalTime.of(1, 23, 45, 678_000_000), lt);

        // Invalid negative value
        try {
            NumberConversions.toLocalTime(-1L, c);
            fail("Expected IllegalArgumentException for negative millis");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Invalid > 86_399_999 ms (one ms beyond a day)
        try {
            NumberConversions.toLocalTime(86_400_000L, c);
            fail("Expected IllegalArgumentException for millis > end of day");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testToLocalDateAndDateTime() {
        Converter c = defaultConverter();

        // Epoch milli for 2022‑03‑15T10:20:30Z
        long epochMilli = Instant.parse("2022-03-15T10:20:30Z").toEpochMilli();

        LocalDate ld = NumberConversions.toLocalDate(epochMilli, c);
        assertEquals(LocalDate.of(2022, 3, 15), ld);

        LocalDateTime ldt = NumberConversions.toLocalDateTime(epochMilli, c);
        assertEquals(LocalDateTime.of(2022, 3, 15, 10, 20, 30), ldt);
    }

    @Test
    public void testToZonedDateTimeAndOffsetDateTime() {
        Converter c = defaultConverter();

        long epochMilli = Instant.parse("2020-12-31T23:59:59Z").toEpochMilli();
        ZoneId zone = c.getOptions().getZoneId();

        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epochMilli, c);
        assertEquals(Instant.ofEpochMilli(epochMilli), zdt.toInstant());
        assertEquals(zone, zdt.getZone());

        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epochMilli, c);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testToOffsetTimeSupportedAndUnsupported() {
        Converter c = defaultConverter();

        // Integer path (epoch millis)
        long epochMilli = Instant.parse("2021-06-01T12:34:56Z").toEpochMilli();
        OffsetTime ot = NumberConversions.toOffsetTime(epochMilli, c);
        assertEquals(OffsetTime.ofInstant(Instant.ofEpochMilli(epochMilli), c.getOptions().getZoneId()), ot);

        // Unsupported type – should throw
        try {
            NumberConversions.toOffsetTime("not a number", c);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void testToYear() {
        Converter c = defaultConverter();
        Year y = NumberConversions.toYear((short) 1999, c);
        assertEquals(Year.of(1999), y);
    }
}
