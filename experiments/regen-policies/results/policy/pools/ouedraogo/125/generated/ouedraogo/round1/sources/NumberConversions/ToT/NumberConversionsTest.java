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

    /** Helper to create a Converter with default options (zone = system default). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    // ----------------------------------------------------------------------
    // Primitive numeric conversions
    // ----------------------------------------------------------------------
    @Test
    public void testToByte_and_ToByteZero() {
        Converter c = defaultConverter();
        Byte expected = (byte) 123;
        assertEquals(expected.byteValue(), NumberConversions.toByte(expected, c));
        assertEquals(Byte.valueOf((byte)0), NumberConversions.toByteZero(expected, c));
    }

    @Test
    public void testToShort_and_ToShortZero() {
        Converter c = defaultConverter();
        Short value = (short) 32123;
        assertEquals(value.shortValue(), NumberConversions.toShort(value, c));
        assertEquals(Short.valueOf((short)0), NumberConversions.toShortZero(value, c));
    }

    @Test
    public void testToInt_and_ToIntZero() {
        Converter c = defaultConverter();
        Integer value = 1_234_567;
        assertEquals(value.intValue(), NumberConversions.toInt(value, c));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(value, c));
    }

    @Test
    public void testToLong_and_ToLongZero() {
        Converter c = defaultConverter();
        Long value = 9_876_543_210L;
        assertEquals(value.longValue(), NumberConversions.toLong(value, c));
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(value, c));
    }

    @Test
    public void testToFloat_and_ToFloatZero_and_FloatToString() {
        Converter c = defaultConverter();
        Float value = 12.34f;
        assertEquals(value.floatValue(), NumberConversions.toFloat(value, c), 0.0f);
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(value, c));

        // non‑zero
        assertEquals("12.34", NumberConversions.floatToString(value, c));

        // zero case
        Float zero = 0f;
        assertEquals("0", NumberConversions.floatToString(zero, c));
    }

    @Test
    public void testToDouble_and_ToDoubleZero_and_DoubleToString() {
        Converter c = defaultConverter();
        Double value = 12345.6789;
        assertEquals(value.doubleValue(), NumberConversions.toDouble(value, c), 0.0);
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(value, c));

        // non‑zero
        assertEquals("12345.6789", NumberConversions.doubleToString(value, c));

        // zero case
        Double zero = 0d;
        assertEquals("0", NumberConversions.doubleToString(zero, c));
    }

    // ----------------------------------------------------------------------
    // Integer‑type to BigDecimal / BigInteger
    // ----------------------------------------------------------------------
    @Test
    public void testIntegerTypeToBigDecimalAndBigInteger() {
        Converter c = defaultConverter();
        Long value = 123456789L;

        BigDecimal bd = NumberConversions.integerTypeToBigDecimal(value, c);
        assertEquals(BigDecimal.valueOf(value), bd);

        BigInteger bi = NumberConversions.integerTypeToBigInteger(value, c);
        assertEquals(BigInteger.valueOf(value), bi);
    }

    // ----------------------------------------------------------------------
    // Atomic types
    // ----------------------------------------------------------------------
    @Test
    public void testAtomicConversions() {
        Converter c = defaultConverter();

        Long longVal = 42L;
        AtomicLong al = NumberConversions.toAtomicLong(longVal, c);
        assertEquals(42L, al.get());

        Integer intVal = 7;
        AtomicInteger ai = NumberConversions.toAtomicInteger(intVal, c);
        assertEquals(7, ai.get());

        // AtomicBoolean – zero => false, non‑zero => true
        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(0L, c);
        assertFalse(abFalse.get());

        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(5L, c);
        assertTrue(abTrue.get());
    }

    // ----------------------------------------------------------------------
    // Floating‑point to BigDecimal / BigInteger
    // ----------------------------------------------------------------------
    @Test
    public void testFloatingPointToBigDecimalAndBigInteger() {
        Converter c = defaultConverter();

        Double d = 123.456;
        BigDecimal bd = NumberConversions.floatingPointToBigDecimal(d, c);
        assertEquals(BigDecimal.valueOf(d), bd);

        // Positive with fraction – should truncate toward floor
        BigInteger biPos = NumberConversions.floatingPointToBigInteger(12.9, c);
        assertEquals(BigInteger.valueOf(12), biPos);

        // Negative with fraction – should truncate toward ceil
        BigInteger biNeg = NumberConversions.floatingPointToBigInteger(-12.9, c);
        assertEquals(BigInteger.valueOf(-12), biNeg);

        // Exact integer value
        BigInteger biExact = NumberConversions.floatingPointToBigInteger(100.0, c);
        assertEquals(BigInteger.valueOf(100), biExact);
    }

    // ----------------------------------------------------------------------
    // Zero‑checking helpers
    // ----------------------------------------------------------------------
    @Test
    public void testIsIntTypeNotZero() {
        Converter c = defaultConverter();

        assertTrue(NumberConversions.isIntTypeNotZero(5L, c));
        assertFalse(NumberConversions.isIntTypeNotZero(0L, c));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        Converter c = defaultConverter();

        assertTrue(NumberConversions.isFloatTypeNotZero(0.1, c));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0, c));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.ONE, null));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, null));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.TEN, null));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, null));
    }

    // ----------------------------------------------------------------------
    // Character conversion
    // ----------------------------------------------------------------------
    @Test
    public void testToCharacterWithinRange() {
        Converter c = defaultConverter();

        // 'A' = 65
        char ch = NumberConversions.toCharacter(65L, c);
        assertEquals('A', ch);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterOutOfRange() {
        Converter c = defaultConverter();

        // value larger than Character.MAX_VALUE
        NumberConversions.toCharacter((long) Character.MAX_VALUE + 1, c);
    }

    // ----------------------------------------------------------------------
    // Date / Time conversions
    // ----------------------------------------------------------------------
    @Test
    public void testDateAndTimeConversions() {
        Converter c = defaultConverter();

        long epochMilli = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z

        Date date = NumberConversions.toDate(epochMilli, c);
        assertEquals(epochMilli, date.getTime());

        Duration dur = NumberConversions.toDuration(epochMilli, c);
        assertEquals(epochMilli, dur.toMillis());

        Instant instant = NumberConversions.toInstant(epochMilli, c);
        assertEquals(epochMilli, instant.toEpochMilli());

        java.sql.Date sqlDate = NumberConversions.toSqlDate(epochMilli, c);
        assertEquals(epochMilli, sqlDate.getTime());

        Timestamp ts = NumberConversions.toTimestamp(epochMilli, c);
        assertEquals(epochMilli, ts.getTime());

        Calendar cal = NumberConversions.toCalendar(epochMilli, c);
        assertEquals(epochMilli, cal.getTimeInMillis());
    }

    @Test
    public void testZonedAndOffsetDateTimeConversions() {
        Converter c = defaultConverter();

        long epochMilli = 1_600_000_000_000L;
        ZoneId zone = c.getOptions().getZoneId();

        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epochMilli, c);
        assertEquals(Instant.ofEpochMilli(epochMilli), zdt.toInstant());
        assertEquals(zone, zdt.getZone());

        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epochMilli, c);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testLocalDateAndLocalDateTimeConversions() {
        Converter c = defaultConverter();

        // 2020‑09‑13T12:26:40Z (UTC) – convert using system default zone
        long epochMilli = 1_600_000_000_000L;

        LocalDate ld = NumberConversions.toLocalDate(epochMilli, c);
        LocalDateTime ldt = NumberConversions.toLocalDateTime(epochMilli, c);

        ZonedDateTime expectedZdt = NumberConversions.toZonedDateTime(epochMilli, c);
        assertEquals(expectedZdt.toLocalDate(), ld);
        assertEquals(expectedZdt.toLocalDateTime(), ldt);
    }

    // ----------------------------------------------------------------------
    // Year conversion
    // ----------------------------------------------------------------------
    @Test
    public void testToYear() {
        Converter c = defaultConverter();

        Short yearShort = (short) 2022;
        Year y = NumberConversions.toYear(yearShort, c);
        assertEquals(2022, y.getValue());
    }

    // ----------------------------------------------------------------------
    // Additional edge cases
    // ----------------------------------------------------------------------
    @Test
    public void testFloatToStringWithNaNAndInfinity() {
        Converter c = defaultConverter();

        Float nan = Float.NaN;
        Float posInf = Float.POSITIVE_INFINITY;
        Float negInf = Float.NEGATIVE_INFINITY;

        // NaN and infinities are not zero, so the raw toString() is returned
        assertEquals("NaN", NumberConversions.floatToString(nan, c));
        assertEquals("Infinity", NumberConversions.floatToString(posInf, c));
        assertEquals("-Infinity", NumberConversions.floatToString(negInf, c));
    }

    @Test
    public void testDoubleToStringWithNaNAndInfinity() {
        Converter c = defaultConverter();

        Double nan = Double.NaN;
        Double posInf = Double.POSITIVE_INFINITY;
        Double negInf = Double.NEGATIVE_INFINITY;

        assertEquals("NaN", NumberConversions.doubleToString(nan, c));
        assertEquals("Infinity", NumberConversions.doubleToString(posInf, c));
        assertEquals("-Infinity", NumberConversions.doubleToString(negInf, c));
    }
}
