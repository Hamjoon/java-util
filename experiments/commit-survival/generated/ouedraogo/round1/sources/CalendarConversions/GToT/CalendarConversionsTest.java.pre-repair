package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class CalendarConversionsTest {

    /** Helper to create a Calendar fixed to UTC with the supplied epoch milliseconds. */
    private static Calendar calendarFromEpoch(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /** Mock a Converter that returns a ConverterOptions whose time‑zone is the supplied one. */
    private static Converter mockConverterWithTimeZone(TimeZone tz) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getTimeZone()).thenReturn(tz);

        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    // ------------------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testToZonedDateTime() {
        Calendar cal = calendarFromEpoch(1_600_000_000_000L); // 2020‑09‑13T12:26:40Z
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, null);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(Instant.ofEpochMilli(1_600_000_000_000L), zdt.toInstant());
    }

    @Test
    public void testToLong() {
        Calendar cal = calendarFromEpoch(123_456_789L);
        Long result = CalendarConversions.toLong(cal, null);
        assertEquals(Long.valueOf(123_456_789L), result);
    }

    @Test
    public void testToDouble() {
        Calendar cal = calendarFromEpoch(1_500L);
        double result = CalendarConversions.toDouble(cal, null);
        assertEquals(1_500.0 / 1_000.0, result, 0.000001);
    }

    @Test
    public void testToDate() {
        Calendar cal = calendarFromEpoch(9_876_543_210L);
        assertEquals(cal.getTime(), CalendarConversions.toDate(cal, null));
    }

    @Test
    public void testToSqlDate() {
        Calendar cal = calendarFromEpoch(0L);
        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, null);
        assertEquals(0L, sqlDate.getTime());
    }

    @Test
    public void testToTimestamp() {
        Calendar cal = calendarFromEpoch(1_234_567_890L);
        Timestamp ts = CalendarConversions.toTimestamp(cal, null);
        assertEquals(1_234_567_890L, ts.getTime());
    }

    @Test
    public void testToAtomicLong() {
        Calendar cal = calendarFromEpoch(42L);
        AtomicLong atomic = CalendarConversions.toAtomicLong(cal, null);
        assertEquals(42L, atomic.get());
    }

    @Test
    public void testToInstant() {
        Calendar cal = calendarFromEpoch(9_999L);
        Instant instant = CalendarConversions.toInstant(cal, null);
        assertEquals(Instant.ofEpochMilli(9_999L), instant);
    }

    @Test
    public void testToLocalDateTime() {
        Calendar cal = calendarFromEpoch(1_600_000_000_000L);
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, null);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToLocalDate() {
        Calendar cal = calendarFromEpoch(1_600_000_000_000L);
        LocalDate ld = CalendarConversions.toLocalDate(cal, null);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC), ld);
    }

    @Test
    public void testToLocalTime() {
        Calendar cal = calendarFromEpoch(1_600_000_000_000L);
        LocalTime lt = CalendarConversions.toLocalTime(cal, null);
        assertEquals(LocalTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC), lt);
    }

    @Test
    public void testToBigDecimal() {
        Calendar cal = calendarFromEpoch(1_000L);
        // BigDecimalConversions.GRAND is assumed to be 1000 (i.e., 10³) as used in the library.
        BigDecimal expected = new BigDecimal(1_000L).divide(BigDecimalConversions.GRAND);
        BigDecimal result = CalendarConversions.toBigDecimal(cal, null);
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToBigInteger() {
        Calendar cal = calendarFromEpoch(2L);
        BigInteger expected = BigInteger.valueOf(2L * 1_000_000L);
        assertEquals(expected, CalendarConversions.toBigInteger(cal, null));
    }

    @Test
    public void testClone() {
        Calendar original = calendarFromEpoch(555L);
        Calendar copy = CalendarConversions.clone(original, null);
        assertNotSame(original, copy);
        assertEquals(original.getTimeInMillis(), copy.getTimeInMillis());
        assertEquals(original.getTimeZone(), copy.getTimeZone());
    }

    @Test
    public void testCreate() {
        long epoch = 1_234_567_890L;
        Converter converter = mockConverterWithTimeZone(TimeZone.getTimeZone("UTC"));
        Calendar created = CalendarConversions.create(epoch, converter);
        assertEquals(epoch, created.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), created.getTimeZone());
    }

    @Test
    public void testToOffsetDateTime() {
        Calendar cal = calendarFromEpoch(1_600_000_000_000L); // UTC
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, null);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC), odt);
    }

    @Test
    public void testToMap() {
        Calendar cal = calendarFromEpoch(1_600_000_000_123L); // includes milliseconds
        cal.set(Calendar.YEAR, 2020);
        cal.set(Calendar.MONTH, Calendar.SEPTEMBER); // 8 (zero‑based)
        cal.set(Calendar.DAY_OF_MONTH, 13);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 26);
        cal.set(Calendar.SECOND, 40);
        cal.set(Calendar.MILLISECOND, 123);

        Map<String, Object> map = CalendarConversions.toMap(cal, null);
        assertEquals("2020-09-13", map.get(MapConversions.DATE));
        assertEquals("12:26:40.123", map.get(MapConversions.TIME));
        assertEquals("UTC", map.get(MapConversions.ZONE));
        assertEquals(1_600_000_000_123L, map.get(MapConversions.EPOCH_MILLIS));
    }

    // ------------------------------------------------------------------------
    // Edge‑case / exception tests
    // ------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        CalendarConversions.toZonedDateTime(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        CalendarConversions.toZonedDateTime("not a calendar", null);
    }

    @Test(expected = NullPointerException.class)
    public void testCreate_NullConverter() {
        CalendarConversions.create(0L, null);
    }

    @Test
    public void testCreate_ConverterWithNullOptions() {
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(null);
        try {
            CalendarConversions.create(0L, converter);
            fail("Expected NullPointerException because options are null");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testToBigDecimal_ZeroEpoch() {
        Calendar cal = calendarFromEpoch(0L);
        BigDecimal result = CalendarConversions.toBigDecimal(cal, null);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    public void testToMap_ZeroMilliseconds() {
        Calendar cal = calendarFromEpoch(0L);
        cal.set(Calendar.YEAR, 1970);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        Map<String, Object> map = CalendarConversions.toMap(cal, null);
        assertEquals("1970-01-01", map.get(MapConversions.DATE));
        assertEquals("00:00:00.0", map.get(MapConversions.TIME));
        assertEquals("UTC", map.get(MapConversions.ZONE));
        assertEquals(0L, map.get(MapConversions.EPOCH_MILLIS));
    }
}
