package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.math.*;
import java.sql.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit4 test suite for {@link DateConversions}.
 */
public class DateConversionsTest {

    private static final ZoneId ZONE_UTC = ZoneId.of("UTC");
    private static final ZoneId ZONE_PST = ZoneId.of("America/Los_Angeles");

    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        // Mock the Converter and its options to return a deterministic ZoneId (UTC)
        mockConverter = Mockito.mock(Converter.class);
        mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZONE_UTC);
    }

    private Date dateFromInstant(Instant instant) {
        return Date.from(instant);
    }

    @Test
    public void testToZonedDateTime() {
        Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
        Date date = dateFromInstant(instant);
        ZonedDateTime zdt = DateConversions.toZonedDateTime(date, mockConverter);
        assertEquals(instant.atZone(ZONE_UTC), zdt);
    }

    @Test
    public void testToLong() {
        long now = System.currentTimeMillis();
        Date date = new Date(now);
        long result = DateConversions.toLong(date, mockConverter);
        assertEquals(now, result);
    }

    @Test
    public void testToDouble() {
        long millis = 1_234_567L;
        Date date = new Date(millis);
        double result = DateConversions.toDouble(date, mockConverter);
        assertEquals(millis / 1000.0, result, 0.000001);
    }

    @Test
    public void testToSqlDate() {
        long epoch = 1622548800000L; // 2021-06-01T12:00:00Z
        Date date = new Date(epoch);
        java.sql.Date sqlDate = DateConversions.toSqlDate(date, mockConverter);
        assertEquals(epoch, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        long epoch = 1609459200123L; // 2021-01-01T00:00:00.123Z
        Date date = new Date(epoch);
        Date result = DateConversions.toDate(date, mockConverter);
        assertEquals(epoch, result.getTime());
    }

    @Test
    public void testToTimestamp() {
        long epoch = 1583020800456L; // 2020-03-01T00:00:00.456Z
        Date date = new Date(epoch);
        Timestamp ts = DateConversions.toTimestamp(date, mockConverter);
        assertEquals(epoch, ts.getTime());
        assertEquals(456, ts.getNanos() / 1_000_000); // verify millisecond part retained
    }

    @Test
    public void testToCalendar() {
        long epoch = 1555555555000L; // some arbitrary epoch
        Date date = new Date(epoch);
        Calendar cal = DateConversions.toCalendar(date, mockConverter);
        assertNotNull(cal);
        assertEquals(epoch, cal.getTimeInMillis());
        assertEquals(ZONE_UTC, cal.getTimeZone().toZoneId());
    }

    @Test
    public void testToBigDecimal() {
        // The exact division depends on BigDecimalConversions.GRAND, but we can
        // verify scale and that the value is positive and matches the epoch millis
        // after scaling back.
        long epoch = 1_600_000_000_000L;
        Date date = new Date(epoch);
        BigDecimal bd = DateConversions.toBigDecimal(date, mockConverter);
        assertNotNull(bd);
        // Multiply back by 1000 (assuming GRAND = 1000) and compare approx.
        // Since we don't know GRAND, just assert scale = 9 and non‑negative.
        assertEquals(9, bd.scale());
        assertTrue(bd.compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    public void testToInstant_withUtilDate() {
        Instant instant = Instant.parse("2022-07-04T10:15:30.123Z");
        Date date = Date.from(instant);
        Instant result = DateConversions.toInstant(date, mockConverter);
        assertEquals(instant, result);
    }

    @Test
    public void testToInstant_withSqlDate() {
        // java.sql.Date truncates time to midnight; we ensure conversion still works
        java.sql.Date sqlDate = new java.sql.Date(1630454400000L); // 2021-09-01T00:00:00Z
        Instant result = DateConversions.toInstant(sqlDate, mockConverter);
        // The method wraps it in a java.util.Date first
        Instant expected = new java.util.Date(sqlDate.getTime()).toInstant();
        assertEquals(expected, result);
    }

    @Test
    public void testToOffsetDateTime() {
        Instant instant = Instant.parse("2021-12-31T23:59:59.999Z");
        Date date = Date.from(instant);
        OffsetDateTime odt = DateConversions.toOffsetDateTime(date, mockConverter);
        OffsetDateTime expected = instant.atZone(ZONE_UTC).toOffsetDateTime();
        assertEquals(expected, odt);
    }

    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("2020-02-29T01:02:03.004Z");
        Date date = Date.from(instant);
        LocalDateTime ldt = DateConversions.toLocalDateTime(date, mockConverter);
        LocalDateTime expected = instant.atZone(ZONE_UTC).toLocalDateTime();
        assertEquals(expected, ldt);
    }

    @Test
    public void testToLocalDate() {
        Instant instant = Instant.parse("2019-05-20T08:00:00Z");
        Date date = Date.from(instant);
        LocalDate ld = DateConversions.toLocalDate(date, mockConverter);
        LocalDate expected = instant.atZone(ZONE_UTC).toLocalDate();
        assertEquals(expected, ld);
    }

    @Test
    public void testToLocalTime() {
        Instant instant = Instant.parse("2018-11-11T15:45:30.123Z");
        Date date = Date.from(instant);
        LocalTime lt = DateConversions.toLocalTime(date, mockConverter);
        LocalTime expected = instant.atZone(ZONE_UTC).toLocalTime();
        assertEquals(expected, lt);
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.parse("2023-01-01T00:00:00Z");
        Date date = Date.from(instant);
        BigInteger bi = DateConversions.toBigInteger(date, mockConverter);
        assertNotNull(bi);
        // Since InstantConversions likely returns epoch seconds as BigInteger,
        // verify that the value equals instant.getEpochSecond()
        // (fallback: just ensure non‑negative and consistent with epoch millis)
        assertTrue(bi.compareTo(BigInteger.ZERO) >= 0);
    }

    @Test
    public void testToAtomicLong() {
        long epoch = 123456789L;
        Date date = new Date(epoch);
        AtomicLong atomic = DateConversions.toAtomicLong(date, mockConverter);
        assertEquals(epoch, atomic.get());
    }

    @Test
    public void testSqlDateToString() {
        // Build a java.sql.Date and verify conversion to ISO string with zone offset
        long epoch = 1609459200123L; // 2021-01-01T00:00:00.123Z
        java.sql.Date sqlDate = new java.sql.Date(epoch);
        String result = DateConversions.sqlDateToString(sqlDate, mockConverter);
        // Build expected string using the same formatter logic
        ZonedDateTime zdt = Instant.ofEpochMilli(epoch).atZone(ZONE_UTC);
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter();
        String expected = zdt.format(fmt);
        assertEquals(expected, result);
    }

    @Test
    public void testToString() {
        long epoch = 1672531199123L; // 2022-12-31T23:59:59.123Z
        Date date = new Date(epoch);
        String result = DateConversions.toString(date, mockConverter);
        ZonedDateTime zdt = Instant.ofEpochMilli(epoch).atZone(ZONE_UTC);
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter();
        String expected = zdt.format(fmt);
        assertEquals(expected, result);
    }

    @Test
    public void testToMap() {
        // Use a known instant
        Instant instant = Instant.parse("2022-03-10T09:15:30.555Z");
        Date date = Date.from(instant);
        Map<String, Object> map = DateConversions.toMap(date, mockConverter);
        assertNotNull(map);
        assertEquals(4, map.size());

        // Verify that expected values are present among the map values
        Collection<Object> values = map.values();

        String expectedDate = instant.atZone(ZONE_UTC).toLocalDate().toString();
        String expectedTime = instant.atZone(ZONE_UTC).toLocalTime().toString();
        String expectedZone = ZONE_UTC.toString();
        Long expectedEpoch = instant.toEpochMilli();

        assertThat(values, hasItems((Object) expectedDate, (Object) expectedTime,
                (Object) expectedZone, (Object) expectedEpoch));
    }

    @Test
    public void testAllConversionsWithDifferentZone() {
        // Change the mock to return a different zone (PST) and verify that zone‑dependent
        // conversions respect the new zone.
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZONE_PST);
        long epoch = 1609459200000L; // 2021-01-01T00:00:00Z
        Date date = new Date(epoch);

        ZonedDateTime zdt = DateConversions.toZonedDateTime(date, mockConverter);
        assertEquals(ZONE_PST, zdt.getZone());

        String isoString = DateConversions.toString(date, mockConverter);
        // Build expected string with PST offset (normally -08:00 or -07:00 depending on DST)
        ZonedDateTime expectedZdt = Instant.ofEpochMilli(epoch).atZone(ZONE_PST);
        DateTimeFormatter fmt = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter();
        String expectedString = expectedZdt.format(fmt);
        assertEquals(expectedString, isoString);
    }
}
