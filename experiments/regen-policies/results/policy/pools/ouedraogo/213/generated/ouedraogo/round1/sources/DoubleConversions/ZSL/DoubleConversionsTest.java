package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DoubleConversionsTest {

    /** Helper that creates a Converter whose options always return UTC zone/zone‑id. */
    private static Converter utcConverter() {
        // Mock the ConverterOptions to return UTC values.
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        // Build a real Converter using the mocked options.
        return new Converter(options);
    }

    @Test
    public void testToInstantWholeAndFractionalSeconds() {
        Converter conv = utcConverter();
        Double input = 1609459200.123456789; // 2021‑01‑01T00:00:00.123456789Z
        Instant result = DoubleConversions.toInstant(input, conv);
        assertEquals(Instant.ofEpochSecond(1609459200, 123456789), result);
    }

    @Test
    public void testToInstantRounding() {
        Converter conv = utcConverter();
        // Fraction .9999999995 should round up to next nanosecond = 1_000_000_000 → next second.
        Double input = 1000.9999999995;
        Instant result = DoubleConversions.toInstant(input, conv);
        assertEquals(Instant.ofEpochSecond(1001, 0), result);
    }

    @Test
    public void testToDate() {
        Converter conv = utcConverter();
        Double seconds = 1_234_567.0; // exact seconds
        Date date = DoubleConversions.toDate(seconds, conv);
        // java.util.Date stores milliseconds, so expect seconds * 1000.
        assertEquals(new Date(1_234_567_000L), date);
    }

    @Test
    public void testToSqlDateUsesZoneId() {
        Converter conv = utcConverter();
        // 2022‑03‑15 12:00:00 UTC → LocalDate 2022‑03‑15
        Double epochSeconds = 1647355200.0; // 2022‑03‑15 12:00:00 UTC
        java.sql.Date sqlDate = DoubleConversions.toSqlDate(epochSeconds, conv);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2022, 3, 15)), sqlDate);
    }

    @Test
    public void testToCalendarEpochMillisAndTimeZone() {
        Converter conv = utcConverter();
        Double epochSeconds = 1622505600.5; // 2021‑06‑01 00:00:00.5 UTC
        Calendar cal = DoubleConversions.toCalendar(epochSeconds, conv);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(1622505600500L, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalTimeValid() {
        Converter conv = utcConverter();
        // 13:45:30.123456789 → total seconds = 13*3600 + 45*60 + 30.123456789
        double seconds = 13 * 3600 + 45 * 60 + 30.123456789;
        LocalTime lt = DoubleConversions.toLocalTime(seconds, conv);
        assertEquals(LocalTime.of(13, 45, 30, 123_456_789), lt);
    }

    @Test
    public void testToLocalTimeOutOfRange() {
        Converter conv = utcConverter();
        double outOfRange = 86400.0; // exactly 24 hours, invalid for LocalTime
        try {
            DoubleConversions.toLocalTime(outOfRange, conv);
            fail("Expected IllegalArgumentException for out‑of‑range seconds");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0 && <= 86399.999999999"));
        }
    }

    @Test
    public void testToZonedDateTimeAndRelatedConversions() {
        Converter conv = utcConverter();
        Double epochSeconds = 1609459200.0; // 2021‑01‑01T00:00:00Z
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(epochSeconds, conv);
        assertEquals(ZonedDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneId.of("UTC")), zdt);

        LocalDate ld = DoubleConversions.toLocalDate(epochSeconds, conv);
        assertEquals(LocalDate.of(2021, 1, 1), ld);

        LocalDateTime ldt = DoubleConversions.toLocalDateTime(epochSeconds, conv);
        assertEquals(LocalDateTime.of(2021, 1, 1, 0, 0), ldt);
    }

    @Test
    public void testToOffsetTimeValid() {
        Converter conv = utcConverter();
        double seconds = 10_000.250; // 2h46m40.250s
        OffsetTime ot = DoubleConversions.toOffsetTime(seconds, conv);
        // Expected time: 02:46:40.250000000 at UTC offset
        assertEquals(OffsetTime.of(LocalTime.of(2, 46, 40, 250_000_000), ZoneOffset.UTC), ot);
    }

    @Test
    public void testToOffsetTimeOutOfRange() {
        Converter conv = utcConverter();
        double invalid = 90000.0; // > 24h, should trigger same validation as LocalTime
        try {
            DoubleConversions.toOffsetTime(invalid, conv);
            fail("Expected IllegalArgumentException for out‑of‑range offset time");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0 && <= 86399.999999999"));
        }
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = utcConverter();
        Double epochSeconds = 1625097600.0; // 2021‑07‑01T00:00:00Z
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(epochSeconds, conv);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1625097600L), ZoneId.of("UTC")), odt);
    }

    @Test
    public void testToTimestamp() {
        Converter conv = utcConverter();
        Double epochSeconds = 1234567890.987654321;
        Timestamp ts = DoubleConversions.toTimestamp(epochSeconds, conv);
        Instant expectedInstant = DoubleConversions.toInstant(epochSeconds, conv);
        assertEquals(Timestamp.from(expectedInstant), ts);
    }

    @Test
    public void testToDurationWholeAndFractional() {
        Converter conv = utcConverter();
        Double input = 12345.678901234; // 12345 seconds + 678,901,234 nanoseconds
        Duration dur = DoubleConversions.toDuration(input, conv);
        assertEquals(Duration.ofSeconds(12345, 678_901_234), dur);
    }

    @Test
    public void testToDurationZero() {
        Converter conv = utcConverter();
        Double zero = 0.0;
        Duration dur = DoubleConversions.toDuration(zero, conv);
        assertEquals(Duration.ZERO, dur);
    }
}
