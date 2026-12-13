package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_clone_14_SBTest {

    @Test
    public void testClone() {
        // Create a GregorianCalendar with a specific time zone and date/time
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar original = new GregorianCalendar(tz);
        original.set(2023, Calendar.MARCH, 15, 10, 30, 45);
        original.set(Calendar.MILLISECOND, 123);
        long originalTime = original.getTimeInMillis();

        // Perform the clone via CalendarConversions.clone
        Calendar cloned = CalendarConversions.clone(original, null);

        // Verify that a new instance is returned
        assertNotSame("Cloned calendar should be a different instance", original, cloned);

        // Verify that the cloned calendar has the same time value
        assertEquals("Cloned calendar should have the same time in millis", originalTime, cloned.getTimeInMillis());

        // Verify that the time zone is preserved
        assertEquals("Cloned calendar should preserve the time zone", tz, cloned.getTimeZone());

        // Verify that the fields (year, month, day, hour, minute, second, millisecond) match
        assertEquals(original.get(Calendar.YEAR), cloned.get(Calendar.YEAR));
        assertEquals(original.get(Calendar.MONTH), cloned.get(Calendar.MONTH));
        assertEquals(original.get(Calendar.DAY_OF_MONTH), cloned.get(Calendar.DAY_OF_MONTH));
        assertEquals(original.get(Calendar.HOUR_OF_DAY), cloned.get(Calendar.HOUR_OF_DAY));
        assertEquals(original.get(Calendar.MINUTE), cloned.get(Calendar.MINUTE));
        assertEquals(original.get(Calendar.SECOND), cloned.get(Calendar.SECOND));
        assertEquals(original.get(Calendar.MILLISECOND), cloned.get(Calendar.MILLISECOND));

        // Mutate the original and ensure the clone does not change
        original.add(Calendar.DAY_OF_MONTH, 5);
        original.add(Calendar.HOUR_OF_DAY, 2);
        assertNotEquals("After mutating original, cloned time should differ", original.getTimeInMillis(), cloned.getTimeInMillis());
    }
}
