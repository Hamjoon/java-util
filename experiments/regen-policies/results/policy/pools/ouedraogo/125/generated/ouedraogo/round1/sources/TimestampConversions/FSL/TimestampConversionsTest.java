package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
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

import static org.junit.Assert.*;

public class TimestampConversionsTest {

    /** Helper to create a Converter with a specific ZoneId/TimeZone. */
    private static Converter createConverter(ZoneId zoneId) {
        // ConverterOptions is assumed to have a public no‑arg constructor and setters for zone and time‑zone.
        // The library’s default behaviour uses the system defaults, but we set them explicitly for reproducibility.
        ConverterOptions options = new ConverterOptions();
        // Use reflection only if the setters are not public; otherwise call them directly.
        try {
            // try the usual setter names
            options.getClass().getMethod("setZoneId", ZoneId.class).invoke(options, zoneId);
            options.getClass().getMethod("setTimeZone", TimeZone.class).invoke(options, TimeZone.getTimeZone(zoneId));
        } catch (Exception ignored) {
            // If the library already initialises the defaults to the supplied zone, we ignore.
        }
        return new Converter(options);
    }

    @Test
    public void testToDouble_NoNanos() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        // 2021‑01‑01T12:34:56Z  (no nanos)
        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2021, 1, 1, 12, 34, 56));
        ts.setNanos(0);

        double actual = TimestampConversions.toDouble(ts, converter);

        // Expected: seconds since epoch + nanos/1_000_000_000
        Instant instant = ts.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;

        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToDouble_WithNanos() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        // 2022‑02‑02T03:04:05.123456789Z
        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2022, 2, 2, 3, 4, 5));
        ts.setNanos(123_456_789);

        double actual = TimestampConversions.toDouble(ts, converter);

        Instant instant = ts.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;

        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigDecimal() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2020, 5, 15, 10, 20, 30));
        ts.setNanos(987_654_321);

        BigDecimal actual = TimestampConversions.toBigDecimal(ts, converter);

        Instant instant = ts.toInstant();
        BigDecimal seconds = BigDecimal.valueOf(instant.getEpochSecond());
        BigDecimal nanos = BigDecimal.valueOf(instant.getNano(), 9); // scale 9 → fraction of a second
        BigDecimal expected = seconds.add(nanos);

        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToBigInteger() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2019, 12, 31, 23, 59, 59));
        ts.setNanos(0);

        BigInteger actual = TimestampConversions.toBigInteger(ts, converter);
        BigInteger expected = BigInteger.valueOf(ts.toInstant().getEpochSecond());

        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        ZoneId zone = ZoneId.of("America/New_York");
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2023, 3, 10, 8, 15, 0));
        ts.setNanos(0);

        LocalDateTime actual = TimestampConversions.toLocalDateTime(ts, converter);
        LocalDateTime expected = ts.toInstant().atZone(zone).toLocalDateTime();

        assertEquals(expected, actual);
    }

    @Test
    public void testToDuration() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(1970, 1, 1, 0, 0, 10));
        ts.setNanos(500_000_000); // 10.5 seconds after epoch

        Duration actual = TimestampConversions.toDuration(ts, converter);
        Duration expected = Duration.between(Instant.EPOCH, ts.toInstant());

        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2021, 7, 1, 12, 0, 0));
        ts.setNanos(0);

        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(ts, converter);
        OffsetDateTime expected = ts.toInstant().atZone(zone).toOffsetDateTime();

        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        Converter converter = createConverter(zone);

        Timestamp ts = new Timestamp(1_600_000_000_000L); // a known epoch milli
        ts.setNanos(0);

        Calendar cal = TimestampConversions.toCalendar(ts, converter);
        assertEquals(TimeZone.getTimeZone(zone), cal.getTimeZone());
        assertEquals(ts.getTime(), cal.getTimeInMillis());
    }

    @Test
    public void testToDate() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2000, 1, 1, 0, 0, 0));
        ts.setNanos(0);

        Date actual = TimestampConversions.toDate(ts, converter);
        Date expected = Date.from(ts.toInstant());

        assertEquals(expected, actual);
    }

    @Test
    public void testToSqlDate() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        Timestamp ts = new Timestamp(1_234_567_890_123L);
        ts.setNanos(0);

        java.sql.Date actual = TimestampConversions.toSqlDate(ts, converter);
        java.sql.Date expected = new java.sql.Date(ts.getTime());

        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        Timestamp ts = new Timestamp(9_876_543_210L);
        ts.setNanos(0);

        long actual = TimestampConversions.toLong(ts, converter);
        assertEquals(ts.getTime(), actual);
    }

    @Test
    public void testToString_WholeSeconds() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2021, 12, 31, 23, 59, 59));
        ts.setNanos(0);

        String actual = TimestampConversions.toString(ts, converter);
        String expected = ts.toInstant()
                .atZone(zone)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"));

        assertEquals(expected, actual);
    }

    @Test
    public void testToString_Millis() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2022, 1, 1, 0, 0, 0));
        ts.setNanos(123_000_000); // exactly 123 ms

        String actual = TimestampConversions.toString(ts, converter);
        String expected = ts.toInstant()
                .atZone(zone)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"));

        assertEquals(expected, actual);
    }

    @Test
    public void testToString_Nanos() {
        ZoneId zone = ZoneOffset.UTC;
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2022, 1, 1, 0, 0, 0));
        ts.setNanos(123_456_789); // not a clean millisecond

        String actual = TimestampConversions.toString(ts, converter);
        String expected = ts.toInstant()
                .atZone(zone)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSSXXX"));

        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        ZoneId zone = ZoneId.of("America/Los_Angeles");
        Converter converter = createConverter(zone);

        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2020, 6, 15, 13, 45, 30));
        ts.setNanos(250_000_000); // 250 ms

        Map<String, Object> map = TimestampConversions.toMap(ts, converter);

        // Expected OffsetDateTime
        OffsetDateTime odt = ts.toInstant().atZone(zone).toOffsetDateTime();

        assertEquals(odt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(odt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(zone.toString(), map.get(MapConversions.ZONE));
        assertEquals(ts.getTime(), map.get(MapConversions.EPOCH_MILLIS));
        assertEquals(odt.getNano(), map.get(MapConversions.NANOS));
    }
}
