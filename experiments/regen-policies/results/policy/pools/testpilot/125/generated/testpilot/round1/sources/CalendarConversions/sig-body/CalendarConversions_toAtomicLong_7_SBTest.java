package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

public class CalendarConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a deterministic Calendar instance (UTC) with known epoch millis
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long expectedMillis = cal.getTimeInMillis();

        // Use a mock Converter – the method under test does not actually use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        AtomicLong result = CalendarConversions.toAtomicLong(cal, mockConverter);

        // Assert: result is non‑null and contains the expected epoch milliseconds
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong value should match Calendar epoch millis", expectedMillis, result.get());

        // Additional check: passing a non‑Calendar should result in a ClassCastException
        try {
            CalendarConversions.toAtomicLong("not a calendar", mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
