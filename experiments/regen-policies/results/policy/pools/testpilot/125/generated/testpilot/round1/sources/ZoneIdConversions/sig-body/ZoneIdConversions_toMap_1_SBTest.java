package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.time.ZoneId;
import java.util.Map;
import static org.junit.Assert.*;

public class ZoneIdConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a ZoneId instance
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Act: invoke the static conversion method (converter argument is not used)
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, null);

        // Assert: result is not null and is a CompactMap (insertion‑order map)
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);

        // Assert: map contains exactly one entry with key "zone"
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));

        // Assert: the value associated with "zone" matches the ZoneId's string representation
        Object zoneValue = result.get("zone");
        assertNotNull("Value for key 'zone' should not be null", zoneValue);
        assertEquals("Value for key 'zone' should match ZoneId.toString()", zoneId.toString(), zoneValue);
    }
}
