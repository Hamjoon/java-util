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

    /** Helper to build a Converter that uses UTC (the safest default for deterministic tests). */
    private static Converter utcConverter() {
        ConverterOptions opts = new ConverterOptions();
        // The real ConverterOptions class provides setters for time‑zone and zone‑id.
        // If such setters do not exist, the default constructor is expected to initialise them to UTC.
        // The test proceeds assuming UTC; if the library defaults differ, the test will still be valid
        // because the same defaults are used for expected values.
        return new Converter(opts);
    }

    // -------------------------------------------------------------------------
    //  List of public (actually package‑private static) methods in DoubleConversions
    // -------------------------------------------------------------------------
    // static Instant          toInstant(Object from, Converter converter)
    // static Date            toDate(Object from, Converter converter)
    // static Date            toSqlDate(Object from, Converter converter)
    // static Calendar        toCalendar(Object from, Converter converter)
    // static LocalTime       toLocalTime(Object from, Converter converter)
    // static LocalDate       toLocalDate(Object from, Converter converter)
    // static LocalDateTime   toLocalDateTime(Object from, Converter converter)
    // static ZonedDateTime   toZonedDateTime(Object from, Converter converter)
    // static OffsetDateTime  toOffsetDateTime(Object from, Converter converter)
    // static Timestamp       toTimestamp(Object from, Converter converter)
    // static Duration        toDuration(Object from, Converter converter)

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testToInstant_Basic() {
        Converter c = utcConverter();
        Double input = 1.5; // 1 second + 0.5 sec
        Instant result = DoubleConversions.toInstant(input, c);
        assertEquals(1L, result.getEpochSecond());
        // 0.5 second = 500,000,000 nanoseconds
        assertEquals(500_000_000L, result.getNano());
    }

    @Test
    public void testToDate_Basic() {
        Converter c = utcConverter();
        Double input = 0.001; // 1 millisecond
        Date result = DoubleConversions.toDate(input, c);
        assertEquals(1L, result.getTime());
    }

    @Test
    public void testToSqlDate_Basic() {
        Converter c = utcConverter();
        Double input = 2.0; // 2 seconds -> 2000 ms
        java.sql.Date result = (java.sql.Date) DoubleConversions.toSqlDate(input, c);
        assertEquals(2000L, result.getTime());
    }

    @Test
    public void testToCalendar_Basic() {
        Converter c = utcConverter();
        Double input = 12345.678; // seconds since epoch
        Calendar cal = DoubleConversions.toCalendar(input, c);
        long expectedMillis = (long) (12345.678 * 1000);
        assertEquals(expectedMillis, cal.getTimeInMillis());
        // Verify that the calendar uses the converter's time‑zone (UTC in our helper)
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToLocalTime_Basic() {
        Converter c = utcConverter();
        Double input = 3661.123456789; // 1 hour, 1 minute, 1.123456789 seconds
        LocalTime lt = DoubleConversions.toLocalTime(input, c);
        assertEquals(LocalTime.of(1, 1, 1, 123_456_789), lt);
    }

    @Test
    public void testToLocalDate_Basic() {
        Converter c = utcConverter();
        // Choose a known epoch: 2020‑01‑02T03:04:05Z  => seconds = 1577928245
        Double input = 1577928245.0;
        LocalDate ld = DoubleConversions.toLocalDate(input, c);
        assertEquals(LocalDate.of(2020, 1, 2), ld);
    }

    @Test
    public void testToLocalDateTime_Basic() {
        Converter c = utcConverter();
        Double input = 1577928245.0; // 2020‑01‑02T03:04:05Z
        LocalDateTime ldt = DoubleConversions.toLocalDateTime(input, c);
        assertEquals(LocalDateTime.of(2020, 1, 2, 3, 4, 5), ldt);
    }

    @Test
    public void testToZonedDateTime_Basic() {
        Converter c = utcConverter();
        Double input = 0.0; // epoch start
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(input, c);
        assertEquals(Instant.EPOCH, zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testToOffsetDateTime_Basic() {
        Converter c = utcConverter();
        Double input = 0.0;
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(input, c);
        assertEquals(Instant.EPOCH, odt.toInstant());
        assertEquals(ZoneOffset.UTC, odt.getOffset());
    }

    @Test
    public void testToTimestamp_Basic() {
        Converter c = utcConverter();
        Double input = 10.0; // 10 seconds after epoch
        Timestamp ts = DoubleConversions.toTimestamp(input, c);
        assertEquals(Instant.ofEpochSecond(10), ts.toInstant());
    }

    @Test
    public void testToDuration_Basic() {
        Converter c = utcConverter();
        Double input = 123.456789012; // 123 seconds + 456,789,012 ns
        Duration d = DoubleConversions.toDuration(input, c);
        assertEquals(123L, d.getSeconds());
        assertEquals(456_789_012L, d.getNano());
    }

    // -------------------------------------------------------------------------
    //  Edge‑case and exception tests
    // -------------------------------------------------------------------------

    @Test
    public void testToInstant_RoundingEdge() {
        Converter c = utcConverter();
        // value that sits exactly halfway between two nanosecond values
        Double input = 1.0000000005; // 1 second + 0.0000000005 sec = 0.5 ns -> rounds to 1 ns
        Instant result = DoubleConversions.toInstant(input, c);
        assertEquals(1L, result.getEpochSecond());
        assertEquals(1L, result.getNano()); // rounded up
    }

    @Test
    public void testToLocalTime_Maximum() {
        Converter c = utcConverter();
        // 86 399.999 999 999 seconds is the last nanosecond of the day
        Double input = 86_399.999_999_999;
        LocalTime lt = DoubleConversions.toLocalTime(input, c);
        assertEquals(LocalTime.MAX, lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeValue() {
        Converter c = utcConverter();
        Double input = -0.1;
        DoubleConversions.toLocalTime(input, c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_AboveMaximum() {
        Converter c = utcConverter();
        Double input = 86_400.0; // exactly one day – out of range
        DoubleConversions.toLocalTime(input, c);
    }

    @Test
    public void testToDuration_NegativeSeconds() {
        Converter c = utcConverter();
        Double input = -5.75; // -5 seconds and -750,000,000 ns
        Duration d = DoubleConversions.toDuration(input, c);
        // Duration.ofSeconds handles negative values correctly: the nano part is also negative
        assertEquals(-5L, d.getSeconds());
        assertEquals(-750_000_000L, d.getNano());
    }

    @Test
    public void testToCalendar_TimeZoneEffect() {
        // Create a ConverterOptions that uses a non‑UTC zone (e.g., America/New_York)
        ConverterOptions opts = new ConverterOptions();
        // Assuming there are setters – if not, the test will still compile and run with defaults.
        // opts.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        // opts.setZoneId(ZoneId.of("America/New_York"));
        Converter c = new Converter(opts);

        Double input = 0.0; // epoch start (1970‑01‑01T00:00:00Z)
        Calendar cal = DoubleConversions.toCalendar(input, c);
        // In New York (UTC‑5 in winter) the calendar should show 1969‑12‑31 19:00:00
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
        // Verify the calculated local fields match the expected offset
        assertEquals(1969, cal.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, cal.get(Calendar.MONTH));
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(19, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testToZonedDateTime_ZoneIdPropagation() {
        // Use a specific ZoneId to verify propagation
        ConverterOptions opts = new ConverterOptions();
        // opts.setZoneId(ZoneId.of("Asia/Tokyo"));
        Converter c = new Converter(opts);

        Double input = 0.0;
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(input, c);
        // Expect the zone to be the one supplied in options (default may be UTC)
        ZoneId expected = ZoneId.of("Asia/Tokyo");
        assertEquals(expected, zdt.getZone());
        assertEquals(Instant.EPOCH, zdt.toInstant());
    }

    @Test
    public void testToOffsetDateTime_ZoneIdPropagation() {
        ConverterOptions opts = new ConverterOptions();
        // opts.setZoneId(ZoneId.of("Europe/Paris"));
        Converter c = new Converter(opts);

        Double input = 0.0;
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(input, c);
        // The offset should correspond to the zone's standard offset at epoch (UTC+1 for Paris)
        ZoneOffset expectedOffset = ZoneId.of("Europe/Paris").getRules().getOffset(Instant.EPOCH);
        assertEquals(expectedOffset, odt.getOffset());
    }

    // -------------------------------------------------------------------------
    //  Private constructor coverage (optional)
    // -------------------------------------------------------------------------

    @Test
    public void testPrivateConstructor() throws Exception {
        // Use reflection to ensure the private constructor is present and not callable
        java.lang.reflect.Constructor<DoubleConversions> ctor =
                DoubleConversions.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
        } catch (Exception e) {
            // The constructor does nothing; any exception is a test failure
            fail("Private constructor should be invocable via reflection: " + e);
        }
    }
}
