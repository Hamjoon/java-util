package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DoubleConversions}.
 *
 * <p>The suite is built in three logical stages that mirror the collaborative
 * approach described in the prompt:</p>
 *
 * <ul>
 *   <li>Extraction of public (package‑private static) method signatures.</li>
 *   <li>Basic “happy‑path” tests that verify normal functionality.</li>
 *   <li>Edge‑case / exception tests that probe the limits of each conversion.</li>
 * </ul>
 *
 * <p>All tests use real {@link Converter} and {@link ConverterOptions}
 * instances – no mocking of library classes is performed.</p>
 */
public class DoubleConversionsTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper – a minimal Converter configured with the system default zone   */
    /* ---------------------------------------------------------------------- */
    private static Converter defaultConverter() {
        // The library supplies a public constructor that accepts a ConverterOptions.
        // A no‑arg constructor for ConverterOptions is assumed to initialise sensible defaults.
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  Method signatures (extracted for documentation / reference)       */
    /* ---------------------------------------------------------------------- */
    // static Instant          toInstant(Object, Converter)
    // static Date             toDate(Object, Converter)
    // static Date             toSqlDate(Object, Converter)
    // static Calendar         toCalendar(Object, Converter)
    // static LocalTime        toLocalTime(Object, Converter)
    // static LocalDate        toLocalDate(Object, Converter)
    // static LocalDateTime    toLocalDateTime(Object, Converter)
    // static ZonedDateTime    toZonedDateTime(Object, Converter)
    // static OffsetDateTime   toOffsetDateTime(Object, Converter)
    // static Timestamp        toTimestamp(Object, Converter)
    // static Duration         toDuration(Object, Converter)

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToInstant_basic() {
        Converter c = defaultConverter();
        Double d = 1622547805.123456789; // 2021‑06‑01T12:30:05.123456789Z
        Instant i = DoubleConversions.toInstant(d, c);

        assertEquals(1622547805L, i.getEpochSecond());
        assertEquals(123_456_789L, i.getNano());
    }

    @Test
    public void testToInstant_negative() {
        Converter c = defaultConverter();
        Double d = -10.75; // 10.75 seconds before epoch
        Instant i = DoubleConversions.toInstant(d, c);

        assertEquals(-10L, i.getEpochSecond());
        // -0.75 seconds => -750_000_000 nanoseconds, but Instant stores the
        // negative part as (second - 1) and (1_000_000_000 - 750_000_000)
        assertEquals(250_000_000L, i.getNano());
    }

    @Test
    public void testToDate_basic() {
        Converter c = defaultConverter();
        Double d = 1_600_000_000.5; // 1,600,000,000.5 seconds since epoch
        Date date = DoubleConversions.toDate(d, c);
        assertEquals(1_600_000_000_500L, date.getTime());
    }

    @Test
    public void testToSqlDate_basic() {
        Converter c = defaultConverter();
        Double d = 1_600_000_000.0;
        java.sql.Date sqlDate = (java.sql.Date) DoubleConversions.toSqlDate(d, c);
        assertEquals(1_600_000_000_000L, sqlDate.getTime());
    }

    @Test
    public void testToCalendar_basic() {
        Converter c = defaultConverter();
        Double seconds = 1_600_000_000.0; // epoch millis = 1_600_000_000_000
        Calendar cal = DoubleConversions.toCalendar(seconds, c);
        assertEquals(1_600_000_000_000L, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalTime_basic() {
        Converter c = defaultConverter();
        Double seconds = 3661.5; // 01:01:01.5
        LocalTime lt = DoubleConversions.toLocalTime(seconds, c);
        assertEquals(LocalTime.of(1, 1, 1, 500_000_000), lt);
    }

    @Test
    public void testToLocalDate_basic() {
        Converter c = defaultConverter();
        // 2022‑01‑01T00:00:00Z -> epoch seconds = 1640995200
        Double d = 1640995200.0;
        LocalDate ld = DoubleConversions.toLocalDate(d, c);
        assertEquals(LocalDate.of(2022, 1, 1), ld);
    }

    @Test
    public void testToLocalDateTime_basic() {
        Converter c = defaultConverter();
        // 2022‑01‑01T12:34:56.789Z -> epoch seconds = 1641040496.789
        Double d = 1641040496.789;
        LocalDateTime ldt = DoubleConversions.toLocalDateTime(d, c);
        assertEquals(LocalDateTime.of(2022, 1, 1, 12, 34, 56, 789_000_000), ldt);
    }

    @Test
    public void testToZonedDateTime_basic() {
        Converter c = defaultConverter();
        Double d = 0.0; // epoch start
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(d, c);
        ZoneId expectedZone = c.getOptions().getZoneId();
        assertEquals(ZonedDateTime.ofInstant(Instant.EPOCH, expectedZone), zdt);
    }

    @Test
    public void testToOffsetDateTime_basic() {
        Converter c = defaultConverter();
        Double d = 0.0;
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(d, c);
        ZoneOffset expectedOffset = c.getOptions().getZoneId().getRules().getOffset(Instant.EPOCH);
        assertEquals(OffsetDateTime.ofInstant(Instant.EPOCH, expectedOffset), odt);
    }

    @Test
    public void testToTimestamp_basic() {
        Converter c = defaultConverter();
        Double d = 1_600_000_000.0;
        Timestamp ts = DoubleConversions.toTimestamp(d, c);
        assertEquals(1_600_000_000_000L, ts.getTime());
    }

    @Test
    public void testToDuration_basic() {
        Converter c = defaultConverter();
        Double d = 12345.678901234; // 12345 seconds + 678_901_234 ns
        Duration dur = DoubleConversions.toDuration(d, c);
        assertEquals(12345L, dur.getSeconds());
        assertEquals(678_901_234L, dur.getNano());
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Edge‑case & exception tests                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToLocalTime_edgeZero() {
        Converter c = defaultConverter();
        LocalTime lt = DoubleConversions.toLocalTime(0.0, c);
        assertEquals(LocalTime.MIDNIGHT, lt);
    }

    @Test
    public void testToLocalTime_edgeMaximum() {
        Converter c = defaultConverter();
        // 86 399.999 999 999 seconds = one nanosecond before next day
        double maxSec = 86_399.999_999_999;
        LocalTime lt = DoubleConversions.toLocalTime(maxSec, c);
        assertEquals(LocalTime.MAX, lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_negativeThrows() {
        Converter c = defaultConverter();
        DoubleConversions.toLocalTime(-1.0, c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_tooLargeThrows() {
        Converter c = defaultConverter();
        // One second beyond the last valid instant of the day
        DoubleConversions.toLocalTime(86_400.0, c);
    }

    @Test
    public void testToInstant_fractionRounding() {
        Converter c = defaultConverter();
        // value that would produce a fractional nanosecond .4 -> rounds down,
        // .6 -> rounds up
        Double down = 10.0000000004; // should round to 0 ns
        Double up   = 10.0000000006; // should round to 1 ns

        Instant iDown = DoubleConversions.toInstant(down, c);
        Instant iUp   = DoubleConversions.toInstant(up, c);

        assertEquals(0L, iDown.getNano());
        assertEquals(1L, iUp.getNano());
    }

    @Test
    public void testToCalendar_customTimeZone() {
        // Build options with a non‑default time zone (e.g., UTC‑5)
        ConverterOptions opts = new ConverterOptions();
        opts.setTimeZone(TimeZone.getTimeZone("GMT-5"));
        Converter c = new Converter(opts);

        Double seconds = 0.0; // epoch start (1970‑01‑01T00:00:00Z)
        Calendar cal = DoubleConversions.toCalendar(seconds, c);

        // The calendar should represent 1969‑12‑31 19:00:00 in GMT‑5
        assertEquals(1969, cal.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, cal.get(Calendar.MONTH));
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(19, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
    }

    @Test
    public void testToDuration_largeValues() {
        Converter c = defaultConverter();
        // Very large double that exceeds Long.MAX_VALUE seconds – should overflow to a negative value.
        // The method does not guard against overflow; we verify the resulting Duration reflects Java's
        // long overflow semantics.
        Double d = (double) Long.MAX_VALUE + 1.0; // approx 9.22e18 + 1
        Duration dur = DoubleConversions.toDuration(d, c);
        // Expected seconds = Long.MIN_VALUE (overflow)
        assertEquals(Long.MIN_VALUE, dur.getSeconds());
    }

    @Test
    public void testToSqlDate_epochZero() {
        Converter c = defaultConverter();
        Double d = 0.0;
        java.sql.Date sqlDate = (java.sql.Date) DoubleConversions.toSqlDate(d, c);
        assertEquals(0L, sqlDate.getTime());
    }

    @Test
    public void testToTimestamp_fractionalNanos() {
        Converter c = defaultConverter();
        // 0.123456789 seconds -> 123_456_789 ns
        Double d = 0.123456789;
        Timestamp ts = DoubleConversions.toTimestamp(d, c);
        assertEquals(123_456_789L, ts.getNanos());
    }

    @Test
    public void testToZonedDateTime_respectsConverterZone() {
        ConverterOptions opts = new ConverterOptions();
        opts.setZoneId(ZoneId.of("Europe/Paris"));
        Converter c = new Converter(opts);

        Double d = 0.0; // epoch start
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(d, c);
        assertEquals(ZoneId.of("Europe/Paris"), zdt.getZone());
        assertEquals(Instant.EPOCH, zdt.toInstant());
    }

    @Test
    public void testToOffsetDateTime_respectsConverterZone() {
        ConverterOptions opts = new ConverterOptions();
        opts.setZoneId(ZoneId.of("America/New_York"));
        Converter c = new Converter(opts);

        Double d = 0.0;
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(d, c);
        ZoneOffset expected = ZoneId.of("America/New_York").getRules().getOffset(Instant.EPOCH);
        assertEquals(expected, odt.getOffset());
    }
}
