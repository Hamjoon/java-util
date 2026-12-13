package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapUtilities_mapOf_7_SDTest {

    @Test
    public void testMapOf() {
        // Obtain an empty map from the utility method
        Map<String, Integer> map = MapUtilities.mapOf();

        // The map must not be null
        assertNotNull("mapOf() returned null", map);

        // It must be empty and have size 0
        assertTrue("map should be empty", map.isEmpty());
        assertEquals("map size should be 0", 0, map.size());

        // Retrieving any key should return null
        assertNull("Getting a non‑existent key should return null", map.get("anyKey"));

        // The map should be immutable – attempts to modify must throw
        try {
            map.put("key", 1);
            fail("Expected UnsupportedOperationException when modifying the map returned by mapOf()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
