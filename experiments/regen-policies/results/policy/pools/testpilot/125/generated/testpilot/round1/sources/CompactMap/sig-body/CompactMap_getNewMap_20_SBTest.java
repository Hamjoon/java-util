package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactMap_getNewMap_20_SBTest {

    /**
     * Simple subclass that makes {@code getNewMap()} visible for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        TestCompactMap<String, Integer> cm = new TestCompactMap<>();

        // First call – should return a fresh, empty HashMap
        Map<String, Integer> map1 = cm.exposeGetNewMap();
        assertNotNull("First map should not be null", map1);
        assertTrue("First map should be empty", map1.isEmpty());
        assertTrue("First map should be a HashMap", map1 instanceof HashMap);
        // Mutate the map to ensure it is a real mutable collection
        map1.put("one", 1);
        assertEquals("Map should contain the inserted entry", Integer.valueOf(1), map1.get("one"));

        // Second call – should return a different, also empty HashMap
        Map<String, Integer> map2 = cm.exposeGetNewMap();
        assertNotNull("Second map should not be null", map2);
        assertTrue("Second map should be empty", map2.isEmpty());
        assertTrue("Second map should be a HashMap", map2 instanceof HashMap);
        assertNotSame("Each call must return a new map instance", map1, map2);
        // Ensure the second map is independent of the first
        assertNull("Second map must not contain entries from the first map", map2.get("one"));
    }
}
