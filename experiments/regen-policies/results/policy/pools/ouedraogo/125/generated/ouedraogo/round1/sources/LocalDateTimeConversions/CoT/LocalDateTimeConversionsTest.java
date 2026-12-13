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

public class LocalDateTimeConversionsTest {

    /** Helper creates a Converter with the default options (system default zone). */
    private static Converter defaultConverter() {
        // The library provides a public constructor that accepts a ConverterOptions instance.
        // Using the no‑arg constructor of ConverterOptions gives the system default zone.
        return new Converter(new ConverterOptions());
    }

    private static final LocalDateTime SAMPLE_LDT = LocalDateTime.of(
            2022, Month.MARCH.getValue(), 15,
            10, 30, 45, 123_456_789);

    /* ---------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY TESTS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToZonedDateTime() {
        Converter conv = defaultConverter();
        ZonedDateTime expected = ZonedDateTime.of(SAMPLE_LDT, conv.getOptions().getZoneId());
        ZonedDateTime actual = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = defaultConverter();
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(
                conv.getOptions().getTimeZone().getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = SAMPLE_LDT.atOffset(offset);
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToInstant() {
        Converter conv = defaultConverter();
        Instant expected = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, conv).toInstant();
        Instant actual = LocalDateTimeConversions.toInstant(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        Converter conv = defaultConverter();
        long expected = LocalDateTimeConversions.toInstant(SAMPLE_LDT, conv).toEpochMilli();
        long actual = LocalDateTimeConversions.toLong(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        Converter conv = defaultConverter();
        double expected = InstantConversions.toDouble(
                LocalDateTimeConversions.toInstant(SAMPLE_LDT, conv), conv);
        double actual = LocalDateTimeConversions.toDouble(SAMPLE_LDT, conv);
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = defaultConverter();
        LocalDateTime expected = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, conv).toLocalDateTime();
        LocalDateTime actual = LocalDateTimeConversions.toLocalDateTime(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        Converter conv = defaultConverter();
        LocalDate expected = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, conv).toLocalDate();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = defaultConverter();
        LocalTime expected = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, conv).toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = defaultConverter();
        AtomicLong expected = new AtomicLong(LocalDateTimeConversions.toLong(SAMPLE_LDT, conv));
        AtomicLong actual = LocalDateTimeConversions.toAtomicLong(SAMPLE_LDT, conv);
        assertEquals(expected.get(), actual.get());
    }

    @Test
    public void testToTimestamp() {
        Converter conv = defaultConverter();
        Timestamp expected = Timestamp.from(
                SAMPLE_LDT.atZone(conv.getOptions().getZoneId()).toInstant());
        Timestamp actual = LocalDateTimeConversions.toTimestamp(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        Converter conv = defaultConverter();
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, conv);
        Calendar cal = LocalDateTimeConversions.toCalendar(SAMPLE_LDT, conv);
        assertEquals(conv.getOptions().getTimeZone(), cal.getTimeZone());
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        Converter conv = defaultConverter();
        java.sql.Date expected = new java.sql.Date(LocalDateTimeConversions.toLong(SAMPLE_LDT, conv));
        java.sql.Date actual = LocalDateTimeConversions.toSqlDate(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        Converter conv = defaultConverter();
        Date expected = new Date(LocalDateTimeConversions.toLong(SAMPLE_LDT, conv));
        Date actual = LocalDateTimeConversions.toDate(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        Converter conv = defaultConverter();
        BigInteger expected = InstantConversions.toBigInteger(
                LocalDateTimeConversions.toInstant(SAMPLE_LDT, conv), conv);
        BigInteger actual = LocalDateTimeConversions.toBigInteger(SAMPLE_LDT, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = defaultConverter();
        BigDecimal expected = InstantConversions.toBigDecimal(
                LocalDateTimeConversions.toInstant(SAMPLE_LDT, conv), conv);
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(SAMPLE_LDT, conv);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToString() {
        String expected = SAMPLE_LDT.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String actual = LocalDateTimeConversions.toString(SAMPLE_LDT, defaultConverter());
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Map<?, ?> map = LocalDateTimeConversions.toMap(SAMPLE_LDT, defaultConverter());
        assertTrue(map.containsKey(MapConversions.DATE));
        assertTrue(map.containsKey(MapConversions.TIME));
        assertEquals(SAMPLE_LDT.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(SAMPLE_LDT.toLocalTime().toString(), map.get(MapConversions.TIME));
    }

    /* ---------------------------------------------------------------------- */
    /*  EDGE CASE & EXCEPTION TESTS                                           */
    /* ---------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTimeWithInvalidType() {
        LocalDateTimeConversions.toZonedDateTime("NotALocalDateTime", defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToOffsetDateTimeWithInvalidType() {
        LocalDateTimeConversions.toOffsetDateTime(12345, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTimeWithNullFrom() {
        LocalDateTimeConversions.toZonedDateTime(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTimeWithNullConverter() {
        LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNull() {
        LocalDateTimeConversions.toString(null, defaultConverter());
    }

    @Test
    public void testToMapWithNull() {
        try {
            LocalDateTimeConversions.toMap(null, defaultConverter());
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testToLongEpochBoundary() {
        // 1970-01-01T00:00:00 (epoch start) in system default zone
        LocalDateTime epoch = LocalDateTime.ofInstant(Instant.EPOCH, ZoneId.systemDefault());
        long result = LocalDateTimeConversions.toLong(epoch, defaultConverter());
        assertEquals(0L, result);
    }

    @Test
    public void testToInstantFarFuture() {
        LocalDateTime farFuture = LocalDateTime.of(3000, 1, 1, 0, 0);
        Instant instant = LocalDateTimeConversions.toInstant(farFuture, defaultConverter());
        assertEquals(farFuture.atZone(ZoneId.systemDefault()).toInstant(), instant);
    }

    @Test
    public void testToAtomicLongNegative() {
        // Date before epoch should give negative long value
        LocalDateTime beforeEpoch = LocalDateTime.of(1960, 1, 1, 0, 0);
        AtomicLong atomic = LocalDateTimeConversions.toAtomicLong(beforeEpoch, defaultConverter());
        assertTrue(atomic.get() < 0);
    }
}
