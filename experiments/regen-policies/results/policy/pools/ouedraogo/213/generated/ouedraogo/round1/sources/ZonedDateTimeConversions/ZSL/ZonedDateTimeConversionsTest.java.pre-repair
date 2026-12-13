package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.BeforeClass;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ZonedDateTimeConversionsTest {

    // Fixed instant for deterministic testing: 2021‑01‑01T00:00:00.123Z
    private static final Instant FIXED_INSTANT = Instant.ofEpochMilli(1_609_459_200_123L);
    private static final ZoneId UTC = ZoneId.of("UTC");
    private static final ZonedDateTime ZDT_UTC = ZonedDateTime.ofInstant(FIXED_INSTANT, UTC);
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    @BeforeClass
    public static void setUpClass() {
        // Force the JVM default zone / timezone to UTC so that ConverterOptions (which uses the defaults)
        // will also be UTC. This makes the test deterministic on any host machine.
        System.setProperty("user.timezone", "UTC");
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @Test
    public void testToLong() {
        long expected = FIXED_INSTANT.toEpochMilli();
        long actual = ZonedDateTimeConversions.toLong(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToInstant() {
        Instant actual = ZonedDateTimeConversions.toInstant(ZDT_UTC, CONVERTER);
        assertEquals(FIXED_INSTANT, actual);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime expected = LocalDateTime.ofInstant(FIXED_INSTANT, UTC);
        LocalDateTime actual = ZonedDateTimeConversions.toLocalDateTime(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        LocalDate expected = LocalDate.ofInstant(FIXED_INSTANT, UTC);
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        LocalTime expected = LocalTime.ofInstant(FIXED_INSTANT, UTC);
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime expected = OffsetDateTime.ofInstant(FIXED_INSTANT, ZoneOffset.UTC);
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong atomic = ZonedDateTimeConversions.toAtomicLong(ZDT_UTC, CONVERTER);
        assertEquals(FIXED_INSTANT.toEpochMilli(), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(ZDT_UTC, CONVERTER);
        assertEquals(FIXED_INSTANT.toEpochMilli(), ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Calendar cal = ZonedDateTimeConversions.toCalendar(ZDT_UTC, CONVERTER);
        assertEquals(FIXED_INSTANT.toEpochMilli(), cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(ZDT_UTC, CONVERTER);
        java.sql.Date expected = java.sql.Date.valueOf(LocalDate.ofInstant(FIXED_INSTANT, UTC));
        assertEquals(expected, sqlDate);
    }

    @Test
    public void testToDate() {
        Date date = ZonedDateTimeConversions.toDate(ZDT_UTC, CONVERTER);
        assertEquals(FIXED_INSTANT.toEpochMilli(), date.getTime());
    }

    @Test
    public void testToBigInteger() {
        // Assuming InstantConversions.toBigInteger returns the epoch milli as a BigInteger
        BigInteger expected = BigInteger.valueOf(FIXED_INSTANT.toEpochMilli());
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        // Assuming InstantConversions.toBigDecimal returns the epoch milli as a BigDecimal
        BigDecimal expected = BigDecimal.valueOf(FIXED_INSTANT.toEpochMilli());
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(ZDT_UTC, CONVERTER);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToYear() {
        Year expected = Year.of(2021);
        Year actual = ZonedDateTimeConversions.toYear(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYearMonth() {
        YearMonth expected = YearMonth.of(2021, 1);
        YearMonth actual = ZonedDateTimeConversions.toYearMonth(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMonthDay() {
        MonthDay expected = MonthDay.of(1, 1);
        MonthDay actual = ZonedDateTimeConversions.toMonthDay(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        String expected = ZDT_UTC.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        String actual = ZonedDateTimeConversions.toString(ZDT_UTC, CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Map<String, Object> map = ZonedDateTimeConversions.toMap(ZDT_UTC, CONVERTER);
        assertNotNull(map);
        assertTrue(map.containsKey(MapConversions.ZONED_DATE_TIME));
        assertEquals(ZonedDateTimeConversions.toString(ZDT_UTC, CONVERTER), map.get(MapConversions.ZONED_DATE_TIME));
    }
}
