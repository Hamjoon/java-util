package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

/**
 * Tests for {@link NumberConversions#toCalendar(Object, Converter)}.
 */
public class NumberConversions_toCalendar_32_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – a known epoch millisecond value
        final long expectedMillis = 1_622_548_800_000L; // 2021‑06‑01 00:00:00 UTC

        // Act – convert a Long and a numeric String to Calendar
        Calendar fromLong = NumberConversions.toCalendar(expectedMillis, null);
        Calendar fromString = NumberConversions.toCalendar(Long.toString(expectedMillis), null);

        // Assert – both Calendars are non‑null and contain the expected time in milliseconds
        assertNotNull("Calendar created from Long should not be null", fromLong);
        assertNotNull("Calendar created from String should not be null", fromString);

        assertEquals("Calendar from Long has wrong time", expectedMillis, fromLong.getTimeInMillis());
        assertEquals("Calendar from String has wrong time", expectedMillis, fromString.getTimeInMillis());
    }
}
