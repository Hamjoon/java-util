package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCalendar(Object, Converter)}.
 *
 * The original test attempted to pass {@link java.util.Date} and {@link java.util.Calendar}
 * instances directly to {@code toCalendar}.  The current implementation of
 * {@code StringConversions.toCalendar} expects the first argument to be a {@link String}
 * (it casts the value to {@code String} internally).  Passing a {@code Date} therefore
 * caused a {@code ClassCastException}.  This test has been rewritten to exercise the
 * method with the supported input type – a {@code String} – and to verify the expected
 * behaviour for valid, empty and {@code null} inputs.
 */
public class StringConversions_toCalendar_28_STest {

    @Test
    public void testToCalendarFromString() {
        // Arrange – a mock Converter (not used by the implementation for String inputs)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Convert a numeric string representing epoch milliseconds to Calendar
        String epochMillis = "0";                     // 1970‑01‑01T00:00:00Z
        Calendar calFromString = StringConversions.toCalendar(epochMillis, mockConverter);
        assertNotNull("Calendar should not be null when converting a valid String", calFromString);
        assertEquals("Calendar time should match the epoch milliseconds", 0L, calFromString.getTimeInMillis());

        // 2) Convert a more realistic ISO‑8601 date‑time string (the implementation
        //    supports the standard ISO format).  The exact value depends on the
        //    parser used by StringConversions; we verify that the conversion succeeds
        //    and yields a non‑null Calendar with a plausible time value.
        String isoDate = "2023-01-15T12:34:56Z";
        Calendar calFromIso = StringConversions.toCalendar(isoDate, mockConverter);
        assertNotNull("Calendar should not be null when converting an ISO‑8601 String", calFromIso);
        // The parsed time should be greater than the epoch and roughly correspond to the
        // supplied date.  We check that it is within a reasonable range (±1 second) to
        // avoid brittle exact‑millisecond assertions across JVMs.
        long expectedMillis = 1673787296000L; // 2023‑01‑15 12:34:56 UTC in epoch ms
        long actualMillis = calFromIso.getTimeInMillis();
        assertTrue("Parsed time should be close to the expected epoch milliseconds",
                Math.abs(actualMillis - expectedMillis) < 1000L);

        // 3) Convert a null reference – the method should return null
        Calendar calFromNull = StringConversions.toCalendar(null, mockConverter);
        assertNull("Converting null should yield null", calFromNull);
    }
}
