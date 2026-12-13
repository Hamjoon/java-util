package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#clone(Object, Converter)}.
 */
public class CalendarConversions_clone_14_STest {

    @Test
    public void testClone() {
        // Arrange – create a fully‑configured Calendar instance
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar original = new GregorianCalendar(utc);
        original.set(2023, Calendar.DECEMBER, 25, 15, 30, 45);
        original.set(Calendar.MILLISECOND, 123);
        original.setLenient(false);
        original.setFirstDayOfWeek(Calendar.MONDAY);
        original.setMinimalDaysInFirstWeek(4);

        // A mock Converter – the clone implementation does not use it,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Calendar cloned = CalendarConversions.clone(original, mockConverter);

        // Assert – the clone must be a different instance
        assertNotSame("Cloned calendar should be a different object", original, cloned);

        // The time (millis) must be identical
        assertEquals("Cloned calendar must have the same instant",
                     original.getTimeInMillis(),
                     cloned.getTimeInMillis());

        // Time zone must be preserved
        assertEquals("Cloned calendar must retain the original time zone",
                     original.getTimeZone(),
                     cloned.getTimeZone());

        // Leniency, first day of week and minimal days in first week must be copied
        assertEquals("Leniency should be copied", original.isLenient(), cloned.isLenient());
        assertEquals("First day of week should be copied",
                     original.getFirstDayOfWeek(),
                     cloned.getFirstDayOfWeek());
        assertEquals("Minimal days in first week should be copied",
                     original.getMinimalDaysInFirstWeek(),
                     cloned.getMinimalDaysInFirstWeek());

        // Verify that the mock Converter was not used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
