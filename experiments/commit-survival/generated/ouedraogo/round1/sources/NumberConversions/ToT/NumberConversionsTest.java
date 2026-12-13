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

    /** Helper to create a minimal Converter instance */
    private static Converter newConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /* Primitive number conversions                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToByte() {
        Converter c = newConverter();
        assertEquals((byte) 123, NumberConversions.toByte((byte) 123, c));
        assertEquals((byte) -5, NumberConversions.toByte((short) -5, c));
    }

    @Test
    public void testToByteZero() {
        Converter c = newConverter();
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero(null, c));
    }

    @Test
    public void testToShort() {
        Converter c = newConverter();
        assertEquals((short) 32000, NumberConversions.toShort((short) 32000, c));
        assertEquals((short) -12, NumberConversions.toShort((int) -12, c));
    }

    @Test
    public void testToShortZero() {
        Converter c = newConverter();
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(null, c));
    }

    @Test
    public void testToInt() {
        Converter c = newConverter();
        assertEquals(42, NumberConversions.toInt(42, c));
        assertEquals(-1, NumberConversions.toInt((byte) -1, c));
    }

    @Test
    public void testToIntZero() {
        Converter c = newConverter();
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(null, c));
    }

    @Test
    public void testToLong() {
        Converter c = newConverter();
        assertEquals(123456789L, NumberConversions.toLong(123456789L, c));
        assertEquals(-100L, NumberConversions.toLong((short) -100, c));
    }

    @Test
    public void testToLongZero() {
        Converter c = newConverter();
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, c));
    }

    @Test
    public void testToFloat() {
        Converter c = newConverter();
        assertEquals(3.14f, NumberConversions.toFloat(3.14f, c), 0.00001f);
        assertEquals(-2.0f, NumberConversions.toFloat(-2, c), 0.00001f);
    }

    @Test
    public void testToFloatZero() {
        Converter c = newConverter();
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(null, c));
    }

    @Test
    public void testFloatToString() {
        Converter c = newConverter();
        assertEquals("0", NumberConversions.floatToString(0f, c));
        assertEquals("1.5", NumberConversions.floatToString(1.5f, c));
    }

    @Test
    public void testToDouble() {
        Converter c = newConverter();
        assertEquals(2.71828, NumberConversions.toDouble(2.71828, c), 0.000001);
        assertEquals(-1.0, NumberConversions.toDouble(-1, c), 0.000001);
    }

    @Test
    public void testToDoubleZero() {
        Converter c = newConverter();
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(null, c));
    }

    @Test
    public void testDoubleToString() {
        Converter c = newConverter();
        assertEquals("0", NumberConversions.doubleToString(0d, c));
        assertEquals("3.1415", NumberConversions.doubleToString(3.1415d, c));
    }

    /* ---------------------------------------------------------------------- */
    /* Conversions to BigDecimal / BigInteger                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIntegerTypeToBigDecimal() {
        Converter c = newConverter();
        BigDecimal bd = NumberConversions.integerTypeToBigDecimal(12345L, c);
        assertEquals(BigDecimal.valueOf(12345L), bd);
    }

    @Test
    public void testIntegerTypeToBigInteger() {
        Converter c = newConverter();
        BigInteger bi = NumberConversions.integerTypeToBigInteger(98765, c);
        assertEquals(BigInteger.valueOf(98765L), bi);
    }

    @Test
    public void testFloatingPointToBigDecimal() {
        Converter c = newConverter();
        BigDecimal bd = NumberConversions.floatingPointToBigDecimal(12.34, c);
        assertEquals(BigDecimal.valueOf(12.34), bd);
    }

    @Test
    public void testFloatingPointToBigInteger_Positive() {
        Converter c = newConverter();
        // Positive number uses floor
        BigInteger bi = NumberConversions.floatingPointToBigInteger(123.9, c);
        assertEquals(BigInteger.valueOf(123L), bi);
    }

    @Test
    public void testFloatingPointToBigInteger_Negative() {
        Converter c = newConverter();
        // Negative number uses ceil
        BigInteger bi = NumberConversions.floatingPointToBigInteger(-123.9, c);
        assertEquals(BigInteger.valueOf(-123L), bi);
    }

    /* ---------------------------------------------------------------------- */
    /* Atomic wrappers                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToAtomicLong() {
        Converter c = newConverter();
        AtomicLong al = NumberConversions.toAtomicLong(555L, c);
        assertEquals(555L, al.get());
    }

    @Test
    public void testToAtomicInteger() {
        Converter c = newConverter();
        AtomicInteger ai = NumberConversions.toAtomicInteger(42, c);
        assertEquals(42, ai.get());
    }

    @Test
    public void testToAtomicBoolean() {
        Converter c = newConverter();
        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(1L, c);
        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(0L, c);
        assertTrue(abTrue.get());
        assertFalse(abFalse.get());
    }

    /* ---------------------------------------------------------------------- */
    /* Zero‑checking helpers                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsIntTypeNotZero() {
        Converter c = newConverter();
        assertTrue(NumberConversions.isIntTypeNotZero(5, c));
        assertFalse(NumberConversions.isIntTypeNotZero(0L, c));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        Converter c = newConverter();
        assertTrue(NumberConversions.isFloatTypeNotZero(0.1f, c));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0d, c));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        Converter c = newConverter();
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.TEN, c));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, c));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        Converter c = newConverter();
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.ONE, c));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, c));
    }

    /* ---------------------------------------------------------------------- */
    /* Character conversion                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToCharacter_Valid() {
        Converter c = newConverter();
        char ch = NumberConversions.toCharacter(65L, c); // 'A'
        assertEquals('A', ch);
        // test max char
        char max = NumberConversions.toCharacter((long) Character.MAX_VALUE, c);
        assertEquals((char) Character.MAX_VALUE, max);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_OutOfRange() {
        Converter c = newConverter();
        // value larger than Character.MAX_VALUE should trigger exception
        NumberConversions.toCharacter(Long.MAX_VALUE, c);
    }

    /* ---------------------------------------------------------------------- */
    /* Temporal and date conversions                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToDate() {
        Converter c = newConverter();
        long now = System.currentTimeMillis();
        Date d = NumberConversions.toDate(now, c);
        assertEquals(now, d.getTime());
    }

    @Test
    public void testToDuration() {
        Converter c = newConverter();
        Duration dur = NumberConversions.toDuration(1500L, c);
        assertEquals(Duration.ofMillis(1500L), dur);
    }

    @Test
    public void testToInstant() {
        Converter c = newConverter();
        long epoch = 123456789L;
        Instant i = NumberConversions.toInstant(epoch, c);
        assertEquals(Instant.ofEpochMilli(epoch), i);
    }

    @Test
    public void testToSqlDate() {
        Converter c = newConverter();
        long epoch = 0L;
        java.sql.Date sqlDate = NumberConversions.toSqlDate(epoch, c);
        assertEquals(epoch, sqlDate.getTime());
    }

    @Test
    public void testToTimestamp() {
        Converter c = newConverter();
        long epoch = 1000L;
        Timestamp ts = NumberConversions.toTimestamp(epoch, c);
        assertEquals(epoch, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter c = newConverter();
        Calendar cal = NumberConversions.toCalendar(0L, c);
        assertNotNull(cal);
        assertEquals(0L, cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTime_andRelated() {
        Converter c = newConverter();
        long epoch = 0L;
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epoch, c);
        // The zone comes from ConverterOptions; we assume the default is UTC.
        ZoneId expectedZone = c.getOptions().getZoneId();
        assertEquals(expectedZone, zdt.getZone());
        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());

        LocalDate ld = NumberConversions.toLocalDate(epoch, c);
        assertEquals(zdt.toLocalDate(), ld);

        LocalDateTime ldt = NumberConversions.toLocalDateTime(epoch, c);
        assertEquals(zdt.toLocalDateTime(), ldt);

        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epoch, c);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testToYear() {
        Converter c = newConverter();
        // Using a short value (e.g., 2023)
        short yearShort = 2023;
        Year y = NumberConversions.toYear(yearShort, c);
        assertEquals(Year.of(2023), y);
    }
}
