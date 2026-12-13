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
import static org.hamcrest.Matchers.*;

public class TimestampConversionsTest {

    // Helper to create a Converter with default options (UTC zone)
    private static Converter defaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor that defaults to UTC.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void testToDouble() {
        Converter converter = defaultConverter();

        // Instant = 2023‑01‑02T03:04:05.123456789Z
        Instant instant = Instant.parse("2023-01-02T03:04:05.123456789Z");
        Timestamp ts = Timestamp.from(instant);

        double actual = TimestampConversions.toDouble(ts, converter);

        // Expected double = seconds + nanos / 1_000_000_000
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;

        assertEquals("Double conversion must match seconds + nanos", expected, actual, 1e-12);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = defaultConverter();

        Instant instant = Instant.parse("2023-01-02T03:04:05.123456789Z");
        Timestamp ts = Timestamp.from(instant);

        BigDecimal actual = TimestampConversions.toBigDecimal(ts, converter);

        // Build expected BigDecimal: seconds + nanos * 10⁻⁹
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));

        assertTrue("BigDecimal conversion must be equal",
                expected.compareTo(actual) == 0);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = defaultConverter();

        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        Timestamp ts = Timestamp.from(instant);

        BigInteger actual = TimestampConversions.toBigInteger(ts, converter);
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond());

        assertEquals("BigInteger conversion must equal epoch seconds", expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = defaultConverter();

        Instant instant = Instant.parse("2023-01-02T03:04:05.123Z");
        Timestamp ts = Timestamp.from(instant);

        LocalDateTime actual = TimestampConversions.toLocalDateTime(ts, converter);
        LocalDateTime expected = instant.atZone(converter.getOptions().getZoneId()).toLocalDateTime();

        assertEquals("LocalDateTime conversion must match", expected, actual);
    }

    @Test
    public void testToDuration() {
        Converter converter = defaultConverter();

        Instant instant = Instant.parse("2023-01-02T03:04:05.123456789Z");
        Timestamp ts = Timestamp.from(instant);

        Duration actual = TimestampConversions.toDuration(ts, converter);
        Duration expected = Duration.between(Instant.EPOCH, instant);

        assertEquals("Duration conversion must match", expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = defaultConverter();

        Instant instant = Instant.parse("2023-01-02T03:04:05.123Z");
        Timestamp ts = Timestamp.from(instant);

        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(ts, converter);
        OffsetDateTime expected = instant.atZone(converter.getOptions().getZoneId()).toOffsetDateTime();

        assertEquals("OffsetDateTime conversion must match", expected, actual);
    }

    @Test
    public void testToCalendar() {
        Converter converter = defaultConverter();

        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        Timestamp ts = Timestamp.from(instant);

        Calendar actual = TimestampConversions.toCalendar(ts, converter);
        Calendar expected = Calendar.getInstance(converter.getOptions().getTimeZone());
        expected.setTimeInMillis(ts.getTime());

        assertEquals("Calendar time zone must match", expected.getTimeZone(), actual.getTimeZone());
        assertEquals("Calendar millis must match", expected.getTimeInMillis(), actual.getTimeInMillis());
    }

    @Test
    public void testToDate() {
        Converter converter = defaultConverter();

        Instant instant = Instant.parse("2023-01-02T03:04:05.123Z");
        Timestamp ts = Timestamp.from(instant);

        Date actual = TimestampConversions.toDate(ts, converter);
        Date expected = Date.from(instant);

        assertEquals("java.util.Date must match", expected, actual);
    }

    @Test
    public void testToSqlDate() {
        Converter converter = defaultConverter();

        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        Timestamp ts = Timestamp.from(instant);

        java.sql.Date actual = TimestampConversions.toSqlDate(ts, converter);
        java.sql.Date expected = new java.sql.Date(ts.getTime());

        assertEquals("java.sql.Date must match", expected, actual);
    }

    @Test
    public void testToLong() {
        Converter converter = defaultConverter();

        Instant instant = Instant.parse("2023-01-02T03:04:05.999Z");
        Timestamp ts = Timestamp.from(instant);

        long actual = TimestampConversions.toLong(ts, converter);
        long expected = ts.getTime();

        assertEquals("Long conversion must equal timestamp.getTime()", expected, actual);
    }

    @Test
    public void testToStringPatterns() {
        Converter converter = defaultConverter();

        // 1) No nanos
        Timestamp tsZero = Timestamp.from(Instant.parse("2023-01-02T03:04:05Z"));
        String sZero = TimestampConversions.toString(tsZero, converter);
        String expectedZero = tsZero.toInstant()
                .atZone(converter.getOptions().getZoneId())
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"));
        assertEquals("String pattern for whole seconds", expectedZero, sZero);

        // 2) Millisecond precision (nanos divisible by 1_000_000)
        Timestamp tsMillis = Timestamp.from(Instant.parse("2023-01-02T03:04:05.123Z"));
        String sMillis = TimestampConversions.toString(tsMillis, converter);
        String expectedMillis = tsMillis.toInstant()
                .atZone(converter.getOptions().getZoneId())
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"));
        assertEquals("String pattern for millisecond precision", expectedMillis, sMillis);

        // 3) Full nanosecond precision
        Timestamp tsNanos = Timestamp.from(Instant.parse("2023-01-02T03:04:05.123456789Z"));
        String sNanos = TimestampConversions.toString(tsNanos, converter);
        String expectedNanos = tsNanos.toInstant()
                .atZone(converter.getOptions().getZoneId())
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSSXXX"));
        assertEquals("String pattern for nanosecond precision", expectedNanos, sNanos);
    }

    @Test
    public void testToMap() {
        Converter converter = defaultConverter();

        // Use a timestamp with both date, time and nanoseconds
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-02T03:04:05.123456789Z"));

        Map<String, Object> map = TimestampConversions.toMap(ts, converter);

        // Verify required keys exist
        assertThat(map.keySet(), containsInAnyOrder(
                MapConversions.DATE,
                MapConversions.TIME,
                MapConversions.ZONE,
                MapConversions.EPOCH_MILLIS,
                MapConversions.NANOS));

        // Verify values
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, converter);
        assertEquals("DATE value must be ISO local date",
                odt.toLocalDate().toString(),
                map.get(MapConversions.DATE));
        assertEquals("TIME value must be ISO local time",
                odt.toLocalTime().toString(),
                map.get(MapConversions.TIME));
        assertEquals("ZONE value must be the converter zone id",
                converter.getOptions().getZoneId().toString(),
                map.get(MapConversions.ZONE));
        assertEquals("EPOCH_MILLIS must match timestamp.getTime()",
                ts.getTime(),
                map.get(MapConversions.EPOCH_MILLIS));
        assertEquals("NANOS must match offset date‑time nano",
                odt.getNano(),
                map.get(MapConversions.NANOS));
    }
}
