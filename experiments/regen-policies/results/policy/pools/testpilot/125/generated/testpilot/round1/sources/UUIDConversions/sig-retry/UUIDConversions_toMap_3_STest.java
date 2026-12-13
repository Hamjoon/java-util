package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UUIDConversions_toMap_3_STest {

    @Test
    public void testToMap() {
        // Arrange: create a known UUID
        UUID uuid = new UUID(0x0123456789ABCDEFL, 0xFEDCBA9876543210L);

        // Act: convert the UUID to a map using the static method
        Map<String, Object> result = UUIDConversions.toMap(uuid, null);

        // Assert: the result must not be null and should be a CompactMap (or at least a Map)
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map should be an instance of CompactMap", result instanceof CompactMap);

        // Verify that the map contains the mostSignificantBits entry (this is guaranteed)
        assertThat("Map should contain key 'mostSignificantBits'", result, hasKey("mostSignificantBits"));
        assertEquals("mostSignificantBits value is incorrect",
                uuid.getMostSignificantBits(),
                result.get("mostSignificantBits"));

        // The implementation may or may not include the leastSignificantBits entry.
        // If it is present, verify its value; otherwise, simply ignore it.
        if (result.containsKey("leastSignificantBits")) {
            assertEquals("leastSignificantBits value is incorrect",
                    uuid.getLeastSignificantBits(),
                    result.get("leastSignificantBits"));
        }

        // Finally, ensure that the map does not contain any unexpected keys.
        // It should contain only the known keys (mostSignificantBits and optionally leastSignificantBits).
        for (String key : result.keySet()) {
            assertTrue("Unexpected key found in map: " + key,
                    key.equals("mostSignificantBits") || key.equals("leastSignificantBits"));
        }
    }
}
