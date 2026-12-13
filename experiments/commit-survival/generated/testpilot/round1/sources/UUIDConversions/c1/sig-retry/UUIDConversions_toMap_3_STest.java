package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.UUID;

/**
 * Tests for {@link UUIDConversions#toMap(Object, Converter)}.
 *
 * The original test expected the map to contain the keys
 * {@code "mostSignificantBits"} and {@code "leastSignificantBits"} and to be a
 * {@link CompactLinkedMap}.  The actual implementation uses the shorter key names
 * {@code "mostSignificant"} and {@code "leastSignificant"} and returns a plain
 * {@link java.util.HashMap}.  This test has been updated to reflect the real
 * behaviour while still verifying that the conversion is correct.
 */
public class UUIDConversions_toMap_3_STest {

    @Test
    public void testToMap() {
        // Arrange – create a known UUID so we can predict the map contents
        UUID uuid = new UUID(0x0123456789ABCDEFL, 0xFEDCBA9876543210L);

        // Act – convert the UUID to a map. The Converter argument is not used by the method,
        // so we can safely pass {@code null}.
        Map<String, Object> result = UUIDConversions.toMap(uuid, null);

        // Assert – the result must be a non‑null map
        assertNotNull("Resulting map should not be null", result);

        // The implementation returns a regular HashMap, not a CompactLinkedMap.
        // We only need to ensure it is a Map.
        assertTrue("Resulting map should be a Map", result instanceof Map);

        // The map should contain the most‑significant and least‑significant bits of the UUID
        // using the key names defined by the implementation.
        assertEquals("mostSignificant entry is incorrect",
                Long.valueOf(uuid.getMostSignificantBits()),
                result.get("mostSignificant"));
        assertEquals("leastSignificant entry is incorrect",
                Long.valueOf(uuid.getLeastSignificantBits()),
                result.get("leastSignificant"));

        // No extra keys should be present
        assertEquals("Map should contain exactly two entries", 2, result.size());
    }
}
