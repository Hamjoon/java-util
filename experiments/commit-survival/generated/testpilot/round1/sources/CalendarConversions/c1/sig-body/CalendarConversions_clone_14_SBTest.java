package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import org.mockito.Mockito;

public class CalendarConversions_clone_14_SBTest {

    @Test
    public void testClone() {
        // Arrange: create a specific GregorianCalendar instance
        Calendar original = new GregorianCalendar(2023, Calendar.JANUARY, 1, 12, 30, 45);
        original.set(Calendar.MILLISECOND, 123);

        // Mock a Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: clone the calendar using the method under test
        Calendar cloned = CalendarConversions.clone(original, mockConverter);

        // Assert: the clone is a different object but represents the same instant in time
        assertNotSame("Cloned calendar should be a different instance", original, cloned);
        assertEquals("Cloned calendar should have the same time in millis as the original",
                original.getTimeInMillis(), cloned.getTimeInMillis());

        // Modify the original and verify the clone remains unchanged
        original.add(Calendar.DAY_OF_MONTH, 1);
        assertNotEquals("After modifying the original, cloned calendar should retain the old time",
                original.getTimeInMillis(), cloned.getTimeInMillis());

        // Verify that passing a non‑Calendar object results in a ClassCastException
        try {
            CalendarConversions.clone("not a calendar", mockConverter);
            fail("Expected ClassCastException when cloning a non‑Calendar object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
