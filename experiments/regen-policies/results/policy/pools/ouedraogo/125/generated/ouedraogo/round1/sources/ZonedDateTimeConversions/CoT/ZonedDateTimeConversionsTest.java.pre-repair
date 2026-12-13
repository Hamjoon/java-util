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
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZonedDateTimeConversionsTest {

    /** Helper to create a Converter that uses the supplied ZoneId / TimeZone */
    private static Converter createConverter(ZoneId zoneId, java.util.TimeZone timeZone) {
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(zoneId);
        options.setTimeZone(timeZone);
        return new Converter(options);
    }

    /** Helper to create a Converter that keeps the system default zone */
    private static Converter defaultConverter() {
        return createConverter(ZoneId.systemDefault(), java.util.TimeZone.getDefault());
    }

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testToLong() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_234_567_890L), ZoneId.of("UTC"));
        long result = ZonedDateTimeConversions.toLong(zdt, defaultConverter());
        assertEquals(1_234_567_890L, result);
    }

    @Test
    public void testToDouble() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(1_600_000_000L, 123_456_789), ZoneId.of("UTC"));
        double result = ZonedDateTimeConversions.toDouble(zdt, defaultConverter());

        // Expected value: epoch seconds + nanos as fraction
        double expected = zdt.toInstant().getEpochSecond() + zdt.toInstant().getNano() / 1_000_000_000d;
        assertEquals(expected, result, 1e-12);
    }

    @Test
    public void testToInstant() {
        Instant instant = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        ZonedDateTime zdt = instant.atZone(ZoneId.of("Europe/Paris"));
        Instant result = ZonedDateTimeConversions.toInstant(zdt, defaultConverter());
        assertEquals(instant, result);
    }

    @Test
    public void testToLocalDateTime_WithZoneConversion() {
        // Source zone: America/New_York (UTC‑04)
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2022, 3, 14, 15, 30), ZoneId.of("America/New_York"));
        // Target zone: UTC
        Converter converter = createConverter(ZoneId.of("UTC"), java.util.TimeZone.getTimeZone("UTC"));

        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, converter);
        // Convert source to UTC manually
        LocalDateTime expected = source.withZoneSameInstant(ZoneId.of("UTC")).toLocalDateTime();

        assertEquals(expected, result);
    }

    @Test
    public void testToLocalDate() {
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2021, 12, 31, 23, 0), ZoneId.of("Asia/Tokyo"));
        Converter converter = createConverter(ZoneId.of("UTC"), java.util.TimeZone.getTimeZone("UTC"));

        LocalDate result = ZonedDateTimeConversions.toLocalDate(source, converter);
        LocalDate expected = source.withZoneSameInstant(ZoneId.of("UTC")).toLocalDate();

        assertEquals(expected, result);
    }

    @Test
    public void testToLocalTime() {
        ZonedDateTime source = ZonedDateTime.of(LocalDateTime.of(2021, 12, 31, 23, 45, 30), ZoneId.of("Asia/Tokyo"));
        Converter converter = createConverter(ZoneId.of("UTC"), java.util.TimeZone.getTimeZone("UTC"));

        LocalTime result = ZonedDateTimeConversions.toLocalTime(source, converter);
        LocalTime expected = source.withZoneSameInstant(ZoneId.of("UTC")).toLocalTime();

        assertEquals(expected, result);
    }

    @Test
    public void testToOffsetDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(2020, 5, 20, 10, 15), ZoneId.of("Europe/Berlin"));
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(zdt, defaultConverter());
        assertEquals(zdt.toOffsetDateTime(), result);
    }

    @Test
    public void testToAtomicLong() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(9_876_543_210L), ZoneId.of("UTC"));
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(zdt, defaultConverter());
        assertEquals(9_876_543_210L, result.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        ZonedDateTime zdt = instant.atZone(ZoneId.of("UTC"));
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(zdt, defaultConverter());
        assertEquals(instant.toEpochMilli(), ts.getTime());
    }

    @Test
    public void testToCalendar() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(5_555_555_555L), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"), java.util.TimeZone.getTimeZone("UTC"));
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, converter);
        assertEquals(5_555_555_555L, cal.getTimeInMillis());
        assertEquals(java.util.TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(123_456_789L), ZoneId.of("UTC"));
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(zdt, defaultConverter());
        assertEquals(123_456_789L, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(987_654_321L), ZoneId.of("UTC"));
        Date date = ZonedDateTimeConversions.toDate(zdt, defaultConverter());
        assertEquals(987_654_321L, date.getTime());
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.ofEpochMilli(1_234_567L);
        ZonedDateTime zdt = instant.atZone(ZoneId.of("UTC"));
        BigInteger result = ZonedDateTimeConversions.toBigInteger(zdt, defaultConverter());

        // InstantConversions.toBigInteger is expected to return the epoch milli as a BigInteger
        assertEquals(BigInteger.valueOf(1_234_567L), result);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.ofEpochMilli(8_765_432L);
        ZonedDateTime zdt = instant.atZone(ZoneId.of("UTC"));
        BigDecimal result = ZonedDateTimeConversions.toBigDecimal(zdt, defaultConverter());

        // Expected: same numeric value as the long epoch millis
        assertEquals(new BigDecimal(8_765_432L), result);
    }

    @Test
    public void testToString() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 7, 15, 12, 34, 56, 0, ZoneId.of("Europe/London"));
        String result = ZonedDateTimeConversions.toString(zdt, defaultConverter());
        assertEquals(zdt.format(DateTimeFormatter.ISO_DATE_TIME), result);
    }

    @Test
    public void testToMap() {
        ZonedDateTime zdt = ZonedDateTime.of(LocalDate.of(2022, 11, 30),
                                            LocalTime.of(23, 59, 59, 123_000_000),
                                            ZoneId.of("America/Los_Angeles"));
        Map<String, Object> map = ZonedDateTimeConversions.toMap(zdt, defaultConverter());

        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, zdt.toLocalDate().toString()),
                hasEntry(MapConversions.TIME, zdt.toLocalTime().toString()),
                hasEntry(MapConversions.ZONE, zdt.getZone().toString())
        ));
        // Verify map implementation is a CompactMap (insertion order)
        assertTrue(map instanceof CompactMap);
    }

    // ----------------------------------------------------------------------
    // Edge‑case / exception tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        ZonedDateTimeConversions.toLong(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        ZonedDateTimeConversions.toLong(new Date(), defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        ZonedDateTimeConversions.toDouble(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToDouble_WrongType() {
        ZonedDateTimeConversions.toDouble("not a ZonedDateTime", defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInput() {
        ZonedDateTimeConversions.toLocalDate(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalDate_WrongType() {
        ZonedDateTimeConversions.toLocalDate(42, defaultConverter());
    }

    @Test
    public void testToCalendar_WithDifferentTimeZone() {
        // Source instant is fixed; target time zone is set to Pacific/Honolulu (UTC‑10)
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(2_000_000L), ZoneId.of("UTC"));
        Converter converter = createConverter(ZoneId.of("UTC"), java.util.TimeZone.getTimeZone("Pacific/Honolulu"));

        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, converter);
        assertEquals(java.util.TimeZone.getTimeZone("Pacific/Honolulu"), cal.getTimeZone());
        assertEquals(2_000_000L, cal.getTimeInMillis());
    }

    @Test
    public void testToMap_ValuesMatchFormatting() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 2, 3, 4, 5, 6, 0, ZoneId.of("UTC"));
        Map<String, Object> map = ZonedDateTimeConversions.toMap(zdt, defaultConverter());

        // DATE must be ISO_LOCAL_DATE, TIME must be ISO_LOCAL_TIME
        assertEquals("2021-02-03", map.get(MapConversions.DATE));
        assertEquals("04:05:06", map.get(MapConversions.TIME));
        assertEquals("UTC", map.get(MapConversions.ZONE));
    }
}
