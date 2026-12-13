package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.sql.Timestamp;
import java.util.concurrent.atomic.*;

public class NumberConversionsTest {

    /** Helper to create a default Converter instance. */
    private static Converter converter() {
        // Assuming ConverterOptions has a public no‑arg constructor.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void testToByteAndZero() {
        Converter c = converter();
        assertEquals((byte) 123, NumberConversions.toByte(Byte.valueOf((byte)123), c));
        assertEquals(Byte.valueOf((byte)0), NumberConversions.toByteZero(null, c));
    }

    @Test
    public void testToShortAndZero() {
        Converter c = converter();
        assertEquals((short) 321, NumberConversions.toShort(Short.valueOf((short)321), c));
        assertEquals(Short.valueOf((short)0), NumberConversions.toShortZero(null, c));
    }

    @Test
    public void testToIntAndZero() {
        Converter c = converter();
        assertEquals(42, NumberConversions.toInt(Integer.valueOf(42), c));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(null, c));
    }

    @Test
    public void testToLongAndZero() {
        Converter c = converter();
        assertEquals(999L, NumberConversions.toLong(Long.valueOf(999L), c));
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, c));
    }

    @Test
    public void testToFloatAndZeroAndString() {
        Converter c = converter();
        assertEquals(3.14f, NumberConversions.toFloat(Float.valueOf(3.14f), c), 0.0f);
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(null, c));

        // floatToString – zero
        assertEquals("0", NumberConversions.floatToString(Float.valueOf(0f), c));
        // non‑zero
        assertEquals("2.5", NumberConversions.floatToString(Float.valueOf(2.5f), c));
    }

    @Test
    public void testToDoubleAndZeroAndString() {
        Converter c = converter();
        assertEquals(6.28, NumberConversions.toDouble(Double.valueOf(6.28), c), 0.0);
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(null, c));

        // doubleToString – zero
        assertEquals("0", NumberConversions.doubleToString(Double.valueOf(0d), c));
        // non‑zero
        assertEquals("4.2", NumberConversions.doubleToString(Double.valueOf(4.2), c));
    }

    @Test
    public void testIntegerTypeToBigDecimalAndBigInteger() {
        Converter c = converter();
        Number n = Long.valueOf(12345L);
        assertEquals(BigDecimal.valueOf(12345L), NumberConversions.integerTypeToBigDecimal(n, c));
        assertEquals(BigInteger.valueOf(12345L), NumberConversions.integerTypeToBigInteger(n, c));
    }

    @Test
    public void testAtomicConversions() {
        Converter c = converter();
        assertEquals(new AtomicLong(777L), NumberConversions.toAtomicLong(Long.valueOf(777L), c));
        assertEquals(new AtomicInteger(55), NumberConversions.toAtomicInteger(Integer.valueOf(55), c));
        assertEquals(new AtomicBoolean(true), NumberConversions.toAtomicBoolean(Long.valueOf(1L), c));
        assertEquals(new AtomicBoolean(false), NumberConversions.toAtomicBoolean(Long.valueOf(0L), c));
    }

    @Test
    public void testFloatingPointToBigDecimalAndBigInteger() {
        Converter c = converter();
        assertEquals(BigDecimal.valueOf(12.34), NumberConversions.floatingPointToBigDecimal(Double.valueOf(12.34), c));

        // Positive rounding – floor
        assertEquals(BigInteger.valueOf(123L), NumberConversions.floatingPointToBigInteger(Double.valueOf(123.7), c));
        // Negative rounding – ceil
        assertEquals(BigInteger.valueOf(-123L), NumberConversions.floatingPointToBigInteger(Double.valueOf(-123.7), c));
    }

    @Test
    public void testIsNotZeroChecks() {
        Converter c = converter();
        assertTrue(NumberConversions.isIntTypeNotZero(Long.valueOf(5L), c));
        assertFalse(NumberConversions.isIntTypeNotZero(Long.valueOf(0L), c));

        assertTrue(NumberConversions.isFloatTypeNotZero(Double.valueOf(0.1), c));
        assertFalse(NumberConversions.isFloatTypeNotZero(Double.valueOf(0.0), c));

        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.valueOf(10), c));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, c));

        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.valueOf(3.14), c));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, c));
    }

    @Test
    public void testToCharacterWithinRange() {
        Converter c = converter();
        assertEquals('A', NumberConversions.toCharacter(Integer.valueOf(65), c));
        assertEquals('\uFFFF', NumberConversions.toCharacter(Integer.valueOf(65535), c));
    }

    @Test
    public void testToCharacterOutOfRange() {
        Converter c = converter();
        try {
            NumberConversions.toCharacter(Integer.valueOf(70000), c);
            fail("Expected IllegalArgumentException for out‑of‑range character value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("out of range"));
        }
    }

    @Test
    public void testToDateAndInstant() {
        Converter c = converter();
        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Date d = NumberConversions.toDate(Long.valueOf(epoch), c);
        assertEquals(new Date(epoch), d);

        Instant i = NumberConversions.toInstant(Long.valueOf(epoch), c);
        assertEquals(Instant.ofEpochMilli(epoch), i);
    }

    @Test
    public void testToSqlDate() {
        Converter c = converter();
        long epoch = 0L; // 1970‑01‑01
        java.sql.Date sqlDate = NumberConversions.toSqlDate(Long.valueOf(epoch), c);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(1970, 1, 1)), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        Converter c = converter();
        long epoch = 123456789L;
        Timestamp ts = NumberConversions.toTimestamp(Long.valueOf(epoch), c);
        assertEquals(new Timestamp(epoch), ts);
    }

    @Test
    public void testToCalendar() {
        Converter c = converter();
        long epoch = 86400000L; // one day after epoch
        Calendar cal = NumberConversions.toCalendar(Long.valueOf(epoch), c);
        assertNotNull(cal);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalTimeValidAndInvalid() {
        Converter c = converter();
        // midnight
        LocalTime ltMid = NumberConversions.toLocalTime(Long.valueOf(0L), c);
        assertEquals(LocalTime.MIDNIGHT, ltMid);

        // 23:59:59.999
        long maxMillis = 86_399_999L;
        LocalTime ltMax = NumberConversions.toLocalTime(Long.valueOf(maxMillis), c);
        assertEquals(LocalTime.of(23, 59, 59, 999_000_000), ltMax);

        // invalid negative value
        try {
            NumberConversions.toLocalTime(Long.valueOf(-1L), c);
            fail("Expected IllegalArgumentException for negative millis");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0"));
        }
    }

    @Test
    public void testToLocalDateAndDateTimeAndZoned() {
        Converter c = converter();
        long epoch = 0L; // 1970‑01‑01T00:00:00Z
        LocalDate ld = NumberConversions.toLocalDate(Long.valueOf(epoch), c);
        assertEquals(LocalDate.of(1970, 1, 1), ld);

        LocalDateTime ldt = NumberConversions.toLocalDateTime(Long.valueOf(epoch), c);
        assertEquals(LocalDateTime.of(1970, 1, 1, 0, 0), ldt);

        ZonedDateTime zdt = NumberConversions.toZonedDateTime(Long.valueOf(epoch), c);
        ZoneId zone = c.getOptions().getZoneId();
        assertEquals(ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), zone), zdt);
    }

    @Test
    public void testToDurationVariousNumberTypes() {
        Converter c = converter();

        // Long interpreted as milliseconds
        Duration d1 = NumberConversions.toDuration(Long.valueOf(1500L), c);
        assertEquals(Duration.ofMillis(1500L), d1);

        // BigDecimal interpreted as seconds with fraction
        Duration d2 = NumberConversions.toDuration(new BigDecimal("1.5"), c);
        assertEquals(Duration.ofSeconds(1, 500_000_000L), d2);

        // Double interpreted as seconds with fraction
        Duration d3 = NumberConversions.toDuration(Double.valueOf(2.25), c);
        assertEquals(Duration.ofSeconds(2, 250_000_000L), d3);

        // Fallback (Short) – string seconds
        Duration d4 = NumberConversions.toDuration(Short.valueOf((short)5), c);
        assertEquals(Duration.ofSeconds(5L), d4);
    }

    @Test
    public void testToOffsetTimeFromLong() {
        Converter c = converter();
        long epoch = 0L;
        OffsetTime ot = NumberConversions.toOffsetTime(Long.valueOf(epoch), c);
        ZoneId zone = c.getOptions().getZoneId();
        assertEquals(OffsetTime.ofInstant(Instant.ofEpochMilli(epoch), zone), ot);
    }

    @Test
    public void testToOffsetTimeUnsupported() {
        Converter c = converter();
        try {
            NumberConversions.toOffsetTime("not a number", c);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unsupported value"));
        }
    }

    @Test
    public void testToOffsetDateTime() {
        Converter c = converter();
        long epoch = 1_000L;
        OffsetDateTime odt = NumberConversions.toOffsetDateTime(Long.valueOf(epoch), c);
        ZoneId zone = c.getOptions().getZoneId();
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochMilli(epoch), zone), odt);
    }

    @Test
    public void testToYear() {
        Converter c = converter();
        Year y = NumberConversions.toYear(Short.valueOf((short)2023), c);
        assertEquals(Year.of(2023), y);
    }
}
