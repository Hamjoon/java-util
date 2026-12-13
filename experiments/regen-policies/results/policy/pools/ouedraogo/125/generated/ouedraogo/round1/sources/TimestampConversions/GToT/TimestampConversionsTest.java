package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampConversionsTest {

    private Converter utcConverter;
    private ConverterOptions utcOptions;

    @Before
    public void setUp() {
        // Build a mock Converter that returns UTC‑based options
        utcOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(utcOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        utcConverter = Mockito.mock(Converter.class);
        Mockito.when(utcConverter.getOptions()).thenReturn(utcOptions);
    }

    /*** Helper to create a Timestamp with given epoch millis and nanos ***/
    private Timestamp ts(long epochMilli, int nanos) {
        Timestamp t = new Timestamp(epochMilli);
        t.setNanos(nanos);
        return t;
    }

    // -------------------------------------------------------------------------
    // Basic functionality tests for each conversion method
    // -------------------------------------------------------------------------

    @Test
    public void testToDouble() {
        Timestamp ts = ts(1_600_000_000_000L, 123_456_789);
        double d = TimestampConversions.toDouble(ts, utcConverter);
        // Convert to Duration then to double via BigDecimalConversions – we know the value
        Duration dur = Duration.between(Instant.EPOCH, ts.toInstant());
        double expected = BigDecimalConversions.secondsAndNanosToDouble(dur.getSeconds(), dur.getNano()).doubleValue();
        assertEquals(expected, d, 0.0);
    }

    @Test
    public void testToBigDecimal() {
        Timestamp ts = ts(1_600_000_000_000L, 0);
        BigDecimal bd = TimestampConversions.toBigDecimal(ts, utcConverter);
        Instant instant = ts.toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, utcConverter);
        assertEquals(expected, bd);
    }

    @Test
    public void testToBigInteger() {
        Timestamp ts = ts(1_600_000_000_000L, 0);
        BigInteger bi = TimestampConversions.toBigInteger(ts, utcConverter);
        Instant instant = ts.toInstant();
        BigInteger expected = InstantConversions.toBigInteger(instant, utcConverter);
        assertEquals(expected, bi);
    }

    @Test
    public void testToLocalDateTime() {
        Timestamp ts = ts(1_600_000_000_000L, 0);
        LocalDateTime ldt = TimestampConversions.toLocalDateTime(ts, utcConverter);
        LocalDateTime expected = ts.toInstant().atZone(ZoneId.of("UTC")).toLocalDateTime();
        assertEquals(expected, ldt);
    }

    @Test
    public void testToDuration() {
        Timestamp ts = ts(1_600_000_000_123L, 456_000_000);
        Duration dur = TimestampConversions.toDuration(ts, utcConverter);
        Duration expected = Duration.between(Instant.EPOCH, ts.toInstant());
        assertEquals(expected, dur);
    }

    @Test
    public void testToOffsetDateTime() {
        Timestamp ts = ts(1_600_000_000_000L, 0);
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, utcConverter);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(ts.toInstant(), ZoneId.of("UTC"));
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testToCalendar() {
        Timestamp ts = ts(1_600_000_000_000L, 0);
        Calendar cal = TimestampConversions.toCalendar(ts, utcConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(ts.getTime(), cal.getTimeInMillis());
    }

    @Test
    public void testToDate() {
        Timestamp ts = ts(1_600_000_000_000L, 0);
        Date date = TimestampConversions.toDate(ts, utcConverter);
        assertEquals(Date.from(ts.toInstant()), date);
    }

    @Test
    public void testToSqlDate() {
        Timestamp ts = ts(1_600_000_000_000L, 0);
        java.sql.Date sqlDate = TimestampConversions.toSqlDate(ts, utcConverter);
        assertEquals(new java.sql.Date(ts.getTime()), sqlDate);
    }

    @Test
    public void testToLong() {
        Timestamp ts = ts(1_600_000_000_000L, 0);
        long l = TimestampConversions.toLong(ts, utcConverter);
        assertEquals(ts.getTime(), l);
    }

    // -------------------------------------------------------------------------
    // toString edge‑case testing (seconds, milliseconds, nanoseconds)
    // -------------------------------------------------------------------------

    @Test
    public void testToString_WholeSeconds() {
        Timestamp ts = ts(1_600_000_000_000L, 0); // no nanos
        String result = TimestampConversions.toString(ts, utcConverter);
        // Expected pattern: yyyy-MM-dd'T'HH:mm:ssXXX (no fraction)
        String expected = ts.toInstant()
                .atZone(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"));
        assertEquals(expected, result);
    }

    @Test
    public void testToString_Milliseconds() {
        Timestamp ts = ts(1_600_000_000_123L, 123_000_000); // 123 ms
        String result = TimestampConversions.toString(ts, utcConverter);
        String expected = ts.toInstant()
                .atZone(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"));
        assertEquals(expected, result);
    }

    @Test
    public void testToString_Nanoseconds() {
        Timestamp ts = ts(1_600_000_000_123L, 123_456_789); // 123456789 ns
        String result = TimestampConversions.toString(ts, utcConverter);
        String expected = ts.toInstant()
                .atZone(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSSXXX"));
        assertEquals(expected, result);
    }

    // -------------------------------------------------------------------------
    // toMap verification
    // -------------------------------------------------------------------------

    @Test
    public void testToMap() {
        Timestamp ts = ts(1_600_000_000_123L, 987_654_321);
        Map<String, Object> map = TimestampConversions.toMap(ts, utcConverter);

        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, utcConverter);

        assertThat(map, aMapWithSize(5));
        assertEquals(odt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(odt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(ZoneId.of("UTC").toString(), map.get(MapConversions.ZONE));
        assertEquals(ts.getTime(), map.get(MapConversions.EPOCH_MILLIS));
        assertEquals(odt.getNano(), map.get(MapConversions.NANOS));
    }

    // -------------------------------------------------------------------------
    // Edge‑case & exception tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        TimestampConversions.toDouble(null, utcConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToDouble_WrongType() {
        TimestampConversions.toDouble("not a timestamp", utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        TimestampConversions.toString(null, utcConverter);
    }

    @Test
    public void testToString_NegativeEpoch() {
        // Timestamp representing a moment before 1970‑01‑01
        Timestamp ts = new Timestamp(-1_000L); // -1 second
        ts.setNanos(0);
        String result = TimestampConversions.toString(ts, utcConverter);
        String expected = ts.toInstant()
                .atZone(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"));
        assertEquals(expected, result);
    }

    @Test
    public void testToDuration_ExtremeFuture() {
        // Far future timestamp (year 3000)
        LocalDateTime ldt = LocalDateTime.of(3000, 1, 1, 0, 0);
        Instant instant = ldt.atZone(ZoneId.of("UTC")).toInstant();
        Timestamp ts = Timestamp.from(instant);
        Duration dur = TimestampConversions.toDuration(ts, utcConverter);
        Duration expected = Duration.between(Instant.EPOCH, instant);
        assertEquals(expected, dur);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        TimestampConversions.toMap(null, utcConverter);
    }

    @Test
    public void testToMap_EmptyMapOrder() {
        Timestamp ts = ts(0, 0);
        Map<String, Object> map = TimestampConversions.toMap(ts, utcConverter);
        // CompactMap.builder().insertionOrder() guarantees iteration order – we just verify insertion order matches the defined keys
        String[] expectedKeys = {
                MapConversions.DATE,
                MapConversions.TIME,
                MapConversions.ZONE,
                MapConversions.EPOCH_MILLIS,
                MapConversions.NANOS
        };
        assertArrayEquals(expectedKeys, map.keySet().toArray());
    }
}
