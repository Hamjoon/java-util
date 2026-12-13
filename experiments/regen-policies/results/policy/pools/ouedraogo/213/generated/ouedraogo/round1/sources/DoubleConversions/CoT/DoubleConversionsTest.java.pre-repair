package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import java.time.*;
import java.util.*;
import java.sql.Timestamp;
import java.time.Duration;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class DoubleConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private static final ZoneId UTC_ZONE = ZoneId.of("UTC");
    private static final TimeZone UTC_TZ = TimeZone.getTimeZone("UTC");

    @Before
    public void setUp() {
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(UTC_ZONE);
        when(mockOptions.getTimeZone()).thenReturn(UTC_TZ);
    }

    /* -----------------------------------------------------------------------
       1. toInstant
       ----------------------------------------------------------------------- */

    @Test
    public void testToInstantWholeAndFraction() {
        Double input = 1622548800.123456789; // 2021-06-01T12:00:00.123456789Z
        Instant result = DoubleConversions.toInstant(input, mockConverter);
        assertEquals(Instant.ofEpochSecond(1622548800L, 123_456_789L), result);
    }

    @Test
    public void testToInstantNegative() {
        Double input = -10.5; // 10.5 seconds before epoch
        Instant result = DoubleConversions.toInstant(input, mockConverter);
        assertEquals(Instant.ofEpochSecond(-10L, -500_000_000L), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstantNullInput() {
        DoubleConversions.toInstant(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       2. toDate
       ----------------------------------------------------------------------- */

    @Test
    public void testToDateConversion() {
        Double input = 1_600_000_000.0; // seconds since epoch
        Date date = DoubleConversions.toDate(input, mockConverter);
        assertEquals(new Date(1_600_000_000_000L), date);
    }

    @Test(expected = NullPointerException.class)
    public void testToDateNullInput() {
        DoubleConversions.toDate(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       3. toSqlDate
       ----------------------------------------------------------------------- */

    @Test
    public void testToSqlDateRespectsZoneId() {
        // 2022-03-15 00:00:00 UTC => 2022-03-15 in UTC
        Double input = 1647302400.0; // epoch seconds for 2022-03-15T00:00:00Z
        java.sql.Date sqlDate = DoubleConversions.toSqlDate(input, mockConverter);
        assertEquals(java.sql.Date.valueOf("2022-03-15"), sqlDate);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDateNullInput() {
        DoubleConversions.toSqlDate(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       4. toCalendar
       ----------------------------------------------------------------------- */

    @Test
    public void testToCalendarUsesTimeZone() {
        Double input = 0.0; // epoch start
        Calendar cal = DoubleConversions.toCalendar(input, mockConverter);
        assertEquals(UTC_TZ, cal.getTimeZone());
        assertEquals(0L, cal.getTimeInMillis());
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNullInput() {
        DoubleConversions.toCalendar(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       5. toLocalTime
       ----------------------------------------------------------------------- */

    @Test
    public void testToLocalTimeValid() {
        Double seconds = 3661.5; // 01:01:01.500
        LocalTime lt = DoubleConversions.toLocalTime(seconds, mockConverter);
        assertEquals(LocalTime.of(1, 1, 1, 500_000_000), lt);
    }

    @Test
    public void testToLocalTimeZero() {
        Double seconds = 0.0;
        LocalTime lt = DoubleConversions.toLocalTime(seconds, mockConverter);
        assertEquals(LocalTime.MIDNIGHT, lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeNegative() {
        Double seconds = -1.0;
        DoubleConversions.toLocalTime(seconds, mockConverter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeAboveRange() {
        // 24 hours = 86400 seconds, which is out of allowed range
        Double seconds = 86400.0;
        DoubleConversions.toLocalTime(seconds, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNullInput() {
        DoubleConversions.toLocalTime(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       6. toLocalDate
       ----------------------------------------------------------------------- */

    @Test
    public void testToLocalDateFromInstant() {
        // 2021-07-01T00:00:00Z
        Double input = 1625097600.0;
        LocalDate ld = DoubleConversions.toLocalDate(input, mockConverter);
        assertEquals(LocalDate.of(2021, 7, 1), ld);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateNullInput() {
        DoubleConversions.toLocalDate(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       7. toLocalDateTime
       ----------------------------------------------------------------------- */

    @Test
    public void testToLocalDateTimeFromInstant() {
        // 2021-07-01T12:34:56.789Z
        Double input = 1625145296.789;
        LocalDateTime ldt = DoubleConversions.toLocalDateTime(input, mockConverter);
        assertEquals(LocalDateTime.of(2021, 7, 1, 12, 34, 56, 789_000_000), ldt);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTimeNullInput() {
        DoubleConversions.toLocalDateTime(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       8. toZonedDateTime
       ----------------------------------------------------------------------- */

    @Test
    public void testToZonedDateTimeUsesZoneId() {
        Double input = 0.0; // epoch start
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(input, mockConverter);
        assertEquals(ZonedDateTime.ofInstant(Instant.EPOCH, UTC_ZONE), zdt);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTimeNullInput() {
        DoubleConversions.toZonedDateTime(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       9. toOffsetTime
       ----------------------------------------------------------------------- */

    @Test
    public void testToOffsetTimeValid() {
        Double seconds = 43200.25; // 12:00:00.250
        OffsetTime ot = DoubleConversions.toOffsetTime(seconds, mockConverter);
        assertEquals(OffsetTime.of(LocalTime.of(12, 0, 0, 250_000_000), UTC_ZONE.getRules().getOffset(Instant.EPOCH)), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTimeNegative() {
        DoubleConversions.toOffsetTime(-5.0, mockConverter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTimeAboveRange() {
        DoubleConversions.toOffsetTime(90000.0, mockConverter); // > 24h
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetTimeNullInput() {
        DoubleConversions.toOffsetTime(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       10. toOffsetDateTime
       ----------------------------------------------------------------------- */

    @Test
    public void testToOffsetDateTime() {
        Double input = 1625145296.789; // 2021-07-01T12:34:56.789Z
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(input, mockConverter);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1625145296L, 789_000_000L), UTC_ZONE), odt);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTimeNullInput() {
        DoubleConversions.toOffsetDateTime(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       11. toTimestamp
       ----------------------------------------------------------------------- */

    @Test
    public void testToTimestamp() {
        Double input = 1625145296.789;
        Timestamp ts = DoubleConversions.toTimestamp(input, mockConverter);
        assertEquals(Timestamp.from(Instant.ofEpochSecond(1625145296L, 789_000_000L)), ts);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestampNullInput() {
        DoubleConversions.toTimestamp(null, mockConverter);
    }

    /* -----------------------------------------------------------------------
       12. toDuration
       ----------------------------------------------------------------------- */

    @Test
    public void testToDurationWholeAndFraction() {
        Double input = 12345.6789; // 12345 seconds + 678_900_000 nanoseconds
        Duration dur = DoubleConversions.toDuration(input, mockConverter);
        assertEquals(Duration.ofSeconds(12345L, 678_900_000L), dur);
    }

    @Test
    public void testToDurationNegative() {
        Double input = -5.25;
        Duration dur = DoubleConversions.toDuration(input, mockConverter);
        assertEquals(Duration.ofSeconds(-5L, -250_000_000L), dur);
    }

    @Test(expected = NullPointerException.class)
    public void testToDurationNullInput() {
        DoubleConversions.toDuration(null, mockConverter);
    }
}
