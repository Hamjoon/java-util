package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;

import static org.junit.Assert.*;

public class NumberConversionsTest {

    /** Helper – creates a Converter with default options (zone UTC for deterministic tests). */
    private Converter createConverter() {
        // Assuming ConverterOptions has a default constructor and a setter for ZoneId.
        ConverterOptions options = new ConverterOptions();
        // Force a known ZoneId to avoid locale‑dependent failures.
        try {
            java.lang.reflect.Method setZone = ConverterOptions.class.getMethod("setZoneId", ZoneId.class);
            setZone.invoke(options, ZoneOffset.UTC);
        } catch (Exception ignored) {
            // If the library does not expose a setter, rely on the default.
        }
        return new Converter(options);
    }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- BASIC CONVERSIONS ------------------------ */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToByte() {
        Converter c = createConverter();
        Byte input = (byte) 12;
        assertEquals((byte) 12, NumberConversions.toByte(input, c));
    }

    @Test
    public void testToByteZero() {
        Converter c = createConverter();
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero("any", c));
    }

    @Test
    public void testToShort() {
        Converter c = createConverter();
        Short input = (short) 1234;
        assertEquals((short) 1234, NumberConversions.toShort(input, c));
    }

    @Test
    public void testToShortZero() {
        Converter c = createConverter();
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero("any", c));
    }

    @Test
    public void testToInt() {
        Converter c = createConverter();
        Integer input = 56789;
        assertEquals(56789, NumberConversions.toInt(input, c));
    }

    @Test
    public void testToIntZero() {
        Converter c = createConverter();
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero("any", c));
    }

    @Test
    public void testToLong() {
        Converter c = createConverter();
        Long input = 1234567890123L;
        assertEquals(1234567890123L, NumberConversions.toLong(input, c));
    }

    @Test
    public void testToLongZero() {
        Converter c = createConverter();
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero("any", c));
    }

    @Test
    public void testToFloat() {
        Converter c = createConverter();
        Float input = 3.14f;
        assertEquals(3.14f, NumberConversions.toFloat(input, c), 0.00001f);
    }

    @Test
    public void testToFloatZero() {
        Converter c = createConverter();
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero("any", c));
    }

    @Test
    public void testFloatToStringZero() {
        Converter c = createConverter();
        assertEquals("0", NumberConversions.floatToString(0f, c));
    }

    @Test
    public void testFloatToStringNonZero() {
        Converter c = createConverter();
        assertEquals("2.5", NumberConversions.floatToString(2.5f, c));
    }

    @Test
    public void testToDouble() {
        Converter c = createConverter();
        Double input = 6.283185307179586;
        assertEquals(6.283185307179586, NumberConversions.toDouble(input, c), 0.000000000000001);
    }

    @Test
    public void testToDoubleZero() {
        Converter c = createConverter();
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero("any", c));
    }

    @Test
    public void testDoubleToStringZero() {
        Converter c = createConverter();
        assertEquals("0", NumberConversions.doubleToString(0d, c));
    }

    @Test
    public void testDoubleToStringNonZero() {
        Converter c = createConverter();
        assertEquals("1.23", NumberConversions.doubleToString(1.23, c));
    }

    @Test
    public void testIntegerTypeToBigDecimal() {
        Converter c = createConverter();
        Long input = 987654321L;
        assertEquals(BigDecimal.valueOf(987654321L), NumberConversions.integerTypeToBigDecimal(input, c));
    }

    @Test
    public void testIntegerTypeToBigInteger() {
        Converter c = createConverter();
        Long input = 987654321L;
        assertEquals(BigInteger.valueOf(987654321L), NumberConversions.integerTypeToBigInteger(input, c));
    }

    @Test
    public void testToAtomicLong() {
        Converter c = createConverter();
        Long input = 42L;
        assertEquals(new AtomicLong(42L), NumberConversions.toAtomicLong(input, c));
    }

    @Test
    public void testToAtomicInteger() {
        Converter c = createConverter();
        Integer input = 7;
        assertEquals(new AtomicInteger(7), NumberConversions.toAtomicInteger(input, c));
    }

    @Test
    public void testToAtomicBooleanTrue() {
        Converter c = createConverter();
        Long input = 5L;
        assertTrue(NumberConversions.toAtomicBoolean(input, c).get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        Converter c = createConverter();
        Long input = 0L;
        assertFalse(NumberConversions.toAtomicBoolean(input, c).get());
    }

    @Test
    public void testFloatingPointToBigDecimal() {
        Converter c = createConverter();
        Double input = 123.456;
        assertEquals(BigDecimal.valueOf(123.456), NumberConversions.floatingPointToBigDecimal(input, c));
    }

    @Test
    public void testFloatingPointToBigIntegerRounding() {
        Converter c = createConverter();
        assertEquals(BigInteger.valueOf(5), NumberConversions.floatingPointToBigInteger(5.7, c));
        assertEquals(BigInteger.valueOf(-2), NumberConversions.floatingPointToBigInteger(-2.3, c));
    }

    @Test
    public void testIsIntTypeNotZero() {
        Converter c = createConverter();
        assertFalse(NumberConversions.isIntTypeNotZero(0L, c));
        assertTrue(NumberConversions.isIntTypeNotZero(123L, c));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        Converter c = createConverter();
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0, c));
        assertTrue(NumberConversions.isFloatTypeNotZero(-0.0001, c));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        Converter c = createConverter();
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, c));
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.valueOf(-5), c));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        Converter c = createConverter();
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, c));
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("-0.0001"), c));
    }

    @Test
    public void testToCharacterInRange() {
        Converter c = createConverter();
        long value = 65L; // 'A'
        assertEquals('A', NumberConversions.toCharacter(value, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterBelowZero() {
        Converter c = createConverter();
        NumberConversions.toCharacter(-1L, c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterAboveMax() {
        Converter c = createConverter();
        NumberConversions.toCharacter((long) Character.MAX_VALUE + 1, c);
    }

    @Test
    public void testToDate() {
        Converter c = createConverter();
        long millis = 1_600_000_000_000L;
        Date d = NumberConversions.toDate(millis, c);
        assertEquals(millis, d.getTime());
    }

    @Test
    public void testToDuration() {
        Converter c = createConverter();
        long millis = 12345L;
        Duration d = NumberConversions.toDuration(millis, c);
        assertEquals(millis, d.toMillis());
    }

    @Test
    public void testToInstant() {
        Converter c = createConverter();
        long millis = 1_600_000_000_000L;
        Instant i = NumberConversions.toInstant(millis, c);
        assertEquals(millis, i.toEpochMilli());
    }

    @Test
    public void testToSqlDate() {
        Converter c = createConverter();
        long millis = 1_600_000_000_000L;
        java.sql.Date sql = NumberConversions.toSqlDate(millis, c);
        assertEquals(millis, sql.getTime());
    }

    @Test
    public void testToTimestamp() {
        Converter c = createConverter();
        long millis = 1_600_000_000_000L;
        Timestamp ts = NumberConversions.toTimestamp(millis, c);
        assertEquals(millis, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter c = createConverter();
        long millis = 1_600_000_000_000L;
        Calendar cal = NumberConversions.toCalendar(millis, c);
        assertEquals(millis, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalDate() {
        Converter c = createConverter();
        long millis = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        LocalDate ld = NumberConversions.toLocalDate(millis, c);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC), ld);
    }

    @Test
    public void testToLocalDateTime() {
        Converter c = createConverter();
        long millis = 1_600_000_000_000L;
        LocalDateTime ldt = NumberConversions.toLocalDateTime(millis, c);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToZonedDateTime() {
        Converter c = createConverter();
        long millis = 1_600_000_000_000L;
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(millis, c);
        assertEquals(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC), zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter c = createConverter();
        long millis = 1_600_000_000_000L;
        OffsetDateTime odt = NumberConversions.toOffsetDateTime(millis, c);
        assertEquals(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toOffsetDateTime(), odt);
    }

    @Test
    public void testToYearValid() {
        Converter c = createConverter();
        Short input = (short) 2021;
        Year y = NumberConversions.toYear(input, c);
        assertEquals(2021, y.getValue());
    }

    @Test(expected = java.time.DateTimeException.class)
    public void testToYearInvalid() {
        Converter c = createConverter();
        Short input = (short) -5; // Year.of(-5) throws DateTimeException
        NumberConversions.toYear(input, c);
    }
}
