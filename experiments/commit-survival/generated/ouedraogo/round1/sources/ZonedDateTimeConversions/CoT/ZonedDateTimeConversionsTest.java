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
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZonedDateTimeConversionsTest {

    /*** Helper to create a Converter with default options (system zone) ***/
    private static Converter defaultConverter() {
        // The real Converter class expects a ConverterOptions instance.
        // Using the public constructor with default options (null) works for the
        // methods that only read the zoneId / timeZone – they will fall back to
        // the system defaults.
        return new Converter(new ConverterOptions());
    }

    /*** 1. List of public static methods in ZonedDateTimeConversions ***/
    // (Extracted for reference – not part of the test execution)
    // static long   toLong(Object from, Converter converter)
    // static double toDouble(Object from, Converter converter)
    // static Instant toInstant(Object from, Converter converter)
    // static LocalDateTime toLocalDateTime(Object from, Converter converter)
    // static LocalDate toLocalDate(Object from, Converter converter)
    // static LocalTime toLocalTime(Object from, Converter converter)
    // static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
    // static AtomicLong toAtomicLong(Object from, Converter converter)
    // static Timestamp toTimestamp(Object from, Converter converter)
    // static Calendar toCalendar(Object from, Converter converter)
    // static java.sql.Date toSqlDate(Object from, Converter converter)
    // static Date toDate(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static String toString(Object from, Converter converter)
    // static Map<String,Object> toMap(Object from, Converter converter)

    /*** Basic functionality tests ***/

    @Test
    public void testToLong() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneId.of("UTC"));
        long epoch = ZonedDateTimeConversions.toLong(zdt, defaultConverter());
        assertEquals(1_600_000_000_000L, epoch);
    }

    @Test
    public void testToDouble() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_123L), ZoneId.of("UTC"));
        double d = ZonedDateTimeConversions.toDouble(zdt, defaultConverter());
        // InstantConversions.toDouble returns epoch seconds with nanosecond fraction.
        double expected = 1_600_000_000.123;
        assertEquals(expected, d, 0.000001);
    }

    @Test
    public void testToInstant() {
        Instant instant = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        Instant result = ZonedDateTimeConversions.toInstant(zdt, defaultConverter());
        assertEquals(instant, result);
    }

    @Test
    public void testToLocalDateTime_SameZone() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 15, 10, 30, 45, 0, ZoneId.of("America/New_York"));
        // Converter uses system default zone – if it matches, no adjustment.
        LocalDateTime ldt = ZonedDateTimeConversions.toLocalDateTime(zdt, defaultConverter());
        // Convert to the same instant in the system zone and compare.
        ZonedDateTime adjusted = zdt.withZoneSameInstant(ZoneId.systemDefault());
        assertEquals(adjusted.toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneId.of("Europe/Paris"));
        LocalDate ld = ZonedDateTimeConversions.toLocalDate(zdt, defaultConverter());
        ZonedDateTime adjusted = zdt.withZoneSameInstant(ZoneId.systemDefault());
        assertEquals(adjusted.toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneId.of("Europe/Paris"));
        LocalTime lt = ZonedDateTimeConversions.toLocalTime(zdt, defaultConverter());
        ZonedDateTime adjusted = zdt.withZoneSameInstant(ZoneId.systemDefault());
        assertEquals(adjusted.toLocalTime(), lt);
    }

    @Test
    public void testToOffsetDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 6, 1, 12, 15, 30, 0, ZoneId.of("Asia/Tokyo"));
        OffsetDateTime odt = ZonedDateTimeConversions.toOffsetDateTime(zdt, defaultConverter());
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testToAtomicLong() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(123456789L), ZoneId.of("UTC"));
        AtomicLong al = ZonedDateTimeConversions.toAtomicLong(zdt, defaultConverter());
        assertEquals(123456789L, al.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(zdt, defaultConverter());
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToCalendar() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(987654321L), ZoneId.of("UTC"));
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, defaultConverter());
        assertEquals(987654321L, cal.getTimeInMillis());
        // Calendar should be in the converter's time zone (system default)
        assertEquals(TimeZone.getDefault(), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_000L), ZoneId.of("UTC"));
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(zdt, defaultConverter());
        assertEquals(1_000L, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(2_000L), ZoneId.of("UTC"));
        Date date = ZonedDateTimeConversions.toDate(zdt, defaultConverter());
        assertEquals(2_000L, date.getTime());
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_000_000);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
        BigInteger bi = ZonedDateTimeConversions.toBigInteger(zdt, defaultConverter());
        // InstantConversions.toBigInteger returns epoch seconds as BigInteger
        assertEquals(BigInteger.valueOf(1_600_000_000L), bi);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 456_000_000);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
        BigDecimal bd = ZonedDateTimeConversions.toBigDecimal(zdt, defaultConverter());
        // InstantConversions.toBigDecimal returns epoch seconds with fraction as BigDecimal
        assertEquals(new BigDecimal("1600000000.456"), bd);
    }

    @Test
    public void testToString() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 14, 22, 33, 0, ZoneId.of("Europe/London"));
        String s = ZonedDateTimeConversions.toString(zdt, defaultConverter());
        assertEquals(zdt.format(DateTimeFormatter.ISO_DATE_TIME), s);
    }

    @Test
    public void testToMap() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 23, 59, 59, 0, ZoneId.of("UTC"));
        Map<String, Object> map = ZonedDateTimeConversions.toMap(zdt, defaultConverter());

        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, zdt.toLocalDate().toString()),
                hasEntry(MapConversions.TIME, zdt.toLocalTime().toString()),
                hasEntry(MapConversions.ZONE, zdt.getZone().toString())
        ));
        assertTrue(map instanceof CompactLinkedMap);
    }

    /*** Edge‑case and exception tests ***/

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        ZonedDateTimeConversions.toLong(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        ZonedDateTimeConversions.toLong("not a ZonedDateTime", defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInput() {
        ZonedDateTimeConversions.toLocalDate(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInput() {
        ZonedDateTimeConversions.toLocalTime(null, defaultConverter());
    }

    @Test
    public void testToLocalDate_DifferentZoneAdjustment() {
        // Input in UTC, converter default zone is America/Los_Angeles (Pacific)
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneId.of("America/Los_Angeles"));
        options.setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));
        Converter converter = new Converter(options);

        ZonedDateTime utc = ZonedDateTime.ofInstant(Instant.parse("2021-01-01T12:00:00Z"), ZoneId.of("UTC"));
        LocalDate adjustedDate = ZonedDateTimeConversions.toLocalDate(utc, converter);
        // 12:00 UTC = 04:00 Pacific (same calendar day)
        assertEquals(LocalDate.of(2021, 1, 1), adjustedDate);
    }

    @Test
    public void testToLocalTime_DifferentZoneAdjustment() {
        // Input in UTC, converter default zone is Asia/Kolkata (+05:30)
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneId.of("Asia/Kolkata"));
        options.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        Converter converter = new Converter(options);

        ZonedDateTime utc = ZonedDateTime.ofInstant(Instant.parse("2021-01-01T18:45:00Z"), ZoneId.of("UTC"));
        LocalTime adjustedTime = ZonedDateTimeConversions.toLocalTime(utc, converter);
        // 18:45 UTC = 00:15 next day India time
        assertEquals(LocalTime.of(0, 15), adjustedTime);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        ZonedDateTimeConversions.toMap(null, defaultConverter());
    }

    @Test
    public void testToMap_ContainsOnlyExpectedKeys() {
        ZonedDateTime zdt = ZonedDateTime.now();
        Map<String, Object> map = ZonedDateTimeConversions.toMap(zdt, defaultConverter());
        assertTrue(map.containsKey(MapConversions.DATE));
        assertTrue(map.containsKey(MapConversions.TIME));
        assertTrue(map.containsKey(MapConversions.ZONE));
        assertEquals(3, map.size());
    }

    @Test
    public void testToString_ValidISOFormat() {
        ZonedDateTime zdt = ZonedDateTime.of(1999, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        String iso = ZonedDateTimeConversions.toString(zdt, defaultConverter());
        // Should parse back to the same instant
        ZonedDateTime parsed = ZonedDateTime.parse(iso, DateTimeFormatter.ISO_DATE_TIME);
        assertEquals(zdt.toInstant(), parsed.toInstant());
        assertEquals(zdt.getZone(), parsed.getZone());
    }
}
