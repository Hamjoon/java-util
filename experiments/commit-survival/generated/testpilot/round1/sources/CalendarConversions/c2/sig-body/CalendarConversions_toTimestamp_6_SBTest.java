package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toTimestamp(Object, Converter)}.
 */
public class CalendarConversions_toTimestamp_6_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a Calendar set to a known instant (UTC to avoid timezone drift)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long expectedMillis = cal.getTimeInMillis();
        Timestamp expectedTimestamp = new Timestamp(expectedMillis);

        // Act: convert the Calendar to a Timestamp
        Timestamp actualTimestamp = CalendarConversions.toTimestamp(cal, null);

        // Assert: the conversion yields the exact same millisecond value
        assertEquals("Timestamp milliseconds should match Calendar milliseconds",
                expectedTimestamp.getTime(), actualTimestamp.getTime());
        assertEquals("Timestamp nanos should match Calendar milliseconds converted to nanos",
                expectedTimestamp.getNanos(), actualTimestamp.getNanos());

        // Additional check: passing a non‑Calendar object should result in a ClassCastException
        try {
            CalendarConversions.toTimestamp(new Object(), null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected path – test passes
            assertThat(e.getMessage(), Matchers.containsString("java.util.Calendar"));
        }
    }
}
