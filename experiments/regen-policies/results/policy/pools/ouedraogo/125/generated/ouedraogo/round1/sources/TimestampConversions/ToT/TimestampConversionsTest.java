package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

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

    /** a Converter that always uses UTC – the simplest, deterministic zone for testing */
    private static final Converter CONVERTER;

    static {
        // mock the options – we only need the zone / time‑zone information
        ConverterOptions mockOpts = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOpts.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(mockOpts.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        CONVERTER = new Converter(mockOpts);
    }

    /** Helper to create a Timestamp with the given instant and nanos (the nano part may be overridden). */
    private static Timestamp ts(Instant instant, int nanos) {
        Timestamp t = new Timestamp(instant.toEpochMilli());
        t.setNanos(nanos);
        return t;
    }

    @Test
    public void testToDouble() {
        // 2023‑03‑25T12:34:56.123456789Z
        Instant instant = Instant.parse("2023-03-25T12:34:56.123456789Z");
        Timestamp timestamp = ts(instant, 123_456_789);

        double actual = TimestampConversions.toDouble(timestamp, CONVERTER);

        // Expected double = seconds + nanos/1_000_000_000
        Duration d = Duration.between(Instant.EPOCH, instant);
        double expected = d.getSeconds() + d.getNano() / 1_000_000_000.0;
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigDecimal() {
        // 2021‑01‑01T00:00:00.500000000Z
        Instant instant = Instant.parse("2021-01-01T00:00:00.500Z");
        Timestamp timestamp = ts(instant, 500_000_000);

        BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, CONVERTER);

        // Expected = epoch seconds + nanos * 10^-9
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        assertTrue("BigDecimal values differ", expected.compareTo(actual) == 0);
    }

    @Test
    public void testToBigInteger() {
        // 1970‑01‑01T00:00:01.250Z  (1250 ms)
        Instant instant = Instant.ofEpochMilli(1250);
        Timestamp timestamp = ts(instant, 250_000_000);

        BigInteger actual = TimestampConversions.toBigInteger(timestamp, CONVERTER);

        // The conversion in InstantConversions is based on epoch milliseconds.
        BigInteger expected = BigInteger.valueOf(timestamp.getTime());
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        // 2000‑02‑29T23:59:59.999Z (leap day)
        Instant instant = Instant.parse("2000-02-29T23:59:59.999Z");
        Timestamp timestamp = ts(instant, 999_000_000);

        LocalDateTime actual = TimestampConversions.toLocalDateTime(timestamp, CONVERTER);
        LocalDateTime expected = instant.atZone(ZoneId.of("UTC")).toLocalDateTime();

        assertEquals(expected, actual);
    }

    @Test
    public void testToDuration() {
        // 1999‑12‑31T23:59:59Z (one second before epoch 2000)
        Instant instant = Instant.parse("1999-12-31T23:59:59Z");
        Timestamp timestamp = ts(instant, 0);

        Duration actual = TimestampConversions.toDuration(timestamp, CONVERTER);
        Duration expected = Duration.between(Instant.EPOCH, instant);

        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        // 2015‑06‑30T12:30:15.250Z
        Instant instant = Instant.parse("2015-06-30T12:30:15.250Z");
        Timestamp timestamp = ts(instant, 250_000_000);

        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(timestamp, CONVERTER);
        OffsetDateTime expected = instant.atZone(ZoneId.of("UTC")).toOffsetDateTime();

        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        // 2020‑05‑20T08:15:30.400Z
        Instant instant = Instant.parse("2020-05-20T08:15:30.400Z");
        Timestamp timestamp = ts(instant, 400_000_000);

        Calendar cal = TimestampConversions.toCalendar(timestamp, CONVERTER);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(timestamp.getTime(), cal.getTimeInMillis());
    }

    @Test
    public void testToDate() {
        // 2010‑10‑10T10:10:10.010Z
        Instant instant = Instant.parse("2010-10-10T10:10:10.010Z");
        Timestamp timestamp = ts(instant, 10_000_000);

        Date actual = TimestampConversions.toDate(timestamp, CONVERTER);
        Date expected = Date.from(instant);
        assertEquals(expected, actual);
    }

    @Test
    public void testToSqlDate() {
        // 1995‑12‑17T03:24:00Z (no nanos)
        Instant instant = Instant.parse("1995-12-17T03:24:00Z");
        Timestamp timestamp = ts(instant, 0);

        java.sql.Date actual = TimestampConversions.toSqlDate(timestamp, CONVERTER);
        java.sql.Date expected = new java.sql.Date(timestamp.getTime());

        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        // 2005‑07‑14T12:00:00.999Z
        Instant instant = Instant.parse("2005-07-14T12:00:00.999Z");
        Timestamp timestamp = ts(instant, 999_000_000);

        long actual = TimestampConversions.toLong(timestamp, CONVERTER);
        assertEquals(timestamp.getTime(), actual);
    }

    @Test
    public void testToString_WholeSeconds() {
        // Nanos = 0 -> pattern without fraction
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        Timestamp timestamp = ts(instant, 0);

        String actual = TimestampConversions.toString(timestamp, CONVERTER);
        String expected = instant.atZone(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"));
        assertEquals(expected, actual);
    }

    @Test
    public void testToString_Milliseconds() {
        // nanos divisible by 1_000_000 but not zero -> millisecond pattern
        Instant instant = Instant.parse("2022-01-01T00:00:00.123Z");
        Timestamp timestamp = ts(instant, 123_000_000);

        String actual = TimestampConversions.toString(timestamp, CONVERTER);
        String expected = instant.atZone(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"));
        assertEquals(expected, actual);
    }

    @Test
    public void testToString_Nanoseconds() {
        // nanos not divisible by 1_000_000 -> nanosecond pattern
        Instant instant = Instant.parse("2022-01-01T00:00:00.123456789Z");
        Timestamp timestamp = ts(instant, 123_456_789);

        String actual = TimestampConversions.toString(timestamp, CONVERTER);
        String expected = instant.atZone(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSSXXX"));
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        // 2019‑03‑15T10:20:30.987654321Z
        Instant instant = Instant.parse("2019-03-15T10:20:30.987654321Z");
        Timestamp timestamp = ts(instant, 987_654_321);

        Map<String, Object> map = TimestampConversions.toMap(timestamp, CONVERTER);

        // Expected values (MapConversions constants are assumed to be public static final Strings)
        OffsetDateTime odt = OffsetDateTime.ofInstant(instant, ZoneId.of("UTC"));

        assertThat(map, hasEntry(MapConversions.DATE, odt.toLocalDate().toString()));
        assertThat(map, hasEntry(MapConversions.TIME, odt.toLocalTime().toString()));
        assertThat(map, hasEntry(MapConversions.ZONE, ZoneId.of("UTC").toString()));
        assertThat(map, hasEntry(MapConversions.EPOCH_MILLIS, timestamp.getTime()));
        assertThat(map, hasEntry(MapConversions.NANOS, odt.getNano()));
    }
}
