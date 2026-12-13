package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.GregorianCalendar;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

public class CalendarConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a Calendar with a known epoch millisecond value
        GregorianCalendar calendar = new GregorianCalendar();
        long expectedMillis = 123_456_789L;
        calendar.setTimeInMillis(expectedMillis);

        // Create a mock Converter (the method does not use it, but it must be supplied)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        AtomicLong result = CalendarConversions.toAtomicLong(calendar, mockConverter);

        // Assert: the AtomicLong should contain the same millisecond value as the Calendar
        assertEquals("AtomicLong value should match Calendar time in millis", expectedMillis, result.get());

        // Additional check: passing a non‑Calendar object should result in a ClassCastException
        try {
            CalendarConversions.toAtomicLong("not a calendar", mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
