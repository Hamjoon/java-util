package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Fixed test for {@link CalendarConversions#toLocalDateTime(Calendar, Converter)}.
 * The original test attempted to pass {@link java.time.ZonedDateTime} and
 * {@link java.time.LocalDateTime} instances to this method, which only accepts
 * {@link java.util.Calendar} and therefore caused a {@code ClassCastException}.
 *
 * This version limits the test to the supported input type (Calendar) and
 * verifies that the conversion correctly preserves date‑time fields including
 * milliseconds (converted to nanoseconds).
 */
public class CalendarConversions_toLocalDateTime_9_SBTest {

    @Test
    public void testToLocalDateTime_FromCalendar() {
        // A mock Converter is supplied – CalendarConversions does not need it for the
        // types we are testing, but the signature requires it.
        Converter converter = Mockito.mock(Converter.class);

        // Calendar → LocalDateTime (UTC zone)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // Note: month is zero‑based in Calendar, so Calendar.MAY == 4 (May)
        cal.set(2023, Calendar.MAY, 15, 13, 45, 30); // year, month (0‑based), day, hour, minute, second
        cal.set(Calendar.MILLISECOND, 123);          // milliseconds

        // Expected LocalDateTime – nanoseconds are milliseconds * 1_000_000
        LocalDateTime expected = LocalDateTime.of(2023, 5, 15, 13, 45, 30, 123_000_000);

        LocalDateTime actual = CalendarConversions.toLocalDateTime(cal, converter);
        assertEquals("Calendar conversion failed", expected, actual);
    }

    // -------------------------------------------------------------------------
    // The following tests are retained for completeness but are commented out
    // because CalendarConversions.toLocalDateTime does not accept these types.
    // If future versions add overloads for ZonedDateTime or LocalDateTime,
    // these tests can be re‑enabled.
    // -------------------------------------------------------------------------

    /*
    @Test
    public void testToLocalDateTime_FromZonedDateTime() {
        Converter converter = Mockito.mock(Converter.class);
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0,
                                            ZoneId.of("America/New_York"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime actual = CalendarConversions.toLocalDateTime(zdt, converter);
        assertEquals("ZonedDateTime conversion failed", expected, actual);
    }

    @Test
    public void testToLocalDateTime_FromLocalDateTime() {
        Converter converter = Mockito.mock(Converter.class);
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 2, 3, 4, 5, 600_000_000);
        LocalDateTime actual = CalendarConversions.toLocalDateTime(ldt, converter);
        assertEquals("LocalDateTime conversion failed", ldt, actual);
    }
    */
}
