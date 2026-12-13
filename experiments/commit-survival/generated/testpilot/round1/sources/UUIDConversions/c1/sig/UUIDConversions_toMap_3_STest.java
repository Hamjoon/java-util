package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.UUID;

/**
 * Tests for {@link UUIDConversions#toMap(Object, Converter)}.
 */
public class UUIDConversions_toMap_3_STest {

    @Test
    public void testToMap() {
        // Arrange – create a known UUID so we can predict the map contents
        UUID uuid = new UUID(0x0123456789ABCDEFL, 0xFEDCBA9876543210L);

        // Act – convert the UUID to a map. The Converter argument is not used by the method,
        // so we can safely pass {@code null}.
        Map<String, Object> result = UUIDConversions.toMap(uuid, null);

        // Assert – the result must be a non‑null CompactLinkedMap containing the two expected entries
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // The map should contain the most‑significant and least‑significant bits of the UUID
        assertEquals("mostSignificantBits entry is incorrect",
                uuid.getMostSignificantBits(),
                result.get("mostSignificantBits"));
        assertEquals("leastSignificantBits entry is incorrect",
                uuid.getLeastSignificantBits(),
                result.get("leastSignificantBits"));

        // No extra keys should be present
        assertEquals("Map should contain exactly two entries", 2, result.size());
    }
}
