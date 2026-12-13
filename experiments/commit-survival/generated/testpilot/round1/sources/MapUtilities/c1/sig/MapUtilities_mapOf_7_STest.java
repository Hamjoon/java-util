package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapUtilities_mapOf_7_STest {

    @Test
    public void testMapOf() {
        // First map instance – verify it is non‑null, empty and mutable
        Map<String, Integer> map1 = MapUtilities.mapOf();
        assertNotNull("mapOf() should not return null", map1);
        assertTrue("New map should be empty", map1.isEmpty());

        // Mutate the map and verify the change
        map1.put("one", 1);
        assertEquals("Map size should be 1 after one put", 1, map1.size());
        assertEquals("Value for key \"one\" should be 1", Integer.valueOf(1), map1.get("one"));

        // Second map instance – should be a distinct object and also start empty
        Map<String, Integer> map2 = MapUtilities.mapOf();
        assertNotNull("Second call to mapOf() should not return null", map2);
        assertNotSame("Each call to mapOf() should return a new map instance", map1, map2);
        assertTrue("Second map should be empty initially", map2.isEmpty());

        // Verify generic type inference works for a different type signature
        Map<Integer, String> map3 = MapUtilities.mapOf();
        assertNotNull("Generic map should not be null", map3);
        map3.put(42, "answer");
        assertEquals("Map size should be 1 after put", 1, map3.size());
        assertEquals("Value for key 42 should be \"answer\"", "answer", map3.get(42));
    }
}
