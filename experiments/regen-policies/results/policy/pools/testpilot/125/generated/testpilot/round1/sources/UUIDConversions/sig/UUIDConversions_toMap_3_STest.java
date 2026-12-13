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

        // Assert: the result should be a CompactMap (or at least a Map) containing the two expected entries
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map should be an instance of CompactMap", result instanceof CompactMap);

        // Verify the map contains exactly the expected keys
        assertThat("Map should contain exactly two entries", result.entrySet(), hasSize(2));
        assertThat("Map should contain key 'mostSignificantBits'", result, hasKey("mostSignificantBits"));
        assertThat("Map should contain key 'leastSignificantBits'", result, hasKey("leastSignificantBits"));

        // Verify the values match the UUID's components
        assertEquals("mostSignificantBits value is incorrect",
                uuid.getMostSignificantBits(),
                result.get("mostSignificantBits"));
        assertEquals("leastSignificantBits value is incorrect",
                uuid.getLeastSignificantBits(),
                result.get("leastSignificantBits"));
    }
}
