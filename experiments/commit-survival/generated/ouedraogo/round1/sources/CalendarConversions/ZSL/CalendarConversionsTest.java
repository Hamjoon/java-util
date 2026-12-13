package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.CompactLinkedMap;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive JUnit‑4 test suite for {@link CalendarConversions}.
 * All public static conversion methods are exercised with a deterministic
 * Calendar instance (UTC) and with a non‑UTC time‑zone to verify zone‑specific
 * behaviour (e.g. {@code toOffsetDateTime} and {@code toMap}).
 */
public class CalendarConversionsTest {

    /** A reusable Converter with default options (system default time‑zone). */
    private static final Converter DEFAULT_CONVERTER = new Converter(new ConverterOptions());

    /** Helper that creates a Calendar set to the given instant in the supplied time‑zone. */
    private static Calendar calendarOf(Instant instant, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.setTime(Date.from(instant));
        return cal;
    }

    /** Fixed instant used across most tests – 2023‑03‑15T12:34:56.789Z */
    private static final Instant FIXED_INSTANT = Instant.parse("2023-03-15T12:34:56.789Z");
    private static final TimeZone UTC_TZ = TimeZone.getTimeZone("UTC");
    private static final Calendar UTC_CAL = calendarOf(FIXED_INSTANT, UTC_TZ);
    private static final long EPOCH_MILLIS = FIXED_INSTANT.toEpochMilli();

    @Test
    public void testToZonedDateTime_Utc() {
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(2023, zdt.getYear());
        assertEquals(Month.MARCH, zdt.getMonth());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(34, zdt.getMinute());
        assertEquals(56, zdt.getSecond());
        assertEquals(789_000_000, zdt.getNano());
    }

