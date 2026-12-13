package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DateConversions_toMap_18_STest {

    @Test
    public void testToMap() {
        // Fixed instant (1970‑01‑01T00:00:00.123Z) for deterministic expectations
        Date date = new Date(123L); // 123 ms after the epoch

        // Build a Calendar in UTC to obtain the expected field values
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(date);

        // Create a Converter with UTC as its default time‑zone (the method under test
        // reads the time‑zone from the Converter's Options object)
        Converter converter = new Converter();
        converter.getOptions().setTimeZone(TimeZone.getTimeZone("UTC"));

        // Call the method under test
        Map<String, Object> map = DateConversions.toMap(date, converter);

        // Verify the concrete map implementation
        assertTrue("Result should be a CompactLinkedMap", map instanceof CompactLinkedMap);

        // Verify that all expected keys are present and have the correct values
        assertEquals("Year mismatch", cal.get(Calendar.YEAR), map.get("year"));
        // Month is 1‑based in the map representation
        int expectedMonth = cal.get(Calendar.MONTH) + 1;
        assertEquals("Month mismatch", expectedMonth, map.get("month"));
        assertEquals("Day mismatch", cal.get(Calendar.DAY_OF_MONTH), map.get("day"));
        assertEquals("Hour mismatch", cal.get(Calendar.HOUR_OF_DAY), map.get("hour"));
        assertEquals("Minute mismatch", cal.get(Calendar.MINUTE), map.get("minute"));
        assertEquals("Second mismatch", cal.get(Calendar.SECOND), map.get("second"));
        assertEquals("Millisecond mismatch", cal.get(Calendar.MILLISECOND), map.get("millisecond"));
        assertEquals("Timezone mismatch", "UTC", map.get("timezone"));

        // The map should contain exactly the eight entries we have verified
        assertEquals("Unexpected number of entries in the map", 8, map.size());
    }
}
