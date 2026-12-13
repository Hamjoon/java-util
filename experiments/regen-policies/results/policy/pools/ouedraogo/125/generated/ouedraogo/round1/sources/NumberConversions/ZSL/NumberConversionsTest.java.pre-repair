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

    // a reusable Converter instance – the default options are sufficient for the tests
    private final Converter converter = new Converter(new ConverterOptions());

    /* ---------------------------------------------------------------------- */
    /* Primitive numeric conversions                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToByteAndZero() {
        Byte input = (byte) 123;
        assertEquals((byte) 123, NumberConversions.toByte(input, converter));
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero(input, converter));
    }

    @Test
    public void testToShortAndZero() {
        Short input = (short) 32000;
        assertEquals((short) 32000, NumberConversions.toShort(input, converter));
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(input, converter));
    }

    @Test
    public void testToIntAndZero() {
        Integer input = 1_234_567;
        assertEquals(1_234_567, NumberConversions.toInt(input, converter));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(input, converter));
    }

    @Test
    public void testToLongAndZero() {
        Long input = 9_876_543_210L;
        assertEquals(9_876_543_210L, NumberConversions.toLong(input, converter));
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(input, converter));
    }

    @Test
    public void testToFloatAndZeroAndString() {
        Float input = 3.14f;
        assertEquals(3.14f, NumberConversions.toFloat(input, converter), 0.00001f);
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(input, converter));

        // floatToString – zero
        assertEquals("0", NumberConversions.floatToString(0f, converter));
        // non‑zero
        assertEquals("3.14", NumberConversions.floatToString(input, converter));
    }

    @Test
    public void testToDoubleAndZeroAndString() {
        Double input = 2.71828;
        assertEquals(2.71828, NumberConversions.toDouble(input, converter), 0.0000001);
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(input, converter));

        // doubleToString – zero
        assertEquals("0", NumberConversions.doubleToString(0d, converter));
        // non‑zero
        assertEquals("2.71828", NumberConversions.doubleToString(input, converter));
    }

    /* ---------------------------------------------------------------------- */
    /* Conversions to BigDecimal / BigInteger                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIntegerTypeToBigDecimalAndBigInteger() {
        Long value = 12345L;
        assertEquals(BigDecimal.valueOf(12345L), NumberConversions.integerTypeToBigDecimal(value, converter));
        assertEquals(BigInteger.valueOf(12345L), NumberConversions.integerTypeToBigInteger(value, converter));
    }

    @Test
    public void testFloatingPointToBigDecimalAndBigInteger() {
        Double d = 123.456;
        assertEquals(BigDecimal.valueOf(123.456), NumberConversions.floatingPointToBigDecimal(d, converter));

        // Positive double – floor
        Double pos = 9.9;
        assertEquals(BigInteger.valueOf(9), NumberConversions.floatingPointToBigInteger(pos, converter));

        // Negative double – ceil
        Double neg = -4.2;
        assertEquals(BigInteger.valueOf(-4), NumberConversions.floatingPointToBigInteger(neg, converter));

        // Exact integer value
        Double exact = 7.0;
        assertEquals(BigInteger.valueOf(7), NumberConversions.floatingPointToBigInteger(exact, converter));
    }

    /* ---------------------------------------------------------------------- */
    /* Atomic types                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAtomicConversions() {
        Integer i = 42;
        Long l = 99L;

        AtomicInteger ai = NumberConversions.toAtomicInteger(i, converter);
        assertEquals(42, ai.get());

        AtomicLong al = NumberConversions.toAtomicLong(l, converter);
        assertEquals(99L, al.get());

        // AtomicBoolean – true when non‑zero
        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(l, converter);
        assertTrue(abTrue.get());

        // AtomicBoolean – false when zero
        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(0L, converter);
        assertFalse(abFalse.get());
    }

    /* ---------------------------------------------------------------------- */
    /* Zero‑check helpers                                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsIntTypeNotZero() {
        assertTrue(NumberConversions.isIntTypeNotZero(5, converter));
        assertFalse(NumberConversions.isIntTypeNotZero(0L, converter));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(0.1, converter));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0, converter));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.valueOf(10), converter));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, converter));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.valueOf(-5.5), converter));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, converter));
    }

    /* ---------------------------------------------------------------------- */
    /* Character conversion                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToCharacterWithinRange() {
        // 'A' = 65
        Character result = NumberConversions.toCharacter(65, converter);
        assertEquals('A', result.charValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterOutOfRange() {
        // 70000 > Character.MAX_VALUE (65535)
        NumberConversions.toCharacter(70000, converter);
    }

    /* ---------------------------------------------------------------------- */
    /* Date / Time conversions                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDateConversions() {
        long epochMillis = 1_600_000_000_000L; // some fixed instant

        Date date = NumberConversions.toDate(epochMillis, converter);
        assertEquals(new Date(epochMillis), date);

        Duration duration = NumberConversions.toDuration(epochMillis, converter);
        assertEquals(Duration.ofMillis(epochMillis), duration);

        Instant instant = NumberConversions.toInstant(epochMillis, converter);
        assertEquals(Instant.ofEpochMilli(epochMillis), instant);

        java.sql.Date sqlDate = NumberConversions.toSqlDate(epochMillis, converter);
        assertEquals(new java.sql.Date(epochMillis), sqlDate);

        Timestamp timestamp = NumberConversions.toTimestamp(epochMillis, converter);
        assertEquals(new Timestamp(epochMillis), timestamp);

        Calendar calendar = NumberConversions.toCalendar(epochMillis, converter);
        assertNotNull(calendar);
        assertEquals(epochMillis, calendar.getTimeInMillis());
    }

    @Test
    public void testZonedAndOffsetDateTimeConversions() {
        long epochMillis = 1_600_000_000_000L;
        ZoneId zone = converter.getOptions().getZoneId();

        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epochMillis, converter);
        assertEquals(Instant.ofEpochMilli(epochMillis).atZone(zone), zdt);

        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epochMillis, converter);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testLocalDateAndLocalDateTimeConversions() {
        long epochMillis = 1_600_000_000_000L; // corresponds to 2020‑09‑13T12:26:40Z

        LocalDate localDate = NumberConversions.toLocalDate(epochMillis, converter);
        LocalDateTime localDateTime = NumberConversions.toLocalDateTime(epochMillis, converter);

        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epochMillis, converter);
        assertEquals(zdt.toLocalDate(), localDate);
        assertEquals(zdt.toLocalDateTime(), localDateTime);
    }

    @Test
    public void testYearConversion() {
        Short yearShort = (short) 2023;
        Year year = NumberConversions.toYear(yearShort, converter);
        assertEquals(2023, year.getValue());
    }

    /* ---------------------------------------------------------------------- */
    /* Additional edge cases                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFloatToStringWithNegativeZero() {
        // -0.0f should be treated as zero by the method
        assertEquals("0", NumberConversions.floatToString(-0.0f, converter));
    }

    @Test
    public void testDoubleToStringWithNegativeZero() {
        // -0.0d should be treated as zero by the method
        assertEquals("0", NumberConversions.doubleToString(-0.0d, converter));
    }
}
