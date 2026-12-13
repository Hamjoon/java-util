package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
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

import static com.cedarsoftware.util.convert.MapConversions.DATE;
import static com.cedarsoftware.util.convert.MapConversions.TIME;
import static com.cedarsoftware.util.convert.MapConversions.ZONE;
import static org.junit.Assert.*;

public class ZonedDateTimeConversionsTest {

    /** Helper to create a Converter with default options (system defaults). */
    private static Converter defaultConverter() {
        // The public API provides a constructor that accepts ConverterOptions.
        // Using the no‑arg constructor for ConverterOptions gives us the system defaults.
        return new Converter(new ConverterOptions());
    }

    /** A ZonedDateTime instance that is easy to reason about – fixed instant and known zone. */
    private static final ZonedDateTime SAMPLE_ZDT =
            ZonedDateTime.of(
                    2022, 3, 14,      // 2022‑03‑14
                    15, 9, 26,        // 15:09:26
                    123_456_789,      // 123,456,789 nanoseconds
                    ZoneId.of("America/New_York")); // Eastern Time (may be DST)

    @Test
    public void testToLong() {
        Converter converter = defaultConverter();
        long expected = SAMPLE_ZDT.toInstant().toEpochMilli();
        long actual = ZonedDateTimeConversions.toLong(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        Converter converter = defaultConverter();
        double expected = InstantConversions.toDouble(SAMPLE_ZDT.toInstant(), converter);
        double actual = ZonedDateTimeConversions.toDouble(SAMPLE_ZDT, converter);
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToInstant() {
        Converter converter = defaultConverter();
        Instant expected = SAMPLE_ZDT.toInstant();
        Instant actual = ZonedDateTimeConversions.toInstant(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime_SameZone() {
        Converter converter = defaultConverter();
        // The converter's zone defaults to the JVM default zone. If that zone happens to be
        // the same as the source zone the result is simply the local date‑time component.
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(converter.getOptions().getZoneId());
        LocalDateTime expected = adjusted.toLocalDateTime();

        LocalDateTime actual = ZonedDateTimeConversions.toLocalDateTime(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        Converter converter = defaultConverter();
        LocalDate expected = ZonedDateTimeConversions
                .toDifferentZone(SAMPLE_ZDT, converter)
                .toLocalDate();
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        Converter converter = defaultConverter();
        LocalTime expected = ZonedDateTimeConversions
                .toDifferentZone(SAMPLE_ZDT, converter)
                .toLocalTime();
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = defaultConverter();
        OffsetDateTime expected = SAMPLE_ZDT.toOffsetDateTime();
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = defaultConverter();
        long expectedLong = SAMPLE_ZDT.toInstant().toEpochMilli();
        AtomicLong expected = new AtomicLong(expectedLong);
        AtomicLong actual = ZonedDateTimeConversions.toAtomicLong(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToTimestamp() {
        Converter converter = defaultConverter();
        Timestamp expected = Timestamp.from(SAMPLE_ZDT.toInstant());
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        Converter converter = defaultConverter();
        Calendar actual = ZonedDateTimeConversions.toCalendar(SAMPLE_ZDT, converter);
        Calendar expected = Calendar.getInstance(converter.getOptions().getTimeZone());
        expected.setTimeInMillis(SAMPLE_ZDT.toInstant().toEpochMilli());

        assertEquals(expected.getTimeInMillis(), actual.getTimeInMillis());
        assertEquals(expected.getTimeZone(), actual.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        Converter converter = defaultConverter();
        java.sql.Date expected = new java.sql.Date(SAMPLE_ZDT.toInstant().toEpochMilli());
        java.sql.Date actual = ZonedDateTimeConversions.toSqlDate(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        Converter converter = defaultConverter();
        Date expected = new Date(SAMPLE_ZDT.toInstant().toEpochMilli());
        Date actual = ZonedDateTimeConversions.toDate(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = defaultConverter();
        Instant instant = SAMPLE_ZDT.toInstant();
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = defaultConverter();
        Instant instant = SAMPLE_ZDT.toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(SAMPLE_ZDT, converter);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToString() {
        Converter converter = defaultConverter();
        String expected = SAMPLE_ZDT.format(DateTimeFormatter.ISO_DATE_TIME);
        String actual = ZonedDateTimeConversions.toString(SAMPLE_ZDT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Converter converter = defaultConverter();
        Map<String, Object> map = ZonedDateTimeConversions.toMap(SAMPLE_ZDT, converter);

        assertEquals(3, map.size());
        assertTrue(map.containsKey(DATE));
        assertTrue(map.containsKey(TIME));
        assertTrue(map.containsKey(ZONE));

        assertEquals(SAMPLE_ZDT.toLocalDate().toString(), map.get(DATE));
        assertEquals(SAMPLE_ZDT.toLocalTime().toString(), map.get(TIME));
        assertEquals(SAMPLE_ZDT.getZone().toString(), map.get(ZONE));
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidInputThrowsClassCastException() {
        Converter converter = defaultConverter();
        // Passing a non‑ZonedDateTime instance forces the cast inside the conversion methods to fail.
        ZonedDateTimeConversions.toLong("Not a ZonedDateTime", converter);
    }
}
