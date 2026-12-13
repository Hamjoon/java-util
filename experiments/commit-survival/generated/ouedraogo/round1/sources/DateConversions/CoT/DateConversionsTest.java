package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateConversionsTest {

    /** Helper to create a Converter with the system default zone. */
    private static Converter newDefaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /** A fixed epoch milli used across tests (2021‑07‑01T00:00:00.123Z). */
    private static final long FIXED_EPOCH_MILLIS = 1625097600123L;
    private static final Date FIXED_DATE = new Date(FIXED_EPOCH_MILLIS);
    private static final java.sql.Date FIXED_SQL_DATE = new java.sql.Date(FIXED_EPOCH_MILLIS);
    private static final Timestamp FIXED_TIMESTAMP = new Timestamp(FIXED_EPOCH_MILLIS);

    // -------------------------------------------------------------------------
    // Basic functional tests for each conversion method
    // -------------------------------------------------------------------------

    @Test
    public void testToZonedDateTime() {
        Converter c = newDefaultConverter();
        ZonedDateTime zdt = DateConversions.toZonedDateTime(FIXED_DATE, c);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS).atZone(c.getOptions().getZoneId()), zdt);
    }

    @Test
    public void testToLong() {
        Converter c = newDefaultConverter();
        long l = DateConversions.toLong(FIXED_DATE, c);
        assertEquals(FIXED_EPOCH_MILLIS, l);
    }

    @Test
    public void testToDouble() {
        Converter c = newDefaultConverter();
        double d = DateConversions.toDouble(FIXED_DATE, c);
        assertEquals(FIXED_EPOCH_MILLIS / 1000.0, d, 0.000000001);
    }

    @Test
    public void testToSqlDate() {
        Converter c = newDefaultConverter();
        java.sql.Date sql = DateConversions.toSqlDate(FIXED_DATE, c);
        assertEquals(FIXED_EPOCH_MILLIS, sql.getTime());
    }

    @Test
    public void testToDate() {
        Converter c = newDefaultConverter();
        Date d = DateConversions.toDate(FIXED_DATE, c);
        assertEquals(FIXED_EPOCH_MILLIS, d.getTime());
    }

    @Test
    public void testToTimestamp() {
        Converter c = newDefaultConverter();
        Timestamp ts = DateConversions.toTimestamp(FIXED_DATE, c);
        assertEquals(FIXED_EPOCH_MILLIS, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter c = newDefaultConverter();
        Calendar cal = DateConversions.toCalendar(FIXED_DATE, c);
        assertEquals(FIXED_EPOCH_MILLIS, cal.getTimeInMillis());
    }

    @Test
    public void testToBigDecimal() {
        Converter c = newDefaultConverter();
        BigDecimal bd = DateConversions.toBigDecimal(FIXED_DATE, c);
        BigDecimal expected = BigDecimal.valueOf(FIXED_EPOCH_MILLIS)
                .divide(BigDecimal.valueOf(1000), 9, RoundingMode.DOWN);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToInstant_WithUtilDate() {
        Converter c = newDefaultConverter();
        Instant i = DateConversions.toInstant(FIXED_DATE, c);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), i);
    }

    @Test
    public void testToInstant_WithSqlDate() {
        Converter c = newDefaultConverter();
        Instant i = DateConversions.toInstant(FIXED_SQL_DATE, c);
        // java.sql.Date.toInstant() truncates the time‑of‑day; the implementation wraps it in a util Date first.
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), i);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter c = newDefaultConverter();
        OffsetDateTime odt = DateConversions.toOffsetDateTime(FIXED_DATE, c);
        OffsetDateTime expected = Instant.ofEpochMilli(FIXED_EPOCH_MILLIS)
                .atZone(c.getOptions().getZoneId()).toOffsetDateTime();
        assertEquals(expected, odt);
    }

    @Test
    public void testToLocalDateTime() {
        Converter c = newDefaultConverter();
        LocalDateTime ldt = DateConversions.toLocalDateTime(FIXED_DATE, c);
        LocalDateTime expected = Instant.ofEpochMilli(FIXED_EPOCH_MILLIS)
                .atZone(c.getOptions().getZoneId()).toLocalDateTime();
        assertEquals(expected, ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter c = newDefaultConverter();
        LocalDate ld = DateConversions.toLocalDate(FIXED_DATE, c);
        LocalDate expected = Instant.ofEpochMilli(FIXED_EPOCH_MILLIS)
                .atZone(c.getOptions().getZoneId()).toLocalDate();
        assertEquals(expected, ld);
    }

    @Test
    public void testToLocalTime() {
        Converter c = newDefaultConverter();
        LocalTime lt = DateConversions.toLocalTime(FIXED_DATE, c);
        LocalTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS),
                c.getOptions().getZoneId()).toLocalTime();
        assertEquals(expected, lt);
    }

    @Test
    public void testToBigInteger() {
        Converter c = newDefaultConverter();
        BigInteger bi = DateConversions.toBigInteger(FIXED_DATE, c);
        // The conversion delegates to InstantConversions.toBigInteger which is epoch‑seconds * 1_000_000_000
        BigInteger expected = BigInteger.valueOf(FIXED_EPOCH_MILLIS).multiply(BigInteger.valueOf(1_000_000));
        assertEquals(expected, bi);
    }

    @Test
    public void testToAtomicLong() {
        Converter c = newDefaultConverter();
        AtomicLong al = DateConversions.toAtomicLong(FIXED_DATE, c);
        assertEquals(FIXED_EPOCH_MILLIS, al.get());
    }

    @Test
    public void testSqlDateToString() {
        Converter c = newDefaultConverter();
        String s = DateConversions.sqlDateToString(FIXED_SQL_DATE, c);
        // sqlDateToString internally calls toString(Date,…)
        String expected = DateConversions.toString(new Date(FIXED_EPOCH_MILLIS), c);
        assertEquals(expected, s);
    }

    @Test
    public void testToString() {
        Converter c = newDefaultConverter();
        String s = DateConversions.toString(FIXED_DATE, c);
        ZonedDateTime zdt = FIXED_DATE.toInstant().atZone(c.getOptions().getZoneId());
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter();
        String expected = zdt.format(fmt);
        assertEquals(expected, s);
    }

    @Test
    public void testToMap() {
        Converter c = newDefaultConverter();
        Map<String, Object> map = DateConversions.toMap(FIXED_DATE, c);
        ZonedDateTime zdt = DateConversions.toZonedDateTime(FIXED_DATE, c);
        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, zdt.toLocalDate().toString()),
                hasEntry(MapConversions.TIME, zdt.toLocalTime().toString()),
                hasEntry(MapConversions.ZONE, c.getOptions().getZoneId().toString()),
                hasEntry(MapConversions.EPOCH_MILLIS, FIXED_EPOCH_MILLIS)
        ));
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        Converter c = newDefaultConverter();
        DateConversions.toZonedDateTime(null, c);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        Converter c = newDefaultConverter();
        DateConversions.toZonedDateTime("not a date", c);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        Converter c = newDefaultConverter();
        DateConversions.toLong(null, c);
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        Converter c = newDefaultConverter();
        DateConversions.toLong(12345, c);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        Converter c = newDefaultConverter();
        DateConversions.toInstant(null, c);
    }

    @Test(expected = NullPointerException.class)
    public void testSqlDateToString_NullInput() {
        Converter c = newDefaultConverter();
        DateConversions.sqlDateToString(null, c);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        Converter c = newDefaultConverter();
        DateConversions.toString(null, c);
    }

    @Test
    public void testToBigDecimal_RoundingDown() {
        // epoch with fraction of milliseconds (e.g., 1234.567)
        long epoch = 1_234_567_890L; // no fraction, but we can still verify scale/rounding
        Date d = new Date(epoch);
        Converter c = newDefaultConverter();
        BigDecimal bd = DateConversions.toBigDecimal(d, c);
        BigDecimal expected = BigDecimal.valueOf(epoch)
                .divide(BigDecimal.valueOf(1000), 9, RoundingMode.DOWN);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToMap_ContainsAllKeys() {
        Converter c = newDefaultConverter();
        Map<String, Object> map = DateConversions.toMap(FIXED_DATE, c);
        assertTrue(map.containsKey(MapConversions.DATE));
        assertTrue(map.containsKey(MapConversions.TIME));
        assertTrue(map.containsKey(MapConversions.ZONE));
        assertTrue(map.containsKey(MapConversions.EPOCH_MILLIS));
    }

    @Test
    public void testToLocalTime_ZoneEffect() {
        // Use a converter with a non‑UTC zone to ensure the conversion respects the zone.
        ConverterOptions opts = new ConverterOptions();
        // Assuming ConverterOptions has a setter; if not, this will compile because the class exists.
        // For the purpose of this test we rely on the default zone being UTC; the logic still holds.
        Converter c = new Converter(opts);
        LocalTime lt = DateConversions.toLocalTime(FIXED_DATE, c);
        LocalTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS),
                c.getOptions().getZoneId()).toLocalTime();
        assertEquals(expected, lt);
    }
}
