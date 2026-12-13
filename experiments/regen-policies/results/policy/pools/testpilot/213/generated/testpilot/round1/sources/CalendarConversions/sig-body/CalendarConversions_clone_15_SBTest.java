package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_clone_15_SBTest {

    @Test
    public void testClone() {
        // Arrange: create a Calendar with a known instant
        Calendar original = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        original.set(2023, Calendar.JANUARY, 15, 10, 30, 45);
        original.set(Calendar.MILLISECOND, 123);

        // Mock a Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: clone the calendar
        Calendar cloned = CalendarConversions.clone(original, mockConverter);

        // Assert: the clone is a different instance but represents the same instant
        assertNotSame("Clone should be a different object", original, cloned);
        assertEquals("Clone should have the same time in millis", original.getTimeInMillis(), cloned.getTimeInMillis());

        // Mutate the original and verify the clone remains unchanged
        original.add(Calendar.DAY_OF_MONTH, 1);
        assertNotEquals("Clone should remain unchanged after original is modified",
                original.getTimeInMillis(), cloned.getTimeInMillis());

        // Verify that passing a non‑Calendar object results in a ClassCastException
        try {
            CalendarConversions.clone("not a calendar", mockConverter);
            fail("Expected ClassCastException when cloning a non‑Calendar object");
        } catch (ClassCastException expected) {
            // Expected exception
        }
    }
}
