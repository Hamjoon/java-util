package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimestampConversionsTest {

    /** Helper to build a Converter that uses the supplied ZoneId/TimeZone. */
    private static Converter createConverter(ZoneId zoneId) {
        // ConverterOptions is assumed to have a public no‑arg constructor and setters for zone.
        ConverterOptions options = new ConverterOptions();
        // The real library exposes setters; we use reflection only if necessary.
        try {
            options.getClass().getMethod("setZoneId", ZoneId.class).invoke(options, zoneId);
            options.getClass().getMethod("setTimeZone", TimeZone.class).invoke(options, TimeZone.getTimeZone(zoneId));
        } catch (Exception e) {
            // If the library already defaults to the system zone, ignore.
        }
        return new Converter(options);
    }

    @Test
    public void testToDuration() {
        long epochMillis = 1_600_000_123_456L; // Arbitrary instant
        Timestamp ts = new Timestamp(epochMillis);
        ts.setNanos(123_456_789); // add sub‑millisecond precision

        Converter converter = createConverter(ZoneId.of("UTC"));
        Duration d = TimestampConversions.toDuration(ts, converter);

        // Expected duration = seconds since epoch + nanos part
        Instant instant = ts.toInstant();
        Duration expected = Duration.between(Instant.EPOCH, instant);
        assertEquals(expected, d);
    }

    @Test
    public void testToDouble() {
        long epochMillis = 1_600_000_123_456L;
        Timestamp ts = new Timestamp(epochMillis);
        ts.setNanos(987_654_321);

        Converter converter = createConverter(ZoneId.of("UTC"));
        double result = TimestampConversions.toDouble(ts, converter);

        Duration d = TimestampConversions.toDuration(ts, converter);
        double expected = d.getSeconds() + d.getNano() / 1_000_000_000d;
        assertEquals(expected, result, 0.0);
    }

    @Test
    public void testToBigDecimal() {
        long epochMillis = 1_500_000_000_123L;
        Timestamp ts = new Timestamp(epochMillis);
        ts.setNanos(555_555_555);

        Converter converter = createConverter(ZoneId.of("UTC"));
        BigDecimal bd = TimestampConversions.toBigDecimal(ts, converter);

        // Expected: epoch seconds as whole part, nanos as fraction
        Instant instant = ts.toInstant();
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToBigInteger() {
        long epochMillis = 1_234_567_890_123L;
        Timestamp ts = new Timestamp(epochMillis);
        ts.setNanos(123_456_789);

        Converter converter = createConverter(ZoneId.of("UTC"));
        BigInteger bi = TimestampConversions.toBigInteger(ts, converter);

        Duration d = TimestampConversions.toDuration(ts, converter);
        // Expected total nanoseconds as BigInteger
        BigInteger expected = BigInteger.valueOf(d.getSeconds()).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(d.getNano()));
        assertEquals(expected, bi);
    }

    @Test
    public void testToLocalDateTime_UTC() {
        // 2020‑01‑01T12:34:56.789Z
        Instant instant = Instant.parse("2020-01-01T12:34:56.789Z");
        Timestamp ts = Timestamp.from(instant);

        Converter converter = createConverter(ZoneId.of("UTC"));
        LocalDateTime ldt = TimestampConversions.toLocalDateTime(ts, converter);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
        assertEquals(expected, ldt);
    }

    @Test
    public void testToLocalDateTime_NonUTC() {
        // 2020‑06‑15T08:15:30.250‑04:00 (America/New_York)
        ZonedDateTime zdt = ZonedDateTime.of(
                2020, 6, 15, 8, 15, 30, 250_000_000,
                ZoneId.of("America/New_York"));
        Timestamp ts = Timestamp.from(zdt.toInstant());

        Converter converter = createConverter(ZoneId.of("America/New_York"));
        LocalDateTime ldt = TimestampConversions.toLocalDateTime(ts, converter);
        LocalDateTime expected = zdt.toLocalDateTime();
        assertEquals(expected, ldt);
    }

    @Test
    public void testToOffsetDateTime() {
        // 2021‑12‑31T23:59:59.999+02:00
        OffsetDateTime odt = OffsetDateTime.of(
                2021, 12, 31, 23, 59, 59, 999_000_000,
                ZoneOffset.ofHours(2));
        Timestamp ts = Timestamp.from(odt.toInstant());

        Converter converter = createConverter(ZoneId.of("Europe/Paris")); // +01:00 (standard) / +02:00 (DST)
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);

        // The result should represent the same instant, but expressed in the converter's zone.
        OffsetDateTime expected = odt.atZoneSameInstant(ZoneId.of("Europe/Paris")).toOffsetDateTime();
        assertEquals(expected, result);
    }

    @Test
    public void testToCalendar() {
        long epochMillis = 2_000_000_000_000L;
        Timestamp ts = new Timestamp(epochMillis);
        ts.setNanos(123_000_000);

        Converter converter = createConverter(ZoneId.of("Asia/Tokyo"));
        Calendar cal = TimestampConversions.toCalendar(ts, converter);

        assertEquals(TimeZone.getTimeZone("Asia/Tokyo"), cal.getTimeZone());
        assertEquals(epochMillis, cal.getTimeInMillis());
    }

    @Test
    public void testToMap() {
        // Using a timestamp with known date/time components
        ZonedDateTime zdt = ZonedDateTime.of(
                2022, 3, 14, 15, 9, 26, 535_000_000,
                ZoneId.of("Europe/London"));
        Timestamp ts = Timestamp.from(zdt.toInstant());

        Converter converter = createConverter(ZoneId.of("Europe/London"));
        Map<String, Object> map = TimestampConversions.toMap(ts, converter);

        // Verify map keys and values
        String dateStr = (String) map.get("date");
        String timeStr = (String) map.get("time");
        String zoneStr = (String) map.get("zone");
        Long epochMillis = (Long) map.get("epochMillis");
        Integer nanos = (Integer) map.get("nanos");

        assertEquals("2022-03-14", dateStr);
        assertEquals("15:09:26.535", timeStr); // default toString includes fraction if present
        assertEquals("Europe/London", zoneStr);
        assertEquals(ts.getTime(), epochMillis.longValue());
        assertEquals(zdt.getNano(), nanos.intValue());
    }

    @Test
    public void testRoundTripConversions() {
        // Verify that converting a Timestamp to various types and back yields the same instant.
        Timestamp original = Timestamp.from(Instant.parse("1999-12-31T23:59:59.999999999Z"));

        Converter converter = createConverter(ZoneId.of("UTC"));

        // Duration → BigInteger → back to Duration (via DurationConversions) not exposed,
        // but we can assert consistency of numeric representations.
        Duration d = TimestampConversions.toDuration(original, converter);
        BigInteger bi = TimestampConversions.toBigInteger(original, converter);
        assertEquals(BigInteger.valueOf(d.getSeconds()).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(d.getNano())), bi);
    }
}
