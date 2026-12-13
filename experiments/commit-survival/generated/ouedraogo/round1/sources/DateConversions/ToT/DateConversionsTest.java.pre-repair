package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateConversionsTest {

    /** Helper to create a mock Converter that returns a fixed ZoneId. */
    private static Converter mockConverter(ZoneId zoneId) {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    @Test
    public void testToZonedDateTime() {
        Date now = new Date();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        ZonedDateTime zdt = DateConversions.toZonedDateTime(now, converter);
        assertEquals(Instant.ofEpochMilli(now.getTime()), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        Converter converter = mockConverter(ZoneId.of("UTC"));
        DateConversions.toZonedDateTime(null, converter);
    }

    @Test
    public void testToLong() {
        Date date = new Date(123456789L);
        Converter converter = mockConverter(ZoneId.systemDefault());
        long result = DateConversions.toLong(date, converter);
        assertEquals(123456789L, result);
    }

    @Test
    public void testToDouble() {
        Date date = new Date(1500L); // 1.5 seconds
        Converter converter = mockConverter(ZoneId.systemDefault());
        double d = DateConversions.toDouble(date, converter);
        assertEquals(1.5, d, 0.000001);
    }

    @Test
    public void testToSqlDate() {
        Date date = new Date(987654321L);
        Converter converter = mockConverter(ZoneId.systemDefault());
        java.sql.Date sqlDate = DateConversions.toSqlDate(date, converter);
        assertEquals(date.getTime(), sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Date date = new Date(55555555L);
        Converter converter = mockConverter(ZoneId.systemDefault());
        Date result = DateConversions.toDate(date, converter);
        assertEquals(date.getTime(), result.getTime());
        assertNotSame(date, result); // should be a new instance
    }

    @Test
    public void testToTimestamp() {
        Date date = new Date(12345L);
        Converter converter = mockConverter(ZoneId.systemDefault());
        Timestamp ts = DateConversions.toTimestamp(date, converter);
        assertEquals(date.getTime(), ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Date date = new Date(7777777L);
        Converter converter = mockConverter(ZoneId.systemDefault());
        Calendar cal = DateConversions.toCalendar(date, converter);
        assertEquals(date.getTime(), cal.getTimeInMillis());
    }

    @Test
    public void testToBigDecimal() {
        Date date = new Date(1_234_567_890L); // epoch millis
        Converter converter = mockConverter(ZoneId.systemDefault());

        // Expected: epochMillis / 1_000_000_000 with scale 9, rounding down
        BigDecimal expected = new BigDecimal(date.getTime())
                .divide(new BigDecimal("1000000000"), 9, RoundingMode.DOWN);

        BigDecimal result = DateConversions.toBigDecimal(date, converter);
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToInstant_WithUtilDate() {
        Date date = new Date(321L);
        Converter converter = mockConverter(ZoneId.systemDefault());
        Instant instant = DateConversions.toInstant(date, converter);
        assertEquals(date.toInstant(), instant);
    }

    @Test
    public void testToInstant_WithSqlDate() {
        java.sql.Date sqlDate = new java.sql.Date(654L);
        Converter converter = mockConverter(ZoneId.systemDefault());
        Instant instant = DateConversions.toInstant(sqlDate, converter);
        // sqlDate extends java.util.Date, but the method creates a new java.util.Date internally
        assertEquals(Instant.ofEpochMilli(sqlDate.getTime()), instant);
    }

    @Test
    public void testToOffsetDateTime() {
        Date date = new Date(0L);
        Converter converter = mockConverter(ZoneId.of("America/New_York"));
        OffsetDateTime odt = DateConversions.toOffsetDateTime(date, converter);
        assertEquals(ZoneOffset.ofHours(-5), odt.getOffset()); // EST (no DST at epoch)
    }

    @Test
    public void testToLocalDateTime() {
        Date date = new Date(1_600_000_000_000L); // 2020-09-13T12:26:40Z
        Converter converter = mockConverter(ZoneId.of("UTC"));
        LocalDateTime ldt = DateConversions.toLocalDateTime(date, converter);
        assertEquals(LocalDateTime.ofInstant(date.toInstant(), ZoneId.of("UTC")), ldt);
    }

    @Test
    public void testToLocalDate() {
        Date date = new Date(0L);
        Converter converter = mockConverter(ZoneId.of("UTC"));
        LocalDate ld = DateConversions.toLocalDate(date, converter);
        assertEquals(LocalDate.ofEpochDay(0), ld);
    }

    @Test
    public void testToLocalTime() {
        Date date = new Date(3_600_000L); // 01:00:00 UTC
        Converter converter = mockConverter(ZoneId.of("UTC"));
        LocalTime lt = DateConversions.toLocalTime(date, converter);
        assertEquals(LocalTime.of(1, 0), lt);
    }

    @Test
    public void testToBigInteger() {
        Date date = new Date(9_876_543_210L);
        Converter converter = mockConverter(ZoneId.systemDefault());
        Instant instant = DateConversions.toInstant(date, converter);
        // Assuming InstantConversions.toBigInteger returns the epoch milli as BigInteger
        BigInteger expected = BigInteger.valueOf(instant.toEpochMilli());
        BigInteger result = DateConversions.toBigInteger(date, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToAtomicLong() {
        Date date = new Date(42L);
        Converter converter = mockConverter(ZoneId.systemDefault());
        AtomicLong al = DateConversions.toAtomicLong(date, converter);
        assertEquals(42L, al.get());
    }

    @Test
    public void testSqlDateToString() {
        java.sql.Date sqlDate = new java.sql.Date(1_600_000_000_123L);
        Converter converter = mockConverter(ZoneId.of("UTC"));
        String result = DateConversions.sqlDateToString(sqlDate, converter);
        // Expected format: yyyy-MM-dd'T'HH:mm:ss.SSS+00:00 (UTC offset)
        ZonedDateTime expectedZdt = Instant.ofEpochMilli(sqlDate.getTime()).atZone(ZoneId.of("UTC"));
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter();
        assertEquals(expectedZdt.format(fmt), result);
    }

    @Test
    public void testToString_Format() {
        Date date = new Date(1_600_000_000_123L);
        Converter converter = mockConverter(ZoneId.of("Europe/Paris"));
        String str = DateConversions.toString(date, converter);
        // Verify pattern: 2020-09-13T... with milliseconds and offset
        assertThat(str, matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+-]\\d{2}:\\d{2}"));
        // Verify that parsing back yields the same instant
        ZonedDateTime parsed = ZonedDateTime.parse(str, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"));
        assertEquals(date.toInstant(), parsed.toInstant());
    }

    @Test
    public void testToMap() {
        Date date = new Date(1_600_000_000_123L);
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = mockConverter(zone);
        Map<String, Object> map = DateConversions.toMap(date, converter);
        assertEquals(4, map.size());
        assertEquals(zone.toString(), map.get(MapConversions.ZONE));
        assertEquals(date.getTime(), map.get(MapConversions.EPOCH_MILLIS));
        ZonedDateTime zdt = DateConversions.toZonedDateTime(date, converter);
        assertEquals(zdt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(zdt.toLocalTime().toString(), map.get(MapConversions.TIME));
    }

    @Test(expected = ClassCastException.class)
    public void testMethodWithWrongTypeThrowsClassCastException() {
        Converter converter = mockConverter(ZoneId.systemDefault());
        // Pass a String where a Date is expected
        DateConversions.toLong("not a date", converter);
    }
}
