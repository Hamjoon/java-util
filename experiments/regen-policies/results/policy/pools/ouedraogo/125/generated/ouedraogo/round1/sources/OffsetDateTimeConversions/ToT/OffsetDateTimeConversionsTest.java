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

public class OffsetDateTimeConversionsTest {

    /** Helper creates a Converter with default options (system zone / timezone). */
    private static Converter defaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor that yields
        // the system default TimeZone and ZoneId.
        return new Converter(new ConverterOptions());
    }

    private static final OffsetDateTime SAMPLE_UTC =
            OffsetDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789, ZoneOffset.UTC);

    private static final OffsetDateTime SAMPLE_OFFSET =
            OffsetDateTime.of(2023, 12, 31, 23, 59, 59, 999_999_999,
                    ZoneOffset.ofHoursMinutes(-5, -30)); // -05:30 offset

    /* --------------------------------------------------------------------- */
    /* toInstant */
    @Test
    public void testToInstant_Utc() {
        Converter c = defaultConverter();
        Instant expected = SAMPLE_UTC.toInstant();
        Instant actual = OffsetDateTimeConversions.toInstant(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_Null() {
        Converter c = defaultConverter();
        OffsetDateTimeConversions.toInstant(null, c);
    }

    /* --------------------------------------------------------------------- */
    /* toLong */
    @Test
    public void testToLong_Utc() {
        Converter c = defaultConverter();
        long expected = SAMPLE_UTC.toInstant().toEpochMilli();
        long actual = OffsetDateTimeConversions.toLong(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong_WithNegativeOffset() {
        Converter c = defaultConverter();
        long expected = SAMPLE_OFFSET.toInstant().toEpochMilli();
        long actual = OffsetDateTimeConversions.toLong(SAMPLE_OFFSET, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toLocalDateTime */
    @Test
    public void testToLocalDateTime_Utc() {
        Converter c = defaultConverter();
        LocalDateTime expected = SAMPLE_UTC.toLocalDateTime();
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime_NegativeOffset() {
        Converter c = defaultConverter();
        LocalDateTime expected = SAMPLE_OFFSET.toLocalDateTime();
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(SAMPLE_OFFSET, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toLocalDate */
    @Test
    public void testToLocalDate_Utc() {
        Converter c = defaultConverter();
        LocalDate expected = SAMPLE_UTC.toLocalDate();
        LocalDate actual = OffsetDateTimeConversions.toLocalDate(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toLocalTime */
    @Test
    public void testToLocalTime_Utc() {
        Converter c = defaultConverter();
        LocalTime expected = SAMPLE_UTC.toLocalTime();
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toAtomicLong */
    @Test
    public void testToAtomicLong_Utc() {
        Converter c = defaultConverter();
        long epochMilli = SAMPLE_UTC.toInstant().toEpochMilli();
        AtomicLong expected = new AtomicLong(epochMilli);
        AtomicLong actual = OffsetDateTimeConversions.toAtomicLong(SAMPLE_UTC, c);
        assertEquals(expected.get(), actual.get());
    }

    /* --------------------------------------------------------------------- */
    /* toTimestamp */
    @Test
    public void testToTimestamp_Utc() {
        Converter c = defaultConverter();
        Timestamp expected = Timestamp.from(SAMPLE_UTC.toInstant());
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toCalendar */
    @Test
    public void testToCalendar_Utc() {
        Converter c = defaultConverter();
        Calendar cal = OffsetDateTimeConversions.toCalendar(SAMPLE_UTC, c);
        assertEquals(SAMPLE_UTC.toInstant().toEpochMilli(), cal.getTimeInMillis());
        // Ensure calendar uses the converter's timezone
        assertEquals(c.getOptions().getTimeZone(), cal.getTimeZone());
    }

    /* --------------------------------------------------------------------- */
    /* toSqlDate */
    @Test
    public void testToSqlDate_Utc() {
        Converter c = defaultConverter();
        java.sql.Date expected = new java.sql.Date(SAMPLE_UTC.toInstant().toEpochMilli());
        java.sql.Date actual = OffsetDateTimeConversions.toSqlDate(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toZonedDateTime */
    @Test
    public void testToZonedDateTime_Utc() {
        Converter c = defaultConverter();
        ZonedDateTime expected = SAMPLE_UTC.toInstant().atZone(c.getOptions().getZoneId());
        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toDate */
    @Test
    public void testToDate_Utc() {
        Converter c = defaultConverter();
        Date expected = new Date(SAMPLE_UTC.toInstant().toEpochMilli());
        Date actual = OffsetDateTimeConversions.toDate(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toBigInteger */
    @Test
    public void testToBigInteger_Utc() {
        Converter c = defaultConverter();
        Instant instant = SAMPLE_UTC.toInstant();
        // Expected: epoch seconds as BigInteger (InstantConversions uses seconds + nanos/1e9,
        // but the integer version is the seconds component)
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond());
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toBigDecimal */
    @Test
    public void testToBigDecimal_Utc() {
        Converter c = defaultConverter();
        Instant instant = SAMPLE_UTC.toInstant();
        // Expected: seconds + nanos/1_000_000_000 as a BigDecimal
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(SAMPLE_UTC, c);
        assertEquals(0, expected.compareTo(actual));
    }

    /* --------------------------------------------------------------------- */
    /* toOffsetTime */
    @Test
    public void testToOffsetTime_Utc() {
        Converter c = defaultConverter();
        OffsetTime expected = SAMPLE_UTC.toOffsetTime();
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toString */
    @Test
    public void testToString_Utc() {
        Converter c = defaultConverter();
        String expected = SAMPLE_UTC.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String actual = OffsetDateTimeConversions.toString(SAMPLE_UTC, c);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* toMap */
    @Test
    public void testToMap_Utc() {
        Converter c = defaultConverter();
        Map<String, Object> map = OffsetDateTimeConversions.toMap(SAMPLE_UTC, c);
        assertEquals(3, map.size());

        ZonedDateTime zdt = SAMPLE_UTC.toInstant().atZone(c.getOptions().getZoneId());

        // Keys are defined in MapConversions (DATE, TIME, OFFSET).  The implementation
        // uses those constants as map keys; they are known string literals in the library:
        // "date", "time", "offset".  We verify the values regardless of the exact key names.
        assertTrue(map.containsValue(zdt.toLocalDate().toString()));
        assertTrue(map.containsValue(zdt.toLocalTime().toString()));
        assertTrue(map.containsValue(zdt.getOffset().toString()));
    }

    /* --------------------------------------------------------------------- */
    /* toDouble */
    @Test
    public void testToDouble_Utc() {
        Converter c = defaultConverter();
        Instant instant = SAMPLE_UTC.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;
        double actual = OffsetDateTimeConversions.toDouble(SAMPLE_UTC, c);
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToDouble_NegativeOffset() {
        Converter c = defaultConverter();
        Instant instant = SAMPLE_OFFSET.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;
        double actual = OffsetDateTimeConversions.toDouble(SAMPLE_OFFSET, c);
        assertEquals(expected, actual, 1e-12);
    }

    /* --------------------------------------------------------------------- */
    /* Null safety for all public static methods (they all cast to OffsetDateTime) */
    @Test
    public void testAllMethods_NullArgument() {
        Converter c = defaultConverter();
        // The list of methods that accept Object 'from'
        try {
            OffsetDateTimeConversions.toInstant(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toLong(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toLocalDateTime(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toLocalDate(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toLocalTime(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toAtomicLong(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toTimestamp(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toCalendar(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toSqlDate(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toZonedDateTime(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toDate(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toBigInteger(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toBigDecimal(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toOffsetTime(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toString(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toMap(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}

        try {
            OffsetDateTimeConversions.toDouble(null, c);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }
}
