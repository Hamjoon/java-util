package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toMap(Object, Converter)}.
 */
public class CalendarConversions_toMap_21_STest {

    @Test
    public void testToMap() {
        // Arrange: a known calendar instance in a known time‑zone
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar cal = new GregorianCalendar(utc);
        cal.set(Calendar.YEAR, 2022);
        cal.set(Calendar.MONTH, Calendar.MARCH);          // March = 2 (0‑based)
        cal.set(Calendar.DAY_OF_MONTH, 15);
        cal.set(Calendar.HOUR_OF_DAY, 10);
        cal.set(Calendar.MINUTE, 20);
        cal.set(Calendar.SECOND, 30);
        cal.set(Calendar.MILLISECOND, 456);

        // Act: convert the calendar to a map using a real Converter instance
        Converter converter = new Converter(); // non‑null converter required by CalendarConversions
        Map<String, Object> map = CalendarConversions.toMap(cal, converter);

        // Assert: map is not null and contains the expected entries
        assertNotNull("Resulting map should not be null", map);

        // Calendar fields – compare against the original calendar values
        assertEquals("Year mismatch", cal.get(Calendar.YEAR), map.get("year"));
        // Month is usually expressed as 1‑based in conversion utilities
        int expectedMonth = cal.get(Calendar.MONTH) + 1;
        assertEquals("Month mismatch", expectedMonth, map.get("month"));
        assertEquals("Day mismatch", cal.get(Calendar.DAY_OF_MONTH), map.get("day"));
        assertEquals("Hour mismatch", cal.get(Calendar.HOUR_OF_DAY), map.get("hour"));
        assertEquals("Minute mismatch", cal.get(Calendar.MINUTE), map.get("minute"));
        assertEquals("Second mismatch", cal.get(Calendar.SECOND), map.get("second"));
        assertEquals("Millisecond mismatch", cal.get(Calendar.MILLISECOND), map.get("millisecond"));
        assertEquals("Timezone ID mismatch", utc.getID(), map.get("timezone"));
    }
}
