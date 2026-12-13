package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Before;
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
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit‑4 test suite for {@link OffsetDateTimeConversions}.
 * The test class lives in the same package so it can access the
 * package‑private static conversion methods.
 */
public class OffsetDateTimeConversionsTest {

    private Converter converter;   // will be initialised with default options

    @Before
    public void setUp() {
        // Use the default ConverterOptions (system default zone & time‑zone)
        ConverterOptions options = new ConverterOptions();
        // In case the default constructor does not set a zone, we explicitly set UTC
        // – this makes the tests deterministic on any host.
        options.setZoneId(ZoneId.of("UTC"));
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        converter = new Converter(options);
    }

    // -----------------------------------------------------------------
    // 1. Basic functionality tests (one per conversion method)
    // -----------------------------------------------------------------
    @Test
    public void testToInstant() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        Instant expected = odt.toInstant();
        assertEquals(expected, OffsetDateTimeConversions.toInstant(odt, converter));
    }

    @Test
    public void testToLong() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        long expected = odt.toInstant().toEpochMilli();
        assertEquals(expected, OffsetDateTimeConversions.toLong(odt, converter));
    }

    @Test
    public void testToLocalDateTime() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        LocalDateTime expected = odt.atZone(converter.getOptions().getZoneId()).toLocalDateTime();
        assertEquals(expected, OffsetDateTimeConversions.toLocalDateTime(odt, converter));
    }

    @Test
    public void testToLocalDate() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        LocalDate expected = odt.atZone(converter.getOptions().getZoneId()).toLocalDate();
        assertEquals(expected, OffsetDateTimeConversions.toLocalDate(odt, converter));
    }

    @Test
    public void testToLocalTime() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        LocalTime expected = odt.atZone(converter.getOptions().getZoneId()).toLocalTime();
        assertEquals(expected, OffsetDateTimeConversions.toLocalTime(odt, converter));
    }

    @Test
    public void testToAtomicLong() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        long expected = odt.toInstant().toEpochMilli();
        assertEquals(expected, OffsetDateTimeConversions.toAtomicLong(odt, converter).get());
    }

    @Test
    public void testToTimestamp() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        Timestamp expected = Timestamp.from(odt.toInstant());
        assertEquals(expected, OffsetDateTimeConversions.toTimestamp(odt, converter));
    }

    @Test
    public void testToCalendar() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        Calendar cal = OffsetDateTimeConversions.toCalendar(odt, converter);
        assertEquals(odt.toInstant().toEpochMilli(), cal.getTimeInMillis());
        assertEquals(converter.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T00:00:00+00:00");
        java.sql.Date expected = new java.sql.Date(odt.toInstant().toEpochMilli());
        assertEquals(expected, OffsetDateTimeConversions.toSqlDate(odt, converter));
    }

    @Test
    public void testToZonedDateTime() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        ZonedDateTime expected = odt.toInstant().atZone(converter.getOptions().getZoneId());
        assertEquals(expected, OffsetDateTimeConversions.toZonedDateTime(odt, converter));
    }

    @Test
    public void testToDate() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        Date expected = new Date(odt.toInstant().toEpochMilli());
        assertEquals(expected, OffsetDateTimeConversions.toDate(odt, converter));
    }

    @Test
    public void testToBigInteger() {
        OffsetDateTime odt = OffsetDateTime.parse("1970-01-01T00:00:01+00:00");
        BigInteger expected = InstantConversions.toBigInteger(odt.toInstant(), converter);
        assertEquals(expected, OffsetDateTimeConversions.toBigInteger(odt, converter));
    }

    @Test
    public void testToBigDecimal() {
        OffsetDateTime odt = OffsetDateTime.parse("1970-01-01T00:00:01+00:00");
        BigDecimal expected = InstantConversions.toBigDecimal(odt.toInstant(), converter);
        assertEquals(expected, OffsetDateTimeConversions.toBigDecimal(odt, converter));
    }

    @Test
    public void testToOffsetTime() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        OffsetTime expected = odt.toOffsetTime();
        assertEquals(expected, OffsetDateTimeConversions.toOffsetTime(odt, converter));
    }

    @Test
    public void testToString() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        assertEquals(expected, OffsetDateTimeConversions.toString(odt, converter));
    }

    @Test
    public void testToMap() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T10:20:30+02:00");
        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, converter);
        ZonedDateTime zdt = odt.toInstant().atZone(converter.getOptions().getZoneId());

        assertEquals(zdt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(zdt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(zdt.getOffset().toString(), map.get(MapConversions.OFFSET));
    }

    @Test
    public void testToDouble() {
        OffsetDateTime odt = OffsetDateTime.parse("1970-01-01T00:00:01+00:00");
        double expected = BigDecimalConversions.secondsAndNanosToDouble(1L, 0).doubleValue();
        assertEquals(expected, OffsetDateTimeConversions.toDouble(odt, converter), 0.0);
    }

    // -----------------------------------------------------------------
    // 2. Edge‑case / exception tests
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToInstant_Null() {
        OffsetDateTimeConversions.toInstant(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_Null() {
        OffsetDateTimeConversions.toLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_Null() {
        OffsetDateTimeConversions.toTimestamp(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_Null() {
        OffsetDateTimeConversions.toCalendar(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_Null() {
        OffsetDateTimeConversions.toDate(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_Null() {
        OffsetDateTimeConversions.toSqlDate(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_Null() {
        OffsetDateTimeConversions.toBigInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_Null() {
        OffsetDateTimeConversions.toBigDecimal(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_Null() {
        OffsetDateTimeConversions.toDouble(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_Null() {
        OffsetDateTimeConversions.toString(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_Null() {
        OffsetDateTimeConversions.toMap(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetTime_Null() {
        OffsetDateTimeConversions.toOffsetTime(null, converter);
    }

    @Test
    public void testMinOffsetDateTimeConversions() {
        OffsetDateTime min = OffsetDateTime.MIN;
        Instant instant = OffsetDateTimeConversions.toInstant(min, converter);
        assertNotNull(instant);
        long epochMilli = OffsetDateTimeConversions.toLong(min, converter);
        assertEquals(instant.toEpochMilli(), epochMilli);
    }

    @Test
    public void testMaxOffsetDateTimeConversions() {
        OffsetDateTime max = OffsetDateTime.MAX;
        Instant instant = OffsetDateTimeConversions.toInstant(max, converter);
        assertNotNull(instant);
        long epochMilli = OffsetDateTimeConversions.toLong(max, converter);
        assertEquals(instant.toEpochMilli(), epochMilli);
    }

    @Test
    public void testToString_UnusualOffset() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 3, 10, 12, 30, 0, 0,
                ZoneOffset.ofHoursMinutes(5, 45));
        String result = OffsetDateTimeConversions.toString(odt, converter);
        assertThat(result, endsWith("+05:45"));
        assertEquals(odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), result);
    }

    @Test
    public void testToMap_KeySet() {
        OffsetDateTime odt = OffsetDateTime.now();
        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, converter);
        assertEquals(3, map.size());
        assertTrue(map.containsKey(MapConversions.DATE));
        assertTrue(map.containsKey(MapConversions.TIME));
        assertTrue(map.containsKey(MapConversions.OFFSET));
    }

    @Test
    public void testToCalendar_CustomTimeZone() {
        ConverterOptions customOpts = new ConverterOptions();
        customOpts.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        customOpts.setZoneId(ZoneId.of("America/New_York"));
        Converter customConverter = new Converter(customOpts);

        OffsetDateTime odt = OffsetDateTime.of(2023, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC);
        Calendar cal = OffsetDateTimeConversions.toCalendar(odt, customConverter);

        assertEquals(customOpts.getTimeZone(), cal.getTimeZone());
        assertEquals(odt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToAtomicLong_Independence() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-01T00:00:00Z");
        AtomicLong first = OffsetDateTimeConversions.toAtomicLong(odt, converter);
        long original = first.get();

        first.set(original + 5000);
        // second call must give original value again – the method creates a new instance each time
        assertEquals(original, OffsetDateTimeConversions.toAtomicLong(odt, converter).get());
    }

    @Test
    public void testToDouble_LargeInstant() {
        long nearMax = Long.MAX_VALUE - 1_000_000L;
        Instant large = Instant.ofEpochMilli(nearMax);
        OffsetDateTime odt = OffsetDateTime.ofInstant(large, ZoneOffset.UTC);

        double result = OffsetDateTimeConversions.toDouble(odt, converter);
        assertFalse(Double.isInfinite(result));

        double expected = BigDecimalConversions.secondsAndNanosToDouble(
                large.getEpochSecond(), large.getNano()).doubleValue();
        assertEquals(expected, result, 0.0);
    }
}
