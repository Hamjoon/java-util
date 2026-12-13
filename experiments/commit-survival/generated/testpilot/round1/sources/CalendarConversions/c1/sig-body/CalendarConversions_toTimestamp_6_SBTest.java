package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class CalendarConversions_toTimestamp_6_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a known calendar instant
        Calendar cal = new GregorianCalendar();
        long expectedMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        cal.setTimeInMillis(expectedMillis);

        // Use a mock Converter – the method under test does not invoke it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the calendar to a Timestamp
        Timestamp ts = CalendarConversions.toTimestamp(cal, mockConverter);

        // Assert: the Timestamp reflects the same instant as the Calendar
        assertEquals(expectedMillis, ts.getTime());

        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional check: passing a non‑Calendar should result in ClassCastException
        Object notACalendar = new Object();
        try {
            CalendarConversions.toTimestamp(notACalendar, mockConverter);
            fail("Expected ClassCastException when converting a non‑Calendar object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
