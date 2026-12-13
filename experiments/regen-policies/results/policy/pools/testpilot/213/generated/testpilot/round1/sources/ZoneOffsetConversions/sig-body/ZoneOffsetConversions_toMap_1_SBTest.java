package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import org.junit.Test;
import java.time.ZoneOffset;
import java.util.Map;
import static org.junit.Assert.*;

public class ZoneOffsetConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a ZoneOffset instance and a dummy Converter (not used by the method)
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // "+05:30"
        Converter dummyConverter = null; // the method does not depend on this argument

        // Act: invoke the static toMap method
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter);

        // Assert: result map should contain exactly one entry with the correct key and value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Resulting map should contain exactly one entry", 1, result.size());

        // The key is defined as a constant in ZoneOffsetConversions
        String expectedKey = ZoneOffsetConversions.ZONE_OFFSET;
        assertTrue("Resulting map should contain the key '" + expectedKey + "'", result.containsKey(expectedKey));

        // The value should be the ISO‑8601 string representation of the offset
        String expectedValue = offset.getId(); // e.g., "+05:30"
        assertEquals("Value for key '" + expectedKey + "' should match offset ID", expectedValue, result.get(expectedKey));
    }
}
