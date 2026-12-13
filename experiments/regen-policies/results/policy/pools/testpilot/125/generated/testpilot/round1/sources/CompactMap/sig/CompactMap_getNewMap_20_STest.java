package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactMap_getNewMap_20_STest {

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
        // Arrange: create a fresh CompactMap subclass instance
        TestCompactMap<String, Integer> map = new TestCompactMap<>();

        // Act: obtain a new underlying map via the protected method
        Map<String, Integer> newMap1 = map.exposeGetNewMap();

        // Assert: the returned map is non‑null, empty and mutable
        assertNotNull("getNewMap() should never return null", newMap1);
        assertTrue("New map should be empty initially", newMap1.isEmpty());

        // Mutate the map and verify it behaves like a normal mutable Map
        newMap1.put("one", 1);
        assertEquals("Map should contain the inserted entry", Integer.valueOf(1), newMap1.get("one"));
        assertEquals("Map size should be 1 after insertion", 1, newMap1.size());

        // Act again: request a second map instance
        Map<String, Integer> newMap2 = map.exposeGetNewMap();

        // Assert: a distinct map instance is returned each time
        assertNotSame("Each call to getNewMap() should return a new map instance", newMap1, newMap2);
        assertTrue("Second map should also be empty initially", newMap2.isEmpty());

        // Verify that the second map is independent of the first
        newMap2.put("two", 2);
        assertNull("First map must not see entries added to the second map", newMap1.get("two"));
        assertEquals("Second map should contain its own entry", Integer.valueOf(2), newMap2.get("two"));
    }
}
