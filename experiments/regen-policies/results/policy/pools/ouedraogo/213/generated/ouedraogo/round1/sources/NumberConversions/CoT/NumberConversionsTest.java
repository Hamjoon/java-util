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

    // ------------------------------------------------------------------------
    // Helper – a simple Converter instance with default options
    // ------------------------------------------------------------------------
    private static final Converter DEFAULT_CONVERTER = new Converter(new ConverterOptions());

    // ------------------------------------------------------------------------
    // 1. Primitive numeric conversions
    // ------------------------------------------------------------------------
    @Test
    public void testToByte() {
        Byte result = NumberConversions.toByte((byte) 7, DEFAULT_CONVERTER);
        assertEquals((byte) 7, result);
    }

    @Test
    public void testToByteZero() {
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero(123, DEFAULT_CONVERTER));
    }

    @Test
    public void testToShort() {
        short result = NumberConversions.toShort((short) 12345, DEFAULT_CONVERTER);
        assertEquals((short) 12345, result);
    }

    @Test
    public void testToShortZero() {
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(456, DEFAULT_CONVERTER));
    }

    @Test
    public void testToInt() {
        int result = NumberConversions.toInt(987654321, DEFAULT_CONVERTER);
        assertEquals(987654321, result);
    }

    @Test
    public void testToIntZero() {
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(99, DEFAULT_CONVERTER));
    }

    @Test
    public void testToLong() {
        long result = NumberConversions.toLong(1234567890123L, DEFAULT_CONVERTER);
        assertEquals(1234567890123L, result);
    }

    @Test
    public void testToLongZero() {
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(0, DEFAULT_CONVERTER));
    }

    @Test
    public void testToFloat() {
        float result = NumberConversions.toFloat(3.14f, DEFAULT_CONVERTER);
        assertEquals(3.14f, result, 0.00001f);
    }

    @Test
    public void testToFloatZero() {
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(123, DEFAULT_CONVERTER));
    }

    @Test
    public void testFloatToStringZero() {
        assertEquals("0", NumberConversions.floatToString(0f, DEFAULT_CONVERTER));
    }

    @Test
    public void testFloatToStringNonZero() {
        assertEquals("2.5", NumberConversions.floatToString(2.5f, DEFAULT_CONVERTER));
    }

    @Test
    public void testToDouble() {
        double result = NumberConversions.toDouble(6.283185307179586, DEFAULT_CONVERTER);
        assertEquals(6.283185307179586, result, 0.000000000000001);
    }

    @Test
    public void testToDoubleZero() {
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(0, DEFAULT_CONVERTER));
    }

    @Test
    public void testDoubleToStringZero() {
        assertEquals("0", NumberConversions.doubleToString(0d, DEFAULT_CONVERTER));
    }

    @Test
    public void testDoubleToStringNonZero() {
        assertEquals("3.1415", NumberConversions.doubleToString(3.1415d, DEFAULT_CONVERTER));
    }

    // ------------------------------------------------------------------------
    // 2. BigDecimal / BigInteger conversions
    // ------------------------------------------------------------------------
    @Test
    public void testIntegerTypeToBigDecimal() {
        BigDecimal bd = NumberConversions.integerTypeToBigDecimal(42L, DEFAULT_CONVERTER);
        assertEquals(BigDecimal.valueOf(42L), bd);
    }

    @Test
    public void testIntegerTypeToBigInteger() {
        BigInteger bi = NumberConversions.integerTypeToBigInteger(42L, DEFAULT_CONVERTER);
        assertEquals(BigInteger.valueOf(42L), bi);
    }

    @Test
    public void testFloatingPointToBigDecimal() {
        BigDecimal bd = NumberConversions.floatingPointToBigDecimal(2.71828d, DEFAULT_CONVERTER);
        assertEquals(BigDecimal.valueOf(2.71828d), bd);
    }

    @Test
    public void testFloatingPointToBigInteger_Positive() {
        // 2.7 -> floor -> 2
        BigInteger bi = NumberConversions.floatingPointToBigInteger(2.7d, DEFAULT_CONVERTER);
        assertEquals(BigInteger.valueOf(2L), bi);
    }

    @Test
    public void testFloatingPointToBigInteger_Negative() {
        // -2.7 -> ceil -> -2
        BigInteger bi = NumberConversions.floatingPointToBigInteger(-2.7d, DEFAULT_CONVERTER);
        assertEquals(BigInteger.valueOf(-2L), bi);
    }

    // ------------------------------------------------------------------------
    // 3. Atomic types
    // ------------------------------------------------------------------------
    @Test
    public void testToAtomicLong() {
        AtomicLong al = NumberConversions.toAtomicLong(12345L, DEFAULT_CONVERTER);
        assertEquals(12345L, al.get());
    }

    @Test
    public void testToAtomicInteger() {
        AtomicInteger ai = NumberConversions.toAtomicInteger(6789, DEFAULT_CONVERTER);
        assertEquals(6789, ai.get());
    }

    @Test
    public void testToAtomicBoolean_True() {
        AtomicBoolean ab = NumberConversions.toAtomicBoolean(5L, DEFAULT_CONVERTER);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBoolean_False() {
        AtomicBoolean ab = NumberConversions.toAtomicBoolean(0L, DEFAULT_CONVERTER);
        assertFalse(ab.get());
    }

    // ------------------------------------------------------------------------
    // 4. Zero‑checking helpers
    // ------------------------------------------------------------------------
    @Test
    public void testIsIntTypeNotZero() {
        assertTrue(NumberConversions.isIntTypeNotZero(7L, DEFAULT_CONVERTER));
        assertFalse(NumberConversions.isIntTypeNotZero(0L, DEFAULT_CONVERTER));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(0.1d, DEFAULT_CONVERTER));
        assertFalse(NumberConversions.isFloatTypeNotZero(0d, DEFAULT_CONVERTER));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.ONE, DEFAULT_CONVERTER));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, DEFAULT_CONVERTER));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.TEN, DEFAULT_CONVERTER));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, DEFAULT_CONVERTER));
    }

    // ------------------------------------------------------------------------
    // 5. Character conversion & edge cases
    // ------------------------------------------------------------------------
    @Test
    public void testToCharacter_Valid() {
        char c = NumberConversions.toCharacter(65L, DEFAULT_CONVERTER);
        assertEquals('A', c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_OutOfRange() {
        // Character.MAX_VALUE = 65535, use a larger value
        NumberConversions.toCharacter(70000L, DEFAULT_CONVERTER);
    }

    // ------------------------------------------------------------------------
    // 6. Date / Time conversions
    // ------------------------------------------------------------------------
    @Test
    public void testToDate() {
        long millis = 1_600_000_000_000L;
        Date d = NumberConversions.toDate(millis, DEFAULT_CONVERTER);
        assertEquals(millis, d.getTime());
    }

    @Test
    public void testToInstant() {
        long millis = 1_600_000_000_123L;
        Instant i = NumberConversions.toInstant(millis, DEFAULT_CONVERTER);
        assertEquals(millis, i.toEpochMilli());
    }

    @Test
    public void testToSqlDate() {
        // 2020‑01‑01T00:00:00Z in epoch millis
        long epochMillis = 1577836800000L;
        java.sql.Date sqlDate = NumberConversions.toSqlDate(epochMillis, DEFAULT_CONVERTER);
        assertEquals(LocalDate.of(2020, 1, 1), sqlDate.toLocalDate());
    }

    @Test
    public void testToTimestamp() {
        long epochMillis = 1_600_000_123_456L;
        Timestamp ts = NumberConversions.toTimestamp(epochMillis, DEFAULT_CONVERTER);
        assertEquals(epochMillis, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        long epochMillis = 1_600_000_000_000L;
        Calendar cal = NumberConversions.toCalendar(epochMillis, DEFAULT_CONVERTER);
        assertNotNull(cal);
        assertEquals(epochMillis, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalTime_Valid() {
        // 01:23:45.678 => 1*3600 + 23*60 + 45 = 5025 seconds + 0.678 => 5025_678_000_000 nanoseconds
        long millis = (1 * 3600 + 23 * 60 + 45) * 1000 + 678;
        LocalTime lt = NumberConversions.toLocalTime(millis, DEFAULT_CONVERTER);
        assertEquals(LocalTime.of(1, 23, 45, 678_000_000), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_Negative() {
        NumberConversions.toLocalTime(-1L, DEFAULT_CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLarge() {
        // 86,400,000 ms = 24h, which is out of range (max 86,399,999)
        NumberConversions.toLocalTime(86_400_000L, DEFAULT_CONVERTER);
    }

    @Test
    public void testToLocalDate() {
        long epochMillis = 1_600_000_000_000L; // 2020‑09‑13 UTC
        LocalDate ld = NumberConversions.toLocalDate(epochMillis, DEFAULT_CONVERTER);
        assertEquals(Instant.ofEpochMilli(epochMillis).atZone(DEFAULT_CONVERTER.getOptions().getZoneId()).toLocalDate(), ld);
    }

    @Test
    public void testToLocalDateTime() {
        long epochMillis = 1_600_000_000_123L;
        LocalDateTime ldt = NumberConversions.toLocalDateTime(epochMillis, DEFAULT_CONVERTER);
        assertEquals(Instant.ofEpochMilli(epochMillis).atZone(DEFAULT_CONVERTER.getOptions().getZoneId()).toLocalDateTime(), ldt);
    }

    @Test
    public void testToZonedDateTime() {
        long epochMillis = 1_600_000_000_123L;
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epochMillis, DEFAULT_CONVERTER);
        assertEquals(Instant.ofEpochMilli(epochMillis).atZone(DEFAULT_CONVERTER.getOptions().getZoneId()), zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        long epochMillis = 1_600_000_000_123L;
        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epochMillis, DEFAULT_CONVERTER);
        assertEquals(NumberConversions.toZonedDateTime(epochMillis, DEFAULT_CONVERTER).toOffsetDateTime(), odt);
    }

    @Test
    public void testToOffsetTime_FromLong() {
        long epochMillis = 1_600_000_123_456L;
        OffsetTime ot = NumberConversions.toOffsetTime(epochMillis, DEFAULT_CONVERTER);
        assertEquals(OffsetTime.ofInstant(Instant.ofEpochMilli(epochMillis), DEFAULT_CONVERTER.getOptions().getZoneId()), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_UnsupportedType() {
        NumberConversions.toOffsetTime("not a number", DEFAULT_CONVERTER);
    }

    @Test
    public void testToYear() {
        short yearVal = 2022;
        Year y = NumberConversions.toYear(yearVal, DEFAULT_CONVERTER);
        assertEquals(Year.of(2022), y);
    }

    // ------------------------------------------------------------------------
    // 7. Duration conversion – various numeric types and edge cases
    // ------------------------------------------------------------------------
    @Test
    public void testToDuration_FromLong() {
        Duration d = NumberConversions.toDuration(5_000L, DEFAULT_CONVERTER);
        assertEquals(Duration.ofMillis(5_000L), d);
    }

    @Test
    public void testToDuration_FromBigDecimal_WholeAndFraction() {
        BigDecimal bd = new BigDecimal("12.3456789");
        Duration d = NumberConversions.toDuration(bd, DEFAULT_CONVERTER);
        long expectedSeconds = 12L;
        long expectedNanos = 345_678_900L; // 0.3456789 sec = 345,678,900 ns
        assertEquals(Duration.ofSeconds(expectedSeconds, expectedNanos), d);
    }

    @Test
    public void testToDuration_FromDouble_NegativeFraction() {
        Double dVal = -3.5;
        Duration d = NumberConversions.toDuration(dVal, DEFAULT_CONVERTER);
        long expectedSeconds = -3L;
        long expectedNanos = -500_000_000L; // -0.5 sec = -500,000,000 ns
        assertEquals(Duration.ofSeconds(expectedSeconds, expectedNanos), d);
    }

    @Test
    public void testToDuration_Fallback_WithByte() {
        // Byte is a Number but not matched in the earlier branches => fallback
        Byte b = Byte.valueOf((byte) 7);
        Duration d = NumberConversions.toDuration(b, DEFAULT_CONVERTER);
        assertEquals(Duration.ofSeconds(7L), d);
    }

    // ------------------------------------------------------------------------
    // 8. Edge‑case testing for character conversion limits
    // ------------------------------------------------------------------------
    @Test
    public void testToCharacter_Zero() {
        assertEquals('\u0000', NumberConversions.toCharacter(0L, DEFAULT_CONVERTER));
    }

    @Test
    public void testToCharacter_MaxValue() {
        assertEquals(Character.MAX_VALUE, NumberConversions.toCharacter((long) Character.MAX_VALUE, DEFAULT_CONVERTER));
    }

    // ------------------------------------------------------------------------
    // 9. Verify atomic boolean conversion for large numbers
    // ------------------------------------------------------------------------
    @Test
    public void testToAtomicBoolean_LargeNonZero() {
        AtomicBoolean ab = NumberConversions.toAtomicBoolean(Long.MAX_VALUE, DEFAULT_CONVERTER);
        assertTrue(ab.get());
    }

    // ------------------------------------------------------------------------
    // 10. Verify that floating point to BigInteger correctly handles exact integers
    // ------------------------------------------------------------------------
    @Test
    public void testFloatingPointToBigInteger_ExactInteger() {
        BigInteger bi = NumberConversions.floatingPointToBigInteger(42.0d, DEFAULT_CONVERTER);
        assertEquals(BigInteger.valueOf(42L), bi);
    }
}
