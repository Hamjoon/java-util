package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalDateConversionsTest {

    /** Helper to build a Converter with deterministic ZoneId/TimeZone */
    private static Converter createConverter(ZoneId zoneId, TimeZone tz) {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides setters – we assume they exist.
        options.setZoneId(zoneId);
        options.setTimeZone(tz);
        return new Converter(options);
    }

    /** The default converter used for most tests (UTC) */
    private static final Converter UTC_CONVERTER = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

    /* --------------------------------------------------------------------- */
    /* 1. Basic happy‑path tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToInstant() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        Instant expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, UTC_CONVERTER.getOptions().getZoneId()).toInstant();
        Instant actual = LocalDateConversions.toInstant(date, UTC_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        long expected = LocalDateConversions.toInstant(date, UTC_CONVERTER).toEpochMilli();
        long actual = LocalDateConversions.toLong(date, UTC_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        LocalDateTime expected = LocalDateTime.of(date, LocalTime.MIDNIGHT);
        LocalDateTime actual = LocalDateConversions.toLocalDateTime(date, UTC_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, UTC_CONVERTER.getOptions().getZoneId());
        ZonedDateTime actual = LocalDateConversions.toZonedDateTime(date, UTC_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime_Utc() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        ZoneOffset offset = ZoneOffset.UTC;
        OffsetDateTime expected = OffsetDateTime.of(date, LocalTime.MIDNIGHT, offset);
        OffsetDateTime actual = LocalDateConversions.toOffsetDateTime(date, UTC_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime_NonUtc() {
        // America/New_York on 1970‑01‑01 has a fixed offset of -05:00 (no DST at that epoch)
        ZoneId zoneId = ZoneId.of("America/New_York");
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter converter = createConverter(zoneId, tz);

        LocalDate date = LocalDate.of(1970, 1, 1);
        ZoneOffset offset = ZoneOffset.ofHours(-5);
        OffsetDateTime expected = OffsetDateTime.of(date, LocalTime.MIDNIGHT, offset);
        OffsetDateTime actual = LocalDateConversions.toOffsetDateTime(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        double expected = LocalDateConversions.toInstant(date, UTC_CONVERTER).toEpochMilli() / 1000d;
        double actual = LocalDateConversions.toDouble(date, UTC_CONVERTER);
        assertEquals(expected, actual, 0.000001);
    }

    @Test
    public void testToAtomicLong() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        long expected = LocalDateConversions.toLong(date, UTC_CONVERTER);
        AtomicLong actual = LocalDateConversions.toAtomicLong(date, UTC_CONVERTER);
        assertEquals(expected, actual.get());
    }

    @Test
    public void testToTimestamp() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        long expectedMillis = date.toEpochDay() * 86400L * 1000L;
        Timestamp expected = new Timestamp(expectedMillis);
        Timestamp actual = LocalDateConversions.toTimestamp(date, UTC_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(date, UTC_CONVERTER);
        Calendar cal = LocalDateConversions.toCalendar(date, UTC_CONVERTER);
        assertEquals(UTC_CONVERTER.getOptions().getTimeZone(), cal.getTimeZone());
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        long epochMilli = LocalDateConversions.toLong(date, UTC_CONVERTER);
        java.sql.Date expected = new java.sql.Date(epochMilli);
        java.sql.Date actual = LocalDateConversions.toSqlDate(date, UTC_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        long epochMilli = LocalDateConversions.toLong(date, UTC_CONVERTER);
        Date expected = new Date(epochMilli);
        Date actual = LocalDateConversions.toDate(date, UTC_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        BigInteger result = LocalDateConversions.toBigInteger(date, UTC_CONVERTER);
        assertNotNull(result);
        // Verify that the value corresponds to the epoch milli representation
        Instant instant = LocalDateConversions.toInstant(date, UTC_CONVERTER);
        BigInteger expected = InstantConversions.toBigInteger(instant, UTC_CONVERTER);
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        BigDecimal result = LocalDateConversions.toBigDecimal(date, UTC_CONVERTER);
        assertNotNull(result);
        Instant instant = LocalDateConversions.toInstant(date, UTC_CONVERTER);
        BigDecimal expected = InstantConversions.toBigDecimal(instant, UTC_CONVERTER);
        assertEquals(expected, result);
    }

    @Test
    public void testToString() {
        LocalDate date = LocalDate.of(2023, 12, 31);
        String expected = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String actual = LocalDateConversions.toString(date, UTC_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        LocalDate date = LocalDate.of(2023, 12, 31);
        Map<String, Object> map = LocalDateConversions.toMap(date, UTC_CONVERTER);
        assertThat(map, hasKey(MapConversions.DATE));
        assertEquals(date.toString(), map.get(MapConversions.DATE));
    }

    /* --------------------------------------------------------------------- */
    /* 2. Edge‑case and exception tests                                     */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        LocalDateConversions.toInstant(null, UTC_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToInstant_WrongType() {
        LocalDateConversions.toInstant(Integer.valueOf(42), UTC_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullConverter() {
        LocalDate date = LocalDate.now();
        LocalDateConversions.toZonedDateTime(date, null);
    }

    @Test
    public void testToOffsetDateTime_NullTimeZoneFallsBackToUTC() {
        // Build a ConverterOptions without an explicit TimeZone (null -> defaults to UTC)
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneId.of("UTC"));
        // deliberately do NOT set a TimeZone
        Converter converter = new Converter(options);

        LocalDate date = LocalDate.of(2023, 1, 1);
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(date, converter);
        assertEquals(ZoneOffset.UTC, result.getOffset());
    }

    @Test
    public void testToCalendar_DifferentTimeZone() {
        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Converter converter = createConverter(zoneId, tz);

        LocalDate date = LocalDate.of(2023, 5, 5);
        Calendar cal = LocalDateConversions.toCalendar(date, converter);
        assertEquals(tz, cal.getTimeZone());

        ZonedDateTime expectedZdt = LocalDateConversions.toZonedDateTime(date, converter);
        assertEquals(expectedZdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToString_NullDate() {
        try {
            LocalDateConversions.toString(null, UTC_CONVERTER);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testToMap_NullDate() {
        try {
            LocalDateConversions.toMap(null, UTC_CONVERTER);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testToBigInteger_NullInput() {
        try {
            LocalDateConversions.toBigInteger(null, UTC_CONVERTER);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testToBigDecimal_NullInput() {
        try {
            LocalDateConversions.toBigDecimal(null, UTC_CONVERTER);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }
}
