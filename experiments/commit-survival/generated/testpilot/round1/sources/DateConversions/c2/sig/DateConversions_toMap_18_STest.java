package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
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
        // Use a fixed instant (1970‑01‑01T00:00:00.123Z) to make the expectations deterministic
        Date date = new Date(123L); // 123 milliseconds after the epoch

        // Build a Calendar in UTC to extract the expected field values
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(date);

        // Call the method under test
        Map<String, Object> map = DateConversions.toMap(date, null);

        // Verify the concrete map implementation
        assertTrue("Result should be a CompactLinkedMap", map instanceof CompactLinkedMap);

        // Verify that all expected keys are present
        assertEquals("Year mismatch", cal.get(Calendar.YEAR), map.get("year"));
        // Month is usually 1‑based in the map representation
        int expectedMonth = cal.get(Calendar.MONTH) + 1;
        assertEquals("Month mismatch", expectedMonth, map.get("month"));
        assertEquals("Day mismatch", cal.get(Calendar.DAY_OF_MONTH), map.get("day"));
        assertEquals("Hour mismatch", cal.get(Calendar.HOUR_OF_DAY), map.get("hour"));
        assertEquals("Minute mismatch", cal.get(Calendar.MINUTE), map.get("minute"));
        assertEquals("Second mismatch", cal.get(Calendar.SECOND), map.get("second"));
        assertEquals("Millisecond mismatch", cal.get(Calendar.MILLISECOND), map.get("millisecond"));
        assertEquals("Timezone mismatch", cal.getTimeZone().getID(), map.get("timezone"));

        // The map should contain exactly the eight entries we have verified
        assertEquals("Unexpected number of entries in the map", 8, map.size());
    }
}
