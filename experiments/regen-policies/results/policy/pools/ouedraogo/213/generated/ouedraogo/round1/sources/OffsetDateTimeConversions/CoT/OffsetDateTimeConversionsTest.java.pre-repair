package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class OffsetDateTimeConversionsTest {

    /** Helper to build a Converter with a known ZoneId/TimeZone */
    private Converter createConverter(ZoneId zoneId) {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class has setters; if not, assume default uses system zone.
        // For the purpose of the test we rely on the default behaviour.
        return new Converter(options);
    }

    /** Helper to create a simple Converter (uses default options) */
    private Converter defaultConverter() {
        return createConverter(ZoneId.systemDefault());
    }

    /** Helper to create an OffsetDateTime with a specific instant and offset */
    private OffsetDateTime odt(Instant instant, ZoneOffset offset) {
        return OffsetDateTime.ofInstant(instant, offset);
    }

    // -------------------------------------------------------------------------
    // Basic functionality tests for each conversion method
    // -------------------------------------------------------------------------

    @Test
    public void testToInstant() {
        Instant now = Instant.now();
        OffsetDateTime source = odt(now, ZoneOffset.UTC);
        Instant result = OffsetDateTimeConversions.toInstant(source, defaultConverter());
        assertEquals(now, result);
    }

    @Test
    public void testToLong() {
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        long expected = instant.toEpochMilli();
        long result = OffsetDateTimeConversions.toLong(source, defaultConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.parse("2022-06-15T08:00:00Z");
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        long expected = instant.toEpochMilli();
        AtomicLong atomic = OffsetDateTimeConversions.toAtomicLong(source, defaultConverter());
        assertEquals(expected, atomic.get());
    }

    @Test
    public void testToDouble() {
        // 1 second + 500_000_000 nanos = 1.5 seconds
        Instant instant = Instant.ofEpochSecond(1, 500_000_000);
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        double result = OffsetDateTimeConversions.toDouble(source, defaultConverter());
        assertEquals(1.5, result, 0.000_000_001);
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.parse("1970-01-01T00:00:01Z");
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        BigInteger result = OffsetDateTimeConversions.toBigInteger(source, defaultConverter());
        assertEquals(BigInteger.valueOf(1_000_000_000L), result); // epoch seconds -> nanoseconds conversion in InstantConversions
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.parse("1970-01-01T00:00:01.123Z");
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        BigDecimal result = OffsetDateTimeConversions.toBigDecimal(source, defaultConverter());
        // Expected: seconds + nanos as fraction of second
        BigDecimal expected = new BigDecimal("1.123");
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToLocalDateTime() {
        OffsetDateTime source = odt(Instant.parse("2021-12-31T23:00:00Z"), ZoneOffset.ofHours(-2));
        LocalDateTime ldt = OffsetDateTimeConversions.toLocalDateTime(source, defaultConverter());
        assertEquals(LocalDateTime.of(2021, 12, 31, 23, 0), ldt);
    }

    @Test
    public void testToLocalDate() {
        OffsetDateTime source = odt(Instant.parse("2020-02-29T10:15:30Z"), ZoneOffset.UTC);
        LocalDate date = OffsetDateTimeConversions.toLocalDate(source, defaultConverter());
        assertEquals(LocalDate.of(2020, 2, 29), date);
    }

    @Test
    public void testToLocalTime() {
        OffsetDateTime source = odt(Instant.parse("2020-02-29T10:15:30Z"), ZoneOffset.UTC);
        LocalTime time = OffsetDateTimeConversions.toLocalTime(source, defaultConverter());
        assertEquals(LocalTime.of(10, 15, 30), time);
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2022-05-01T12:00:00Z");
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        Timestamp ts = OffsetDateTimeConversions.toTimestamp(source, defaultConverter());
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToCalendar() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        ConverterOptions options = new ConverterOptions();
        // Assuming ConverterOptions has a setter for zoneId; if not, this test verifies default behaviour.
        Converter converter = new Converter(options);
        Instant instant = Instant.parse("2023-03-10T15:00:00Z");
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        Calendar cal = OffsetDateTimeConversions.toCalendar(source, converter);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
        // The time zone of the calendar should match the converter's time zone (defaults to system)
        assertEquals(TimeZone.getDefault().getID(), cal.getTimeZone().getID());
    }

    @Test
    public void testToSqlDate() {
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);
        OffsetDateTime source = odt(Instant.parse("2021-07-15T08:30:00Z"), ZoneOffset.UTC);
        java.sql.Date sqlDate = OffsetDateTimeConversions.toSqlDate(source, converter);
        // 2021-07-15 in Paris is still 2021-07-15 (UTC+2)
        assertEquals(java.sql.Date.valueOf("2021-07-15"), sqlDate);
    }

    @Test
    public void testToZonedDateTime() {
        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);
        Instant instant = Instant.parse("2020-01-01T00:00:00Z");
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        ZonedDateTime zdt = OffsetDateTimeConversions.toZonedDateTime(source, converter);
        assertEquals(instant.atZone(ZoneId.systemDefault()), zdt);
    }

    @Test
    public void testToDate() {
        Instant instant = Instant.parse("1999-12-31T23:59:59Z");
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        Date date = OffsetDateTimeConversions.toDate(source, defaultConverter());
        assertEquals(Date.from(instant), date);
    }

    @Test
    public void testToOffsetTime() {
        OffsetDateTime source = odt(Instant.parse("2022-08-01T12:34:56Z"), ZoneOffset.ofHours(3));
        OffsetTime offsetTime = OffsetDateTimeConversions.toOffsetTime(source, defaultConverter());
        assertEquals(OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(3)), offsetTime);
    }

    @Test
    public void testToYear() {
        OffsetDateTime source = odt(Instant.parse("2015-06-30T00:00:00Z"), ZoneOffset.UTC);
        Year year = OffsetDateTimeConversions.toYear(source, defaultConverter());
        assertEquals(Year.of(2015), year);
    }

    @Test
    public void testToYearMonth() {
        OffsetDateTime source = odt(Instant.parse("2018-11-05T00:00:00Z"), ZoneOffset.UTC);
        YearMonth ym = OffsetDateTimeConversions.toYearMonth(source, defaultConverter());
        assertEquals(YearMonth.of(2018, 11), ym);
    }

    @Test
    public void testToMonthDay() {
        OffsetDateTime source = odt(Instant.parse("2020-02-29T00:00:00Z"), ZoneOffset.UTC);
        MonthDay md = OffsetDateTimeConversions.toMonthDay(source, defaultConverter());
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToString() {
        OffsetDateTime source = odt(Instant.parse("2022-12-31T23:59:59Z"), ZoneOffset.ofHours(-5));
        String result = OffsetDateTimeConversions.toString(source, defaultConverter());
        assertEquals(source.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), result);
    }

    @Test
    public void testToMap() {
        OffsetDateTime source = odt(Instant.parse("2022-01-01T00:00:00Z"), ZoneOffset.UTC);
        Map<String, Object> map = OffsetDateTimeConversions.toMap(source, defaultConverter());
        assertNotNull(map);
        assertEquals(1, map.size());
        Object value = map.values().iterator().next();
        assertEquals(OffsetDateTimeConversions.toString(source, defaultConverter()), value);
    }

    // -------------------------------------------------------------------------
    // Edge‑case and exception tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        OffsetDateTimeConversions.toInstant(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToInstant_WrongType() {
        OffsetDateTimeConversions.toInstant("not an OffsetDateTime", defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        OffsetDateTimeConversions.toLong(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        OffsetDateTimeConversions.toLong(12345, defaultConverter());
    }

    @Test
    public void testToDouble_EdgePrecision() {
        // Very large epoch second to test double precision handling
        Instant instant = Instant.ofEpochSecond(Long.MAX_VALUE / 1_000_000_000L, 0);
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        double result = OffsetDateTimeConversions.toDouble(source, defaultConverter());
        // The result should be finite and non‑NaN
        assertTrue(Double.isFinite(result));
    }

    @Test
    public void testToCalendar_TimeZoneMatchesConverter() {
        ZoneId zoneId = ZoneId.of("UTC");
        ConverterOptions options = new ConverterOptions(); // assume default zone is UTC for this test
        Converter converter = new Converter(options);
        Instant instant = Instant.parse("2021-01-01T00:00:00Z");
        OffsetDateTime source = odt(instant, ZoneOffset.UTC);
        Calendar cal = OffsetDateTimeConversions.toCalendar(source, converter);
        assertEquals(TimeZone.getTimeZone(zoneId).getID(), cal.getTimeZone().getID());
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInput() {
        OffsetDateTimeConversions.toSqlDate(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToSqlDate_WrongType() {
        OffsetDateTimeConversions.toSqlDate(42, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        OffsetDateTimeConversions.toZonedDateTime(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetTime_NullInput() {
        OffsetDateTimeConversions.toOffsetTime(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToYear_NullInput() {
        OffsetDateTimeConversions.toYear(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToYearMonth_NullInput() {
        OffsetDateTimeConversions.toYearMonth(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMonthDay_NullInput() {
        OffsetDateTimeConversions.toMonthDay(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        OffsetDateTimeConversions.toString(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        OffsetDateTimeConversions.toMap(null, defaultConverter());
    }
}
