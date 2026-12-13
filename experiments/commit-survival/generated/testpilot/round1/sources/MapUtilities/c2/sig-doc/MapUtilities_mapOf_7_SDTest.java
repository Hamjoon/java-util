package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapUtilities_mapOf_7_SDTest {

    @Test
    public void testMapOf() {
        // Obtain the map from the utility method
        Map<String, Integer> map = MapUtilities.mapOf();

        // The map should never be null
        assertNotNull("mapOf() returned null", map);

        // It should be empty initially
        assertTrue("map should be empty", map.isEmpty());

        // Retrieving any key should return null
        assertNull("Getting a non‑existent key should return null", map.get("anyKey"));

        // The map returned by mapOf() is expected to be immutable (like JDK 9+ Map.of())
        // Verify that put() throws UnsupportedOperationException
        try {
            map.put("key", 1);
            fail("Expected UnsupportedOperationException when calling put() on the map returned by mapOf()");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Verify that remove() also throws UnsupportedOperationException
        try {
            map.remove("key");
            fail("Expected UnsupportedOperationException when calling remove() on the map returned by mapOf()");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
