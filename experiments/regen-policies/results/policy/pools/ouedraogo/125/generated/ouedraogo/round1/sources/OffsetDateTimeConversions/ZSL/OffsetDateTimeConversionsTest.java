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

public class OffsetDateTimeConversionsTest {

    /** Helper creates a Converter with the default options (system zone/zone‑id). */
    private static Converter newDefaultConverter() {
        // The library supplies a public constructor that accepts a ConverterOptions instance.
        // Using the no‑arg constructor of ConverterOptions gives the defaults (system zone).
        return new Converter(new ConverterOptions());
    }

    /** Sample OffsetDateTime used throughout the tests. */
    private static final OffsetDateTime SAMPLE_ODT = OffsetDateTime.of(
            2023, 5, 15,
            12, 30, 45, 123_456_789,
            ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

    @Test
    public void testToInstant() {
        Converter converter = newDefaultConverter();
        Instant expected = SAMPLE_ODT.toInstant();
        Instant actual = OffsetDateTimeConversions.toInstant(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        Converter converter = newDefaultConverter();
        long expected = SAMPLE_ODT.toInstant().toEpochMilli();
        long actual = OffsetDateTimeConversions.toLong(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = newDefaultConverter();
        LocalDateTime expected = SAMPLE_ODT.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        Converter converter = newDefaultConverter();
        LocalDate expected = SAMPLE_ODT.atZoneSameInstant(ZoneId.systemDefault()).toLocalDate();
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        Converter converter = newDefaultConverter();
        LocalTime expected = SAMPLE_ODT.atZoneSameInstant(ZoneId.systemDefault()).toLocalTime();
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = newDefaultConverter();
        long expected = SAMPLE_ODT.toInstant().toEpochMilli();
        AtomicLong atomic = OffsetDateTimeConversions.toAtomicLong(SAMPLE_ODT, converter);
        assertEquals(expected, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Converter converter = newDefaultConverter();
        Timestamp expected = Timestamp.from(SAMPLE_ODT.toInstant());
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        Converter converter = newDefaultConverter();
        Calendar cal = OffsetDateTimeConversions.toCalendar(SAMPLE_ODT, converter);
        assertEquals(converter.getOptions().getTimeZone(), cal.getTimeZone());
        assertEquals(SAMPLE_ODT.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        Converter converter = newDefaultConverter();
        java.sql.Date expected = new java.sql.Date(SAMPLE_ODT.toInstant().toEpochMilli());
        java.sql.Date actual = OffsetDateTimeConversions.toSqlDate(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        Converter converter = newDefaultConverter();
        ZoneId zone = converter.getOptions().getZoneId();
        ZonedDateTime expected = SAMPLE_ODT.toInstant().atZone(zone);
        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        Converter converter = newDefaultConverter();
        Date expected = new Date(SAMPLE_ODT.toInstant().toEpochMilli());
        Date actual = OffsetDateTimeConversions.toDate(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = newDefaultConverter();
        // The library converts an Instant to a BigInteger representing epoch milliseconds.
        BigInteger expected = BigInteger.valueOf(SAMPLE_ODT.toInstant().toEpochMilli());
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = newDefaultConverter();
        // Expected BigDecimal is the epoch milliseconds as a decimal value.
        BigDecimal expected = new BigDecimal(SAMPLE_ODT.toInstant().toEpochMilli());
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(SAMPLE_ODT, converter);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToOffsetTime() {
        Converter converter = newDefaultConverter();
        OffsetTime expected = SAMPLE_ODT.toOffsetTime();
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        Converter converter = newDefaultConverter();
        String expected = SAMPLE_ODT.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String actual = OffsetDateTimeConversions.toString(SAMPLE_ODT, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Converter converter = newDefaultConverter();
        Map<String, Object> map = OffsetDateTimeConversions.toMap(SAMPLE_ODT, converter);
        assertThat(map.keySet(), containsInAnyOrder("date", "time", "offset"));
        ZonedDateTime zdt = OffsetDateTimeConversions.toZonedDateTime(SAMPLE_ODT, converter);
        assertEquals(zdt.toLocalDate().toString(), map.get("date"));
        assertEquals(zdt.toLocalTime().toString(), map.get("time"));
        assertEquals(zdt.getOffset().toString(), map.get("offset"));
    }

    @Test
    public void testToDouble() {
        Converter converter = newDefaultConverter();
        Instant instant = SAMPLE_ODT.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;
        double actual = OffsetDateTimeConversions.toDouble(SAMPLE_ODT, converter);
        assertEquals(expected, actual, 1e-12);
    }
}
