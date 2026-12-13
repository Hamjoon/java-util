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

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimestampConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper methods and shared fixtures
     * ---------------------------------------------------------------------- */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");
    private static final ConverterOptions OPTIONS = new ConverterOptions() {
        @Override
        public ZoneId getZoneId() {
            return TEST_ZONE;
        }

        @Override
        public java.util.TimeZone getTimeZone() {
            return java.util.TimeZone.getTimeZone(TEST_ZONE);
        }
    };
    private static final Converter CONVERTER = new Converter(OPTIONS);

    /** Creates a Timestamp from the supplied epoch millis and nanos (0‑999_999_999). */
    private static Timestamp makeTimestamp(long epochMilli, int nanos) {
        Timestamp ts = new Timestamp(epochMilli);
        ts.setNanos(nanos);
        return ts;
    }

    /* ----------------------------------------------------------------------
     * 1. Method signatures (publicly visible from the same package)
     * ---------------------------------------------------------------------- */
    // static double toDouble(Object from, Converter converter)
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static LocalDateTime toLocalDateTime(Object from, Converter converter)
    // static Duration toDuration(Object from, Converter converter)
    // static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
    // static Calendar toCalendar(Object from, Converter converter)
    // static Date toDate(Object from, Converter converter)
    // static java.sql.Date toSqlDate(Object from, Converter converter)
    // static long toLong(Object from, Converter converter)
    // static String toString(Object from, Converter converter)
    // static Map<String,Object> toMap(Object from, Converter converter)

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToDouble() {
        // 2021‑01‑01T12:34:56.789123456Z  -> epoch seconds = 1609503296, nanos = 789123456
        Instant instant = Instant.ofEpochSecond(1609503296L, 789_123_456);
        Timestamp ts = Timestamp.from(instant);
        double result = TimestampConversions.toDouble(ts, CONVERTER);
        double expected = 1609503296.789123456;
        assertEquals(expected, result, 1e-12);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.ofEpochSecond(1620000000L, 250_000_000);
        Timestamp ts = Timestamp.from(instant);
        BigDecimal bd = TimestampConversions.toBigDecimal(ts, CONVERTER);
        // Expected: seconds + nanos/1_000_000_000 as BigDecimal
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.ofEpochSecond(123456789L);
        Timestamp ts = Timestamp.from(instant);
        BigInteger bi = TimestampConversions.toBigInteger(ts, CONVERTER);
        assertEquals(BigInteger.valueOf(123456789L), bi);
    }

    @Test
    public void testToLocalDateTime() {
        Timestamp ts = makeTimestamp(1_600_000_000_000L, 0);
        LocalDateTime ldt = TimestampConversions.toLocalDateTime(ts, CONVERTER);
        LocalDateTime expected = ts.toInstant().atZone(TEST_ZONE).toLocalDateTime();
        assertEquals(expected, ldt);
    }

    @Test
    public void testToDuration() {
        Timestamp ts = makeTimestamp(1_600_000_123_456L, 0);
        Duration dur = TimestampConversions.toDuration(ts, CONVERTER);
        Duration expected = Duration.between(Instant.EPOCH, ts.toInstant());
        assertEquals(expected, dur);
    }

    @Test
    public void testToOffsetDateTime() {
        Timestamp ts = makeTimestamp(1_600_000_123_456L, 0);
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, CONVERTER);
        OffsetDateTime expected = ZonedDateTime.ofInstant(ts.toInstant(), TEST_ZONE).toOffsetDateTime();
        assertEquals(expected, odt);
    }

    @Test
    public void testToCalendar() {
        Timestamp ts = makeTimestamp(1_600_000_123_456L, 0);
        Calendar cal = TimestampConversions.toCalendar(ts, CONVERTER);
        assertEquals(ts.getTime(), cal.getTimeInMillis());
        assertEquals(TEST_ZONE.getId(), cal.getTimeZone().toZoneId().getId());
    }

    @Test
    public void testToDate() {
        Timestamp ts = makeTimestamp(1_600_000_123_456L, 0);
        Date date = TimestampConversions.toDate(ts, CONVERTER);
        assertEquals(Date.from(ts.toInstant()), date);
    }

    @Test
    public void testToSqlDate() {
        Timestamp ts = makeTimestamp(1_600_000_123_456L, 0);
        java.sql.Date sqlDate = TimestampConversions.toSqlDate(ts, CONVERTER);
        assertEquals(new java.sql.Date(ts.getTime()), sqlDate);
    }

    @Test
    public void testToLong() {
        Timestamp ts = makeTimestamp(1_600_000_123_456L, 0);
        long value = TimestampConversions.toLong(ts, CONVERTER);
        assertEquals(ts.getTime(), value);
    }

    @Test
    public void testToString_WholeSeconds() {
        Timestamp ts = makeTimestamp(1_600_000_123_000L, 0);
        String s = TimestampConversions.toString(ts, CONVERTER);
        // pattern yyyy-MM-dd'T'HH:mm:ssXXX -> no fractional part
        assertThat(s, matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}[+-]\\d{2}:\\d{2}"));
        assertFalse(s.contains("."));
    }

    @Test
    public void testToString_Milliseconds() {
        Timestamp ts = makeTimestamp(1_600_000_123_000L, 123_000_000); // exactly 123 ms
        String s = TimestampConversions.toString(ts, CONVERTER);
        // pattern with .SSS
        assertThat(s, matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+-]\\d{2}:\\d{2}"));
        assertTrue(s.contains(".123"));
    }

    @Test
    public void testToString_Nanoseconds() {
        Timestamp ts = makeTimestamp(1_600_000_123_000L, 123_456_789);
        String s = TimestampConversions.toString(ts, CONVERTER);
        // pattern with .SSSSSSSSS (9 digits)
        assertThat(s, matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{9}[+-]\\d{2}:\\d{2}"));
        assertTrue(s.contains(".123456789"));
    }

    @Test
    public void testToMap() {
        Timestamp ts = makeTimestamp(1_600_000_123_456L, 987_654_321);
        Map<String, Object> map = TimestampConversions.toMap(ts, CONVERTER);

        // Verify required keys exist
        assertTrue(map.containsKey(MapConversions.DATE));
        assertTrue(map.containsKey(MapConversions.TIME));
        assertTrue(map.containsKey(MapConversions.ZONE));
        assertTrue(map.containsKey(MapConversions.EPOCH_MILLIS));
        assertTrue(map.containsKey(MapConversions.NANOS));

        // Verify values
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, CONVERTER);
        assertEquals(odt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(odt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(TEST_ZONE.toString(), map.get(MapConversions.ZONE));
        assertEquals(ts.getTime(), map.get(MapConversions.EPOCH_MILLIS));
        assertEquals(odt.getNano(), map.get(MapConversions.NANOS));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToDouble_Null() {
        TimestampConversions.toDouble(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_Null() {
        TimestampConversions.toBigDecimal(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_Null() {
        TimestampConversions.toString(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_Null() {
        TimestampConversions.toMap(null, CONVERTER);
    }

    @Test
    public void testToString_NanoBoundary() {
        // nanos exactly 1,000,000 -> should be treated as millisecond pattern
        Timestamp ts = makeTimestamp(1_600_000_123_000L, 1_000_000);
        String s = TimestampConversions.toString(ts, CONVERTER);
        assertThat(s, matchesPattern(".*\\.\\d{3}[+-].*")); // three‑digit fraction
    }

    @Test
    public void testToString_MaxNanoseconds() {
        // 999,999,999 nanos -> nanosecond pattern with 9 digits
        Timestamp ts = makeTimestamp(1_600_000_123_000L, 999_999_999);
        String s = TimestampConversions.toString(ts, CONVERTER);
        assertThat(s, matchesPattern(".*\\.\\d{9}[+-].*"));
    }
}
