package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#clone(Object, Converter)}.
 */
public class CalendarConversions_clone_15_STest {

    /**
     * Scenario 1 – cloning a genuine {@link Calendar} instance.
     */
    @Test
    public void testCloneCalendarInstance() {
        // set up a calendar with a variety of fields
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        GregorianCalendar original = new GregorianCalendar(tz);
        original.setLenient(false);
        original.setFirstDayOfWeek(Calendar.MONDAY);
        original.setMinimalDaysInFirstWeek(4);
        original.set(2023, Calendar.MARCH, 15, 10, 30, 45);
        original.set(Calendar.MILLISECOND, 123);

        // invoke the method under test
        Calendar cloned = CalendarConversions.clone(original, null);

        // a new instance must be returned
        assertNotSame("clone should return a different Calendar instance", original, cloned);
        // all relevant state must be identical
        assertEquals("time in millis should be equal", original.getTimeInMillis(), cloned.getTimeInMillis());
        assertEquals("time zone should be equal", original.getTimeZone(), cloned.getTimeZone());
        assertEquals("lenient flag should be equal", original.isLenient(), cloned.isLenient());
        assertEquals("first day of week should be equal", original.getFirstDayOfWeek(), cloned.getFirstDayOfWeek());
        assertEquals("minimal days in first week should be equal", original.getMinimalDaysInFirstWeek(),
                     cloned.getMinimalDaysInFirstWeek());
    }

    /**
     * Scenario 2 – passing a non‑{@link Calendar} source.
     *
     * The current implementation of {@code CalendarConversions.clone} casts the source
     * to {@code Calendar} before checking its type, which results in a {@code ClassCastException}
     * for non‑calendar objects. This test documents that behaviour.
     */
    @Test
    public void testCloneWithNonCalendarThrowsClassCastException() {
        // a mock converter – it should never be invoked because the cast fails first
        Converter mockConverter = Mockito.mock(Converter.class);

        try {
            CalendarConversions.clone("someString", mockConverter);
            fail("Expected ClassCastException when cloning a non‑Calendar source");
        } catch (ClassCastException expected) {
            // expected path – nothing to do
        }

        // verify that the mock converter was not used at all
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
