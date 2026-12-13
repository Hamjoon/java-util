package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NumberConversionsTest {

    /** Helper to create a mock Converter that returns a known ZoneId (UTC). */
    private static Converter mockConverter() {
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        return mockConverter;
    }

    private static final Converter CONVERTER = mockConverter();

    /* -------------------------------------------------
       Primitive / wrapper conversion tests
       ------------------------------------------------- */

    @Test
    public void testToByte() {
        assertEquals((byte) 7, NumberConversions.toByte((byte) 7, CONVERTER));
        assertEquals((byte) -3, NumberConversions.toByte((byte) -3, CONVERTER));
    }

    @Test
    public void testToByteZero() {
        assertEquals(Byte.valueOf((byte) 0), NumberConversions.toByteZero(123, CONVERTER));
    }

    @Test
    public void testToShort() {
        assertEquals((short) 321, NumberConversions.toShort((short) 321, CONVERTER));
        assertEquals((short) -45, NumberConversions.toShort((short) -45, CONVERTER));
    }

    @Test
    public void testToShortZero() {
        assertEquals(Short.valueOf((short) 0), NumberConversions.toShortZero(999, CONVERTER));
    }

    @Test
    public void testToInt() {
        assertEquals(123456, NumberConversions.toInt(123456, CONVERTER));
        assertEquals(-98765, NumberConversions.toInt(-98765, CONVERTER));
    }

    @Test
    public void testToIntZero() {
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(42, CONVERTER));
    }

    @Test
    public void testToLong() {
        assertEquals(1234567890123L, NumberConversions.toLong(1234567890123L, CONVERTER));
        assertEquals(-9876543210L, NumberConversions.toLong(-9876543210L, CONVERTER));
    }

    @Test
    public void testToLongZero() {
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(0, CONVERTER));
    }

    @Test
    public void testToFloat() {
        assertEquals(3.14f, NumberConversions.toFloat(3.14f, CONVERTER), 0.00001f);
        assertEquals(-2.71f, NumberConversions.toFloat(-2.71f, CONVERTER), 0.00001f);
    }

    @Test
    public void testToFloatZero() {
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(0f, CONVERTER));
    }

    @Test
    public void testFloatToString() {
        assertEquals("0", NumberConversions.floatToString(0f, CONVERTER));
        assertEquals("1.23", NumberConversions.floatToString(1.23f, CONVERTER));
        assertEquals("-4.5", NumberConversions.floatToString(-4.5f, CONVERTER));
    }

    @Test
    public void testToDouble() {
        assertEquals(6.022e23, NumberConversions.toDouble(6.022e23, CONVERTER), 0.0);
        assertEquals(-1.618, NumberConversions.toDouble(-1.618, CONVERTER), 0.0);
    }

    @Test
    public void testToDoubleZero() {
        assertEquals(Double.valueOf(0d), NumberConversions.toDoubleZero(0d, CONVERTER));
    }

    @Test
    public void testDoubleToString() {
        assertEquals("0", NumberConversions.doubleToString(0d, CONVERTER));
        assertEquals("2.71828", NumberConversions.doubleToString(2.71828d, CONVERTER));
    }

    /* -------------------------------------------------
       BigDecimal / BigInteger conversion tests
       ------------------------------------------------- */

    @Test
    public void testIntegerTypeToBigDecimal() {
        BigDecimal bd = NumberConversions.integerTypeToBigDecimal(12345L, CONVERTER);
        assertEquals(BigDecimal.valueOf(12345L), bd);
    }

    @Test
    public void testIntegerTypeToBigInteger() {
        BigInteger bi = NumberConversions.integerTypeToBigInteger(98765L, CONVERTER);
        assertEquals(BigInteger.valueOf(98765L), bi);
    }

    @Test
    public void testFloatingPointToBigDecimal() {
        BigDecimal bd = NumberConversions.floatingPointToBigDecimal(12.34d, CONVERTER);
        assertEquals(BigDecimal.valueOf(12.34d), bd);
    }

    @Test
    public void testFloatingPointToBigInteger() {
        // Positive value should be floored
        BigInteger biPos = NumberConversions.floatingPointToBigInteger(12.7d, CONVERTER);
        assertEquals(BigInteger.valueOf(12L), biPos);

        // Negative value should be ceiled
        BigInteger biNeg = NumberConversions.floatingPointToBigInteger(-12.7d, CONVERTER);
        assertEquals(BigInteger.valueOf(-12L), biNeg);
    }

    /* -------------------------------------------------
       Atomic types tests
       ------------------------------------------------- */

    @Test
    public void testToAtomicLong() {
        AtomicLong al = NumberConversions.toAtomicLong(777L, CONVERTER);
        assertEquals(777L, al.get());
    }

    @Test
    public void testToAtomicInteger() {
        AtomicInteger ai = NumberConversions.toAtomicInteger(55, CONVERTER);
        assertEquals(55, ai.get());
    }

    @Test
    public void testToAtomicBoolean() {
        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(1L, CONVERTER);
        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(0L, CONVERTER);
        assertTrue(abTrue.get());
        assertFalse(abFalse.get());
    }

    /* -------------------------------------------------
       Zero‑check helper tests
       ------------------------------------------------- */

    @Test
    public void testIsIntTypeNotZero() {
        assertTrue(NumberConversions.isIntTypeNotZero(5L, CONVERTER));
        assertFalse(NumberConversions.isIntTypeNotZero(0L, CONVERTER));
    }

    @Test
    public void testIsFloatTypeNotZero() {
        assertTrue(NumberConversions.isFloatTypeNotZero(0.1d, CONVERTER));
        assertFalse(NumberConversions.isFloatTypeNotZero(0d, CONVERTER));
    }

    @Test
    public void testIsBigIntegerNotZero() {
        assertTrue(NumberConversions.isBigIntegerNotZero(BigInteger.valueOf(10), CONVERTER));
        assertFalse(NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, CONVERTER));
    }

    @Test
    public void testIsBigDecimalNotZero() {
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("3.14"), CONVERTER));
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, CONVERTER));
    }

    /* -------------------------------------------------
       Character conversion tests
       ------------------------------------------------- */

    @Test
    public void testToCharacterWithinRange() {
        char c = NumberConversions.toCharacter(65L, CONVERTER); // 'A'
        assertEquals('A', c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterOutOfRange() {
        NumberConversions.toCharacter(70000L, CONVERTER);
    }

    /* -------------------------------------------------
       Date/Time conversion tests
       ------------------------------------------------- */

    @Test
    public void testToDate() {
        long epoch = 1_600_000_000_000L;
        Date d = NumberConversions.toDate(epoch, CONVERTER);
        assertEquals(epoch, d.getTime());
    }

    @Test
    public void testToDuration() {
        long millis = 12345L;
        Duration dur = NumberConversions.toDuration(millis, CONVERTER);
        assertEquals(millis, dur.toMillis());
    }

    @Test
    public void testToInstant() {
        long epoch = 2_000_000_000L;
        Instant instant = NumberConversions.toInstant(epoch, CONVERTER);
        assertEquals(epoch, instant.toEpochMilli());
    }

    @Test
    public void testToSqlDate() {
        long epoch = 1_500_000_000L;
        java.sql.Date sqlDate = NumberConversions.toSqlDate(epoch, CONVERTER);
        assertEquals(epoch, sqlDate.getTime());
    }

    @Test
    public void testToTimestamp() {
        long epoch = 1_800_000_000L;
        Timestamp ts = NumberConversions.toTimestamp(epoch, CONVERTER);
        assertEquals(epoch, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        long epoch = 1_234_567_890L;
        Calendar cal = NumberConversions.toCalendar(epoch, CONVERTER);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTime() {
        long epoch = 1_600_000_000_000L;
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epoch, CONVERTER);
        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testToLocalDate() {
        long epoch = 0L; // 1970-01-01
        LocalDate ld = NumberConversions.toLocalDate(epoch, CONVERTER);
        assertEquals(LocalDate.of(1970, 1, 1), ld);
    }

    @Test
    public void testToLocalDateTime() {
        long epoch = 0L;
        LocalDateTime ldt = NumberConversions.toLocalDateTime(epoch, CONVERTER);
        assertEquals(LocalDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC")), ldt);
    }

    @Test
    public void testToOffsetDateTime() {
        long epoch = 1_600_000_000_000L;
        OffsetDateTime odt = NumberConversions.toOffsetDateTime(epoch, CONVERTER);
        assertEquals(Instant.ofEpochMilli(epoch), odt.toInstant());
        assertEquals(ZoneOffset.UTC, odt.getOffset());
    }

    @Test
    public void testToYear() {
        short yearValue = 2022;
        Year year = NumberConversions.toYear(yearValue, CONVERTER);
        assertEquals(Year.of(2022), year);
    }

    /* -------------------------------------------------
       Additional sanity checks for toZonedDateTime chain
       ------------------------------------------------- */

    @Test
    public void testZonedDateTimeChainConsistency() {
        long epoch = 1_234_567_890L;
        ZonedDateTime zdt = NumberConversions.toZonedDateTime(epoch, CONVERTER);
        LocalDate ld = NumberConversions.toLocalDate(epoch, CONVERTER);
        LocalDateTime ldt = NumberConversions.toLocalDateTime(epoch, CONVERTER);
        assertEquals(ld, zdt.toLocalDate());
        assertEquals(ldt, zdt.toLocalDateTime());
    }
}
