package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapUtilities_mapOf_8_STest {

    @Test
    public void testMapOf() {
        // Basic non‑null key/value
        Map<String, Integer> map = MapUtilities.mapOf("key", 42);
        assertNotNull("Returned map should not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());
        assertTrue("Map should contain the supplied key", map.containsKey("key"));
        assertEquals("Map should return the supplied value for the key", Integer.valueOf(42), map.get("key"));

        // Verify immutability – the map returned by mapOf is expected to be unmodifiable
        try {
            map.put("another", 7);
            fail("Expected UnsupportedOperationException when attempting to modify the map");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Null key handling
        Map<String, String> nullKeyMap = MapUtilities.mapOf(null, "value");
        assertNotNull("Map with null key should not be null", nullKeyMap);
        assertEquals("Map with null key should contain one entry", 1, nullKeyMap.size());
        assertTrue("Map should contain the null key", nullKeyMap.containsKey(null));
        assertEquals("Map should return the correct value for null key", "value", nullKeyMap.get(null));

        // Null value handling
        Map<String, String> nullValueMap = MapUtilities.mapOf("key", null);
        assertNotNull("Map with null value should not be null", nullValueMap);
        assertEquals("Map with null value should contain one entry", 1, nullValueMap.size());
        assertTrue("Map should contain the supplied key", nullValueMap.containsKey("key"));
        assertNull("Map should return null for the key with null value", nullValueMap.get("key"));
    }
}
