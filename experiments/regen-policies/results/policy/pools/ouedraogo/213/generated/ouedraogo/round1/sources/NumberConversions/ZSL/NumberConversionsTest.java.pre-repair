package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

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

public class NumberConversionsTest {

    private Converter converter;

    @Before
    public void setUp() {
        // Mock a ConverterOptions that returns UTC for zone based conversions.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // Assume Converter has a constructor that accepts ConverterOptions.
        this.converter = new Converter(mockOptions);
    }

    /* ----------------------------------------------------------------------
     * Primitive numeric conversions
     * ---------------------------------------------------------------------- */

    @Test
    public void testToByteAndZero() {
        Byte input = (byte) 123;
        assertEquals((byte) 123, NumberConversions.toByte(input, converter));
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero(input, converter));
    }

    @Test
    public void testToShortAndZero() {
        Short input = (short) 32123;
        assertEquals((short) 32123, NumberConversions.toShort(input, converter));
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(input, converter));
    }

    @Test
    public void testToIntAndZero() {
        Integer input = 123456;
        assertEquals(123456, NumberConversions.toInt(input, converter));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(input, converter));
    }

    @Test
    public void testToLongAndZero() {
        Long input = 9876543210L;
        assertEquals(9876543210L, NumberConversions.toLong(input, converter));
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(input, converter));
    }

    @Test
    public void testToFloatAndZeroAndString() {
        Float input = 12.34f;
        assertEquals(12.34f, NumberConversions.toFloat(input, converter), 0.00001f);
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(input, converter));

        // floatToString – zero handling
        assertEquals("0", NumberConversions.floatToString(0f, converter));
        // non‑zero handling preserves the original string representation
        assertEquals("12.34", NumberConversions.floatToString(12.34f, converter));
    }

    @Test
    public void testToDoubleAndZeroAndString() {
        Double input = -56.78;
        assertEquals(-56.78, NumberConversions.toDouble(input, converter), 0.0000001);
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(input, converter));

        // doubleToString – zero handling
        assertEquals("0", NumberConversions.doubleToString(0d, converter));
        // non‑zero handling preserves the original string representation
        assertEquals("-56.78", NumberConversions.doubleToString(-56.78, converter));
    }

    /* ----------------------------------------------------------------------
     * BigDecimal / BigInteger conversions
     * ---------------------------------------------------------------------- */

    @Test
    public void testIntegerTypeToBigDecimalAndBigInteger() {
        Long input = 12345L;
        assertEquals(BigDecimal.valueOf(12345L), NumberConversions.integerTypeToBigDecimal(input, converter));
        assertEquals(BigInteger.valueOf(12345L), NumberConversions.integerTypeToBigInteger(input, converter));
    }

    @Test
    public void testFloatingPointToBigDecimalAndBigInteger() {
        Double input = 3.14159;
        assertEquals(BigDecimal.valueOf(3.14159), NumberConversions.floatingPointToBigDecimal(input, converter));

        // positive number – should be floored
        assertEquals(BigInteger.valueOf(3), NumberConversions.floatingPointToBigInteger(3.9, converter));
        // negative number – should be ceiled (i.e. toward zero)
        assertEquals(BigInteger.valueOf(-3), NumberConversions.floatingPointToBigInteger(-3.1, converter));
    }

    /* ----------------------------------------------------------------------
     * Atomic types
     * ---------------------------------------------------------------------- */

    @Test
    public void testAtomicConversions() {
        Integer intVal = 42;
        Long longVal = 123456789L;
        assertEquals(new AtomicInteger(42), NumberConversions.toAtomicInteger(intVal, converter));
        assertEquals(new AtomicLong(123456789L), NumberConversions.toAtomicLong(longVal, converter));

        // AtomicBoolean – non‑zero becomes true, zero becomes false
        assertTrue(NumberConversions.toAtomicBoolean(5L, converter).get());
        assertFalse(NumberConversions.toAtomicBoolean(0L, converter).get());
    }

    /* ----------------------------------------------------------------------
     * Zero‑check helpers
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsIntTypeNotZero() {
        assertTrue(NumberConversions.isIntTypeNotZero(7, converter));
        assertFalse(NumberConversions.isIntTypeNotZero(0L, converter));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(0.001, converter));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0, converter));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.ONE, converter));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, converter));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.TEN, converter));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, converter));
    }

    /* ----------------------------------------------------------------------
     * Character conversion
     * ---------------------------------------------------------------------- */

    @Test
    public void testToCharacterValid() {
        assertEquals('A', NumberConversions.toCharacter((int) 'A', converter));
        assertEquals('\u0000', NumberConversions.toCharacter(0, converter));
        assertEquals(Character.MAX_VALUE, NumberConversions.toCharacter((int) Character.MAX_VALUE, converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterOutOfRange() {
        NumberConversions.toCharacter((long) Character.MAX_VALUE + 1L, converter);
    }

    /* ----------------------------------------------------------------------
     * Date / Time conversions
     * ---------------------------------------------------------------------- */

    @Test
    public void testToDate() {
        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Date date = NumberConversions.toDate(epoch, converter);
        assertEquals(epoch, date.getTime());
    }

    @Test
    public void testToInstant() {
        long epoch = 1_600_000_000_123L;
        Instant instant = NumberConversions.toInstant(epoch, converter);
        assertEquals(epoch, instant.toEpochMilli());
    }

    @Test
    public void testToSqlDate() {
        long epoch = 0L; // 1970‑01‑01 UTC
        java.sql.Date sqlDate = NumberConversions.toSqlDate(epoch, converter);
        assertEquals(LocalDate.of(1970, 1, 1), sqlDate.toLocalDate());
    }

    @Test
    public void testToTimestamp() {
        long epoch = 1_600_000_000_456L;
        Timestamp ts = NumberConversions.toTimestamp(epoch, converter);
        assertEquals(epoch, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        long epoch = 1_600_000_001_000L;
        Calendar cal = NumberConversions.toCalendar(epoch, converter);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalTimeValidAndInvalid() {
        // 0 ms -> 00:00:00
        assertEquals(LocalTime.MIDNIGHT, NumberConversions.toLocalTime(0L, converter));

        // Maximum allowed millis for a day (23:59:59.999)
        long maxMillis = 86_399_999L;
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        assertEquals(expected, NumberConversions.toLocalTime(maxMillis, converter));

        // Negative value should raise an IllegalArgumentException
        try {
            NumberConversions.toLocalTime(-1L, converter);
            fail("Expected IllegalArgumentException for negative millis");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0"));
        }
    }

    @Test
    public void testToZonedDateTimeAndRelated() {
        long epoch = 1_600_000_000_000L;
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epoch, converter);
        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());

        assertEquals(zdt.toLocalDate(), NumberConversions.toLocalDate(epoch, converter));
        assertEquals(zdt.toLocalDateTime(), NumberConversions.toLocalDateTime(epoch, converter));
    }

    @Test
    public void testToOffsetDateTime() {
        long epoch = 1_600_000_000_000L;
        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epoch, converter);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC")), odt);
    }

    @Test
    public void testToOffsetTimeFromLong() {
        long epoch = 1_600_000_000_123L;
        OffsetTime ot = NumberConversions.toOffsetTime(epoch, converter);
        OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC"));
        assertEquals(expected, ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTimeUnsupportedType() {
        NumberConversions.toOffsetTime("not a number", converter);
    }

    @Test
    public void testToYear() {
        short yearShort = 2023;
        Year year = NumberConversions.toYear(yearShort, converter);
        assertEquals(Year.of(2023), year);
    }

    /* ----------------------------------------------------------------------
     * Duration conversion – each branch
     * ---------------------------------------------------------------------- */

    @Test
    public void testToDurationFromLong() {
        Duration d = NumberConversions.toDuration(5_000L, converter);
        assertEquals(Duration.ofMillis(5_000L), d);
    }

    @Test
    public void testToDurationFromInteger() {
        Duration d = NumberConversions.toDuration(123, converter);
        assertEquals(Duration.ofMillis(123L), d);
    }

    @Test
    public void testToDurationFromBigInteger() {
        Duration d = NumberConversions.toDuration(BigInteger.valueOf(9_999L), converter);
        assertEquals(Duration.ofMillis(9_999L), d);
    }

    @Test
    public void testToDurationFromBigDecimal() {
        BigDecimal bd = new BigDecimal("2.75"); // 2 seconds + 750,000,000 nanos
        Duration d = NumberConversions.toDuration(bd, converter);
        assertEquals(Duration.ofSeconds(2, 750_000_000L), d);
    }

    @Test
    public void testToDurationFromDouble() {
        Double dval = 1.2; // 1 second + 200,000,000 nanos
        Duration d = NumberConversions.toDuration(dval, converter);
        assertEquals(Duration.ofSeconds(1, 200_000_000L), d);
    }

    @Test
    public void testToDurationFromFloat() {
        Float fval = 0.5f; // 0 seconds + 500,000,000 nanos
        Duration d = NumberConversions.toDuration(fval, converter);
        assertEquals(Duration.ofSeconds(0, 500_000_000L), d);
    }

    @Test
    public void testToDurationFallbackUsingStringRepresentation() {
        Byte b = 7; // not captured by earlier instanceof checks
        Duration d = NumberConversions.toDuration(b, converter);
        assertEquals(Duration.ofSeconds(7L), d);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case for floating point rounding in BigInteger conversion
     * ---------------------------------------------------------------------- */

    @Test
    public void testFloatingPointToBigIntegerRounding() {
        // Positive numbers should be floored
        assertEquals(BigInteger.valueOf(5), NumberConversions.floatingPointToBigInteger(5.999, converter));
        // Negative numbers should be ceiled (toward zero)
        assertEquals(BigInteger.valueOf(-5), NumberConversions.floatingPointToBigInteger(-5.001, converter));
    }
}
