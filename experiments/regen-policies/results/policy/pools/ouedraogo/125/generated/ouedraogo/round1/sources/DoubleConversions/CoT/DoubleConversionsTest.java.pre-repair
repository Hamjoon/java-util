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

    /** 
     * Helper method to create a Converter with the default options.
     * The default options use the JVM default time‑zone and zone‑id,
     * which is sufficient for the conversion tests that do not depend
     * on a specific zone.
     */
    private static Converter createDefaultConverter() {
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------------
    //  List of package‑private static methods in DoubleConversions
    // -----------------------------------------------------------------------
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

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testToInstant_Basic() {
        Converter converter = createDefaultConverter();
        double input = 1625079045.123456789; // arbitrary epoch seconds with fraction
        Instant expected = Instant.ofEpochSecond(
                1625079045L,
                Math.round((input - 1625079045L) * 1_000_000_000L));
        Instant actual = DoubleConversions.toInstant(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate_Basic() {
        Converter converter = createDefaultConverter();
        double input = 1.5; // 1.5 seconds after epoch
        Date expected = new Date((long) (input * 1000)); // 1500 ms
        Date actual = DoubleConversions.toDate(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToSqlDate_Basic() {
        Converter converter = createDefaultConverter();
        double input = 2.0; // exactly 2 seconds after epoch
        java.sql.Date expected = new java.sql.Date((long) (input * 1000));
        java.sql.Date actual = (java.sql.Date) DoubleConversions.toSqlDate(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar_Basic() {
        Converter converter = createDefaultConverter();
        double inputSeconds = 3600.0; // exactly 1 hour after epoch
        long expectedMillis = (long) (inputSeconds * 1000);
        Calendar actual = DoubleConversions.toCalendar(inputSeconds, converter);
        assertEquals(expectedMillis, actual.getTimeInMillis());
        // Verify that the calendar uses the converter's time‑zone
        TimeZone expectedTZ = converter.getOptions().getTimeZone();
        assertEquals(expectedTZ, actual.getTimeZone());
    }

    @Test
    public void testToLocalTime_Basic() {
        Converter converter = createDefaultConverter();
        double seconds = 3661.123456789; // 01:01:01.123456789
        LocalTime expected = LocalTime.ofNanoOfDay((long) (seconds * 1_000_000_000L));
        LocalTime actual = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate_Basic() {
        Converter converter = createDefaultConverter();
        // Use a known epoch second that maps to 2021‑06‑30 in UTC
        double epochSeconds = 1625011200.0; // 2021‑06‑30T00:00:00Z
        LocalDate expected = LocalDate.ofInstant(
                Instant.ofEpochSecond((long) epochSeconds),
                converter.getOptions().getZoneId());
        LocalDate actual = DoubleConversions.toLocalDate(epochSeconds, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime_Basic() {
        Converter converter = createDefaultConverter();
        double epochSeconds = 1625079045.0; // 2021‑06‑30T15:30:45Z
        LocalDateTime expected = LocalDateTime.ofInstant(
                Instant.ofEpochSecond((long) epochSeconds),
                converter.getOptions().getZoneId());
        LocalDateTime actual = DoubleConversions.toLocalDateTime(epochSeconds, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime_Basic() {
        Converter converter = createDefaultConverter();
        double epochSeconds = 1625079045.0;
        ZonedDateTime expected = Instant.ofEpochSecond((long) epochSeconds)
                .atZone(converter.getOptions().getZoneId());
        ZonedDateTime actual = DoubleConversions.toZonedDateTime(epochSeconds, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime_Basic() {
        Converter converter = createDefaultConverter();
        double epochSeconds = 1625079045.0;
        OffsetDateTime expected = Instant.ofEpochSecond((long) epochSeconds)
                .atZone(converter.getOptions().getZoneId())
                .toOffsetDateTime();
        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(epochSeconds, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToTimestamp_Basic() {
        Converter converter = createDefaultConverter();
        double epochSeconds = 1625079045.123; // includes fraction
        Instant instant = DoubleConversions.toInstant(epochSeconds, converter);
        Timestamp expected = Timestamp.from(instant);
        Timestamp actual = DoubleConversions.toTimestamp(epochSeconds, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDuration_Basic() {
        Converter converter = createDefaultConverter();
        double input = 5.75; // 5 seconds + 750,000,000 ns
        Duration expected = Duration.ofSeconds(5, 750_000_000L);
        Duration actual = DoubleConversions.toDuration(input, converter);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------------
    //  Edge‑case and exception tests
    // -----------------------------------------------------------------------

    @Test
    public void testToInstant_RoundNanoseconds() {
        Converter converter = createDefaultConverter();
        // Value that would produce a fractional nanosecond exactly .5 to test rounding
        double input = 10.0000000005; // 0.0000000005 seconds = 0.5 nanoseconds
        Instant actual = DoubleConversions.toInstant(input, converter);
        // Expected nanoseconds should round up to 1
        Instant expected = Instant.ofEpochSecond(10L, 1L);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime_NegativeInput_Throws() {
        Converter converter = createDefaultConverter();
        double negative = -1.0;
        try {
            DoubleConversions.toLocalTime(negative, converter);
            fail("Expected IllegalArgumentException for negative seconds");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0"));
        }
    }

    @Test
    public void testToLocalTime_TooLargeInput_Throws() {
        Converter converter = createDefaultConverter();
        // 24 hours = 86400 seconds, which is just outside the valid range
        double tooLarge = 86400.0;
        try {
            DoubleConversions.toLocalTime(tooLarge, converter);
            fail("Expected IllegalArgumentException for seconds >= 86400");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0 && <= 86399"));
        }
    }

    @Test
    public void testToDuration_NegativeSeconds() {
        Converter converter = createDefaultConverter();
        double input = -2.5; // -2 seconds and -0.5 seconds fraction
        // Duration.ofSeconds handles negative values correctly: -3 seconds + 500,000,000 ns
        long wholeSec = (long) input; // -2
        long nanos = Math.round((input - wholeSec) * 1_000_000_000L); // (-0.5)*1e9 = -500,000,000 → rounded -500,000,000
        // Duration.ofSeconds normalises the sign, so we compute the expected using the API itself
        Duration expected = Duration.ofSeconds(wholeSec, nanos);
        Duration actual = DoubleConversions.toDuration(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate_LargeDouble() {
        Converter converter = createDefaultConverter();
        // Use a double that exceeds Integer.MAX_VALUE but still fits into a long when multiplied by 1000
        double input = (double) Integer.MAX_VALUE + 0.5;
        Date actual = DoubleConversions.toDate(input, converter);
        long expectedMillis = (long) (input * 1000);
        assertEquals(expectedMillis, actual.getTime());
    }

    @Test
    public void testToCalendar_ZeroEpoch() {
        Converter converter = createDefaultConverter();
        double input = 0.0;
        Calendar cal = DoubleConversions.toCalendar(input, converter);
        assertEquals(0L, cal.getTimeInMillis());
        // Verify that fields are cleared (e.g., YEAR should be 1970)
        assertEquals(1970, cal.get(Calendar.YEAR));
    }

    // -----------------------------------------------------------------------
    //  Integration style sanity checks (multiple conversions chained)
    // -----------------------------------------------------------------------

    @Test
    public void testChainedConversions_InstantToZonedDateTimeToLocalDate() {
        Converter converter = createDefaultConverter();
        double epochSeconds = 1609459200.0; // 2021‑01‑01T00:00:00Z
        Instant instant = DoubleConversions.toInstant(epochSeconds, converter);
        ZonedDateTime zdt = instant.atZone(converter.getOptions().getZoneId());
        LocalDate expectedDate = zdt.toLocalDate();
        LocalDate actualDate = DoubleConversions.toLocalDate(epochSeconds, converter);
        assertEquals(expectedDate, actualDate);
    }
}
