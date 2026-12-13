package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import java.util.Map;
import java.util.LinkedHashMap;
import java.lang.reflect.Field;

public class TimeZoneConversions_toMap_3_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange – a known TimeZone instance
        TimeZone tz = TimeZone.getTimeZone("UTC");

        // Act – invoke the method under test (converter argument is not used)
        Map<String, Object> result = TimeZoneConversions.toMap(tz, null);

        // Assert – result is a LinkedHashMap with exactly one entry
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        assertEquals("Result map should contain exactly one entry", 1, result.size());

        // Determine the expected key name via reflection (static field ZONE)
        Field zoneField = TimeZoneConversions.class.getDeclaredField("ZONE");
        zoneField.setAccessible(true);
        String zoneKey = (String) zoneField.get(null);

        // Verify the map contains the correct key/value pair
        assertTrue("Result map should contain the zone key", result.containsKey(zoneKey));
        assertEquals("Result map should contain the correct zone ID", tz.getID(), result.get(zoneKey));

        // Additional negative test – passing a non‑TimeZone should throw ClassCastException
        try {
            TimeZoneConversions.toMap("not a timezone", null);
            fail("Expected ClassCastException when passing a non‑TimeZone object");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}
