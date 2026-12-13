package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toCalendar(Object, Converter)}.
 */
public class MapConversions_toCalendar_22_STest {

    @Test
    public void testToCalendarFromMap() {
        // Build a map that represents a specific date/time.
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("year", 2023);
        map.put("month", Calendar.MARCH);          // months are zero‑based in Calendar
        map.put("day", 15);
        map.put("hour", 10);
        map.put("minute", 30);
        map.put("second", 45);
        map.put("millisecond", 123);

        Calendar cal = MapConversions.toCalendar(map, null);
        assertNotNull("Conversion should produce a Calendar", cal);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.MARCH, cal.get(Calendar.MONTH));
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(10, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, cal.get(Calendar.MINUTE));
        assertEquals(45, cal.get(Calendar.SECOND));
        assertEquals(123, cal.get(Calendar.MILLISECOND));
    }

    @Test(expected = ClassCastException.class)
    public void testToCalendarWithInvalidSource() {
        // The current implementation expects a Map; passing a Calendar directly
        // should result in a ClassCastException.
        Calendar source = Calendar.getInstance();
        MapConversions.toCalendar(source, null);
    }
}
