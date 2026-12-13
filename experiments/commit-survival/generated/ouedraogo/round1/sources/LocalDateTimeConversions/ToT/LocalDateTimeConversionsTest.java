package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalDateTimeConversionsTest {

    // Helper method to create a Converter with the desired ZoneId/TimeZone
    private static Converter createConverter(ZoneId zoneId, TimeZone timeZone) {
        // Assuming ConverterOptions has a public constructor that accepts ZoneId and TimeZone.
        // If the actual API differs, adjust accordingly.
        ConverterOptions options = new ConverterOptions(zoneId, timeZone);
        return new Converter(options);
    }

    // A fixed point in time used across many tests to avoid flakiness with “now”.
    private static final LocalDateTime FIXED_LDT = LocalDateTime.of(2023, Month.MARCH, 15, 12, 30, 45, 123_000_000);
    private static final ZoneId ZONE_UTC = ZoneId.of("UTC");
    private static final TimeZone TZ_UTC = TimeZone.getTimeZone("UTC");
    private static final ZoneId ZONE_NEWYORK = ZoneId.of("America/New_York");
    private static final TimeZone TZ_NEWYORK = TimeZone.getTimeZone("America/New_York");

    @Test
    public void testToZonedDateTime_Utc() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(FIXED_LDT, converter);
        assertEquals(FIXED_LDT, result.toLocalDateTime());
        assertEquals(ZONE_UTC, result.getZone());
    }

    @Test
    public void testToZonedDateTime_NewYork() {
        Converter converter = createConverter(ZONE_NEWYORK, TZ_NEWYORK);
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(FIXED_LDT, converter);
        assertEquals(FIXED_LDT, result.toLocalDateTime());
        assertEquals(ZONE_NEWYORK, result.getZone());
    }

    @Test
    public void testToOffsetDateTime_Utc() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        OffsetDateTime offset = LocalDateTimeConversions.toOffsetDateTime(FIXED_LDT, converter);
        ZoneOffset expected = ZoneOffset.UTC;
        assertEquals(expected, offset.getOffset());
        assertEquals(FIXED_LDT, offset.toLocalDateTime());
    }

    @Test
    public void testToOffsetDateTime_NewYork() {
        Converter converter = createConverter(ZONE_NEWYORK, TZ_NEWYORK);
        OffsetDateTime offset = LocalDateTimeConversions.toOffsetDateTime(FIXED_LDT, converter);
        // Determine expected offset for the fixed instant
        long epochMilli = FIXED_LDT.atZone(ZONE_NEWYORK).toInstant().toEpochMilli();
        ZoneOffset expected = ZoneOffset.ofTotalSeconds(TZ_NEWYORK.getOffset(epochMilli).getTotalSeconds());
        assertEquals(expected, offset.getOffset());
        assertEquals(FIXED_LDT, offset.toLocalDateTime());
    }

    @Test
    public void testToInstant() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        Instant instant = LocalDateTimeConversions.toInstant(FIXED_LDT, converter);
        Instant expected = FIXED_LDT.atZone(ZONE_UTC).toInstant();
        assertEquals(expected, instant);
    }

    @Test
    public void testToLong() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        long epochMilli = LocalDateTimeConversions.toLong(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli();
        assertEquals(expected, epochMilli);
    }

    @Test
    public void testToDouble() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        double d = LocalDateTimeConversions.toDouble(FIXED_LDT, converter);
        // InstantConversions.toDouble is assumed to return epoch milli as double
        double expected = (double) FIXED_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli();
        assertEquals(expected, d, 0.0);
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = createConverter(ZONE_NEWYORK, TZ_NEWYORK);
        LocalDateTime ldt = LocalDateTimeConversions.toLocalDateTime(FIXED_LDT, converter);
        assertEquals(FIXED_LDT, ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        LocalDate date = LocalDateTimeConversions.toLocalDate(FIXED_LDT, converter);
        assertEquals(FIXED_LDT.toLocalDate(), date);
    }

    @Test
    public void testToLocalTime() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        LocalTime time = LocalDateTimeConversions.toLocalTime(FIXED_LDT, converter);
        assertEquals(FIXED_LDT.toLocalTime(), time);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        AtomicLong atomic = LocalDateTimeConversions.toAtomicLong(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli();
        assertEquals(expected, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        Timestamp ts = LocalDateTimeConversions.toTimestamp(FIXED_LDT, converter);
        Instant expectedInstant = FIXED_LDT.atZone(ZONE_UTC).toInstant();
        assertEquals(Timestamp.from(expectedInstant), ts);
    }

    @Test
    public void testToCalendar_Utc() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        Calendar cal = LocalDateTimeConversions.toCalendar(FIXED_LDT, converter);
        assertEquals(TZ_UTC, cal.getTimeZone());
        assertEquals(FIXED_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_NewYork() {
        Converter converter = createConverter(ZONE_NEWYORK, TZ_NEWYORK);
        Calendar cal = LocalDateTimeConversions.toCalendar(FIXED_LDT, converter);
        assertEquals(TZ_NEWYORK, cal.getTimeZone());
        assertEquals(FIXED_LDT.atZone(ZONE_NEWYORK).toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli();
        assertEquals(expected, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        Date date = LocalDateTimeConversions.toDate(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli();
        assertEquals(expected, date.getTime());
    }

    @Test
    public void testToBigInteger() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        BigInteger bi = LocalDateTimeConversions.toBigInteger(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli();
        assertEquals(BigInteger.valueOf(expected), bi);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        BigDecimal bd = LocalDateTimeConversions.toBigDecimal(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(ZONE_UTC).toInstant().toEpochMilli();
        assertEquals(BigDecimal.valueOf(expected), bd);
    }

    @Test
    public void testToString() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        String s = LocalDateTimeConversions.toString(FIXED_LDT, converter);
        String expected = FIXED_LDT.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        assertEquals(expected, s);
    }

    @Test
    public void testToMap() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        Map<?, ?> map = LocalDateTimeConversions.toMap(FIXED_LDT, converter);
        assertTrue(map instanceof CompactLinkedMap);
        assertEquals(FIXED_LDT.toLocalDate().toString(), map.get("date"));
        assertEquals(FIXED_LDT.toLocalTime().toString(), map.get("time"));
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsNPE() {
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        // All methods start by casting the input to LocalDateTime, so a null should NPE.
        LocalDateTimeConversions.toZonedDateTime(null, converter);
    }

    @Test
    public void testEdgeCase_EndOfYear() {
        LocalDateTime endOfYear = LocalDateTime.of(1999, 12, 31, 23, 59, 59, 999_000_000);
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(endOfYear, converter);
        assertEquals(1999, zdt.getYear());
        assertEquals(12, zdt.getMonthValue());
        assertEquals(31, zdt.getDayOfMonth());
        assertEquals(23, zdt.getHour());
        assertEquals(59, zdt.getMinute());
        assertEquals(59, zdt.getSecond());
        assertEquals(999_000_000, zdt.getNano());
    }

    @Test
    public void testEdgeCase_LeapSecondSimulation() {
        // Java's java.time does not support 60 seconds, but we can test the last valid second of a minute.
        LocalDateTime leapSecond = LocalDateTime.of(2016, 12, 31, 23, 59, 59, 0);
        Converter converter = createConverter(ZONE_UTC, TZ_UTC);
        Instant instant = LocalDateTimeConversions.toInstant(leapSecond, converter);
        assertEquals(leapSecond.atZone(ZONE_UTC).toInstant(), instant);
    }
}