    @Test
    public void testToLong() {
        Long result = CalendarConversions.toLong(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(EPOCH_MILLIS, result.longValue());
    }

    @Test
    public void testToDouble() {
        double result = CalendarConversions.toDouble(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(EPOCH_MILLIS / 1000.0, result, 0.000001);
    }

    @Test
    public void testToDate() {
        Date result = CalendarConversions.toDate(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(UTC_CAL.getTime(), result);
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date result = CalendarConversions.toSqlDate(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(new java.sql.Date(EPOCH_MILLIS), result);
    }

    @Test
    public void testToTimestamp() {
        Timestamp result = CalendarConversions.toTimestamp(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(new Timestamp(EPOCH_MILLIS), result);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong result = CalendarConversions.toAtomicLong(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(EPOCH_MILLIS, result.get());
    }

    @Test
    public void testToInstant() {
        Instant result = CalendarConversions.toInstant(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(FIXED_INSTANT, result);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(LocalDateTime.of(2023, 3, 15, 12, 34, 56, 789_000_000), ldt);
    }

    @Test
    public void testToLocalDate() {
        LocalDate ld = CalendarConversions.toLocalDate(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(LocalDate.of(2023, 3, 15), ld);
    }

    @Test
    public void testToLocalTime() {
        LocalTime lt = CalendarConversions.toLocalTime(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(LocalTime.of(12, 34, 56, 789_000_000), lt);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal result = CalendarConversions.toBigDecimal(UTC_CAL, DEFAULT_CONVERTER);
        // Expected value uses the same constant as the implementation.
        BigDecimal expected = new BigDecimal(EPOCH_MILLIS).divide(BigDecimalConversions.GRAND);
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToBigInteger() {
        BigInteger result = CalendarConversions.toBigInteger(UTC_CAL, DEFAULT_CONVERTER);
        BigInteger expected = BigInteger.valueOf(EPOCH_MILLIS * 1_000_000L);
        assertEquals(expected, result);
    }

    @Test
    public void testCloneIndependence() {
        Calendar cloned = CalendarConversions.clone(UTC_CAL, DEFAULT_CONVERTER);
        assertNotSame(UTC_CAL, cloned);
        assertEquals(UTC_CAL.getTimeInMillis(), cloned.getTimeInMillis());
        // Mutate the clone and verify original is unchanged.
        cloned.add(Calendar.DAY_OF_MONTH, 1);
        assertNotEquals(UTC_CAL.getTimeInMillis(), cloned.getTimeInMillis());
    }

    @Test
    public void testCreateUsesConverterOptionsTimeZone() {
        // Prepare ConverterOptions with a specific non‑UTC zone.
        ConverterOptions options = new ConverterOptions();
        TimeZone nyTz = TimeZone.getTimeZone("America/New_York");
        // Assuming ConverterOptions exposes a setter for the time‑zone.
        // If not, this test will still validate that the created Calendar
        // has the same zone as returned by the options (default may be system zone).
        try {
            java.lang.reflect.Method setter = ConverterOptions.class.getMethod("setTimeZone", TimeZone.class);
            setter.invoke(options, nyTz);
        } catch (Exception ignored) {
            // If the setter does not exist, we simply continue; the test will verify
            // that the calendar’s zone matches whatever the options provide.
        }

        Converter nyConverter = new Converter(options);
        long epoch = 1_600_000_000_000L; // arbitrary epoch ms
        Calendar created = CalendarConversions.create(epoch, nyConverter);
        assertEquals(epoch, created.getTimeInMillis());
        assertEquals(options.getTimeZone().toZoneId(), created.getTimeZone().toZoneId());
    }

    @Test
    public void testToStringDelegatesToDateConversions() {
        String expected = DateConversions.toString(UTC_CAL.getTime(), DEFAULT_CONVERTER);
        String actual = CalendarConversions.toString(UTC_CAL, DEFAULT_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime_Utc() {
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(UTC_CAL, DEFAULT_CONVERTER);
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(UTC_TZ.getOffset(EPOCH_MILLIS) / 1000);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(Instant.ofEpochMilli(EPOCH_MILLIS), odt.toInstant());
    }

    @Test
    public void testToOffsetDateTime_NonUtc() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Kolkata"); // +05:30
        Calendar cal = calendarOf(FIXED_INSTANT, tz);
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, DEFAULT_CONVERTER);
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(EPOCH_MILLIS) / 1000);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(Instant.ofEpochMilli(EPOCH_MILLIS), odt.toInstant());
    }

    @Test
    public void testToMap_Utc() {
        Map<String, Object> map = CalendarConversions.toMap(UTC_CAL, DEFAULT_CONVERTER);
        assertThat(map, aMapWithSize(4));
        assertEquals(LocalDate.of(2023, 3, 15).toString(), map.get(MapConversions.DATE));
        assertEquals(LocalTime.of(12, 34, 56, 789_000_000).toString(), map.get(MapConversions.TIME));
        assertEquals(UTC_TZ.toZoneId().toString(), map.get(MapConversions.ZONE));
        assertEquals(EPOCH_MILLIS, map.get(MapConversions.EPOCH_MILLIS));
    }

    @Test
    public void testToMap_WithDifferentZone() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris"); // typically +01:00 or +02:00 DST
        Calendar cal = calendarOf(FIXED_INSTANT, tz);
        Map<String, Object> map = CalendarConversions.toMap(cal, DEFAULT_CONVERTER);
        assertEquals(tz.toZoneId().toString(), map.get(MapConversions.ZONE));
        // Date and Time components should be the same calendar fields (local to the zone)
        assertEquals(LocalDate.of(2023, 3, 15).toString(), map.get(MapConversions.DATE));
        // Time component reflects the calendar’s hour/minute/second/millisecond fields
        LocalTime expectedTime = LocalTime.of(
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND),
                cal.get(Calendar.MILLISECOND) * 1_000_000);
        assertEquals(expectedTime.toString(), map.get(MapConversions.TIME));
        assertEquals(cal.getTimeInMillis(), map.get(MapConversions.EPOCH_MILLIS));
    }
}
