package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DoubleConversionsTest {

    /** Helper that creates a Converter whose Options are set to UTC. */
    private static Converter utcConverter() {
        ConverterOptions opts = new ConverterOptions();
        // The real ConverterOptions class provides setters for the time‑zone and zone‑id.
        // If the actual API differs, adjust accordingly.
        opts.setTimeZone(TimeZone.getTimeZone("UTC"));
        opts.setZoneId(ZoneId.of("UTC"));
        return new Converter(opts);
    }

    /* ---------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY TESTS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToInstant_Basic() {
        Converter conv = utcConverter();
        // 2021‑06‑01T12:00:00.123Z  -> epoch seconds = 1622558400
        double epochDouble = 1622558400.123;
        Instant instant = DoubleConversions.toInstant(epochDouble, conv);
        assertEquals(1622558400L, instant.getEpochSecond());
        assertEquals(123_000_000L, instant.getNano());
    }

    @Test
    public void testToDate_Basic() {
        Converter conv = utcConverter();
        double epochDouble = 1622558400.75; // 0.75 sec = 750 ms
        Date date = DoubleConversions.toDate(epochDouble, conv);
        assertEquals(1622558400750L, date.getTime());
    }

    @Test
    public void testToSqlDate_Basic() {
        Converter conv = utcConverter();
        double epochDouble = 1622558400.0; // exact second
        java.sql.Date sqlDate = (java.sql.Date) DoubleConversions.toSqlDate(epochDouble, conv);
        assertEquals(1622558400000L, sqlDate.getTime());
    }

    @Test
    public void testToCalendar_Basic() {
        Converter conv = utcConverter();
        double epochDouble = 1622558400.0; // 2021‑06‑01T12:00:00Z
        Calendar cal = DoubleConversions.toCalendar(epochDouble, conv);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(1622558400000L, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalTime_Basic() {
        Converter conv = utcConverter();
        // 1 hour, 2 minutes, 3.456 seconds = 3723.456 seconds
        double seconds = 3723.456;
        LocalTime lt = DoubleConversions.toLocalTime(seconds, conv);
        assertEquals(LocalTime.of(1, 2, 3, 456_000_000), lt);
    }

    @Test
    public void testToLocalDate_Basic() {
        Converter conv = utcConverter();
        // 2020‑02‑29 (leap day) -> epoch seconds for 2020‑02‑29T00:00:00Z
        double epoch = 1582934400.0;
        LocalDate ld = DoubleConversions.toLocalDate(epoch, conv);
        assertEquals(LocalDate.of(2020, 2, 29), ld);
    }

    @Test
    public void testToLocalDateTime_Basic() {
        Converter conv = utcConverter();
        // 2021‑12‑31T23:59:59.999Z
        double epoch = 1640995199.999;
        LocalDateTime ldt = DoubleConversions.toLocalDateTime(epoch, conv);
        assertEquals(LocalDateTime.of(2021, 12, 31, 23, 59, 59, 999_000_000), ldt);
    }

    @Test
    public void testToZonedDateTime_Basic() {
        Converter conv = utcConverter();
        double epoch = 1609459200.0; // 2021‑01‑01T00:00:00Z
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(epoch, conv);
        assertEquals(ZonedDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneId.of("UTC")), zdt);
    }

    @Test
    public void testToOffsetDateTime_Basic() {
        Converter conv = utcConverter();
        double epoch = 1609459200.0; // 2021‑01‑01T00:00:00Z
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(epoch, conv);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneId.of("UTC")), odt);
    }

    @Test
    public void testToTimestamp_Basic() {
        Converter conv = utcConverter();
        double epoch = 1622558400.123;
        Timestamp ts = DoubleConversions.toTimestamp(epoch, conv);
        assertEquals(Timestamp.from(Instant.ofEpochSecond(1622558400L, 123_000_000L)), ts);
    }

    @Test
    public void testToDuration_Basic() {
        Converter conv = utcConverter();
        double d = 12345.678; // 12345 seconds + 0.678 sec
        Duration dur = DoubleConversions.toDuration(d, conv);
        assertEquals(12345L, dur.getSeconds());
        assertEquals(678_000_000L, dur.getNano());
    }

    /* ---------------------------------------------------------------------- */
    /*  EDGE CASES & EXCEPTION TESTS                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToInstant_Rounding() {
        Converter conv = utcConverter();
        // 0.9999999995 seconds should round nanoseconds to 1_000_000_000 which rolls over to next second
        double d = 0.9999999995;
        Instant instant = DoubleConversions.toInstant(d, conv);
        assertEquals(1L, instant.getEpochSecond());
        assertEquals(0L, instant.getNano());
    }

    @Test
    public void testToLocalTime_NegativeValue() {
        Converter conv = utcConverter();
        double negative = -1.0;
        try {
            DoubleConversions.toLocalTime(negative, conv);
            fail("Expected IllegalArgumentException for negative seconds");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0"));
        }
    }

    @Test
    public void testToLocalTime_TooLargeValue() {
        Converter conv = utcConverter();
        double tooLarge = 86400.0; // exactly one day, out of range
        try {
            DoubleConversions.toLocalTime(tooLarge, conv);
            fail("Expected IllegalArgumentException for seconds > 86399.999999999");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0 && <= 86399"));
        }
    }

    @Test
    public void testToDuration_Negative() {
        Converter conv = utcConverter();
        double d = -10.5; // -10 seconds - 0.5 sec
        Duration dur = DoubleConversions.toDuration(d, conv);
        assertEquals(-10L, dur.getSeconds());
        assertEquals(-500_000_000L, dur.getNano()); // Duration stores sign in seconds & nanos
    }

    @Test
    public void testToCalendar_TimeZoneEffect() {
        // Use a non‑UTC zone to prove the Calendar respects the ConverterOptions time‑zone.
        ConverterOptions opts = new ConverterOptions();
        opts.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        opts.setZoneId(ZoneId.of("America/New_York"));
        Converter conv = new Converter(opts);

        double epochSeconds = 0.0; // 1970‑01‑01T00:00:00Z
        Calendar cal = DoubleConversions.toCalendar(epochSeconds, conv);
        // The calendar should still hold the same absolute instant (epoch millis = 0)
        assertEquals(0L, cal.getTimeInMillis());
        // But its internal zone should be New York
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
    }

    @Test
    public void testToDate_LargeValue() {
        Converter conv = utcConverter();
        // Use a value that exceeds the range of java.util.Date (which stores milliseconds as long)
        double d = Long.MAX_VALUE / 1000.0 + 1.0; // just beyond max millis
        Date date = DoubleConversions.toDate(d, conv);
        // The cast to long will overflow to Long.MIN_VALUE; we verify that behaviour matches Java's casting.
        assertEquals(Long.MIN_VALUE, date.getTime());
    }

    @Test
    public void testToInstant_NegativeEpoch() {
        Converter conv = utcConverter();
        double d = -86400.5; // one day and half a second before epoch
        Instant instant = DoubleConversions.toInstant(d, conv);
        assertEquals(-86400L, instant.getEpochSecond());
        assertEquals(-500_000_000L, instant.getNano()); // negative nanos are allowed in Instant.ofEpochSecond
    }
}
