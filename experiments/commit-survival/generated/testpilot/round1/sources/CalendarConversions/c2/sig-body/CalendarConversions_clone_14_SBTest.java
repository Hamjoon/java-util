package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;

public class CalendarConversions_clone_14_SBTest {

    @Test
    public void testClone() {
        // Arrange: create a calendar with a known instant
        Calendar original = new GregorianCalendar();
        original.set(2023, Calendar.JANUARY, 15, 10, 30, 45);
        original.set(Calendar.MILLISECOND, 123);

        // Mock a Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: clone the calendar via CalendarConversions
        Calendar cloned = CalendarConversions.clone(original, mockConverter);

        // Assert: the clone is a different instance
        assertNotSame("Cloned calendar should be a different object", original, cloned);
        // Assert: the clone has the same instant in time
        assertEquals("Cloned calendar should have the same time in millis",
                original.getTimeInMillis(), cloned.getTimeInMillis());

        // Mutate the original and verify the clone does not change
        original.add(Calendar.DAY_OF_MONTH, 1);
        assertNotEquals("After mutating original, cloned calendar should retain original time",
                original.getTimeInMillis(), cloned.getTimeInMillis());

        // Verify that passing a null source throws NullPointerException
        try {
            CalendarConversions.clone(null, mockConverter);
            fail("Expected NullPointerException when cloning a null Calendar");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
