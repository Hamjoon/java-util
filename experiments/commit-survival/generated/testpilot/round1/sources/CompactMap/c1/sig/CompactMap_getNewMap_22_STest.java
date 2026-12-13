package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactMap_getNewMap_22_STest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} visible for testing.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        /** expose the protected method */
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create an instance of the concrete subclass
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();

        // Act – obtain two fresh maps from the protected method
        Map<String, Integer> first = map.exposeGetNewMap();
        Map<String, Integer> second = map.exposeGetNewMap();

        // Assert – both maps are non‑null
        assertNotNull("First map should not be null", first);
        assertNotNull("Second map should not be null", second);

        // Assert – they are distinct objects (a new map each call)
        assertNotSame("Each call should return a new map instance", first, second);

        // Assert – both maps start empty
        assertTrue("First map should be empty", first.isEmpty());
        assertTrue("Second map should be empty", second.isEmpty());

        // Mutate the first map and verify the second map remains unchanged
        first.put("key", 42);
        assertEquals("First map should contain the inserted entry", 1, first.size());
        assertTrue("Second map must still be empty after first map is mutated", second.isEmpty());

        // Verify that the map returned is a concrete implementation of java.util.Map
        assertTrue("Returned object must implement java.util.Map", first instanceof Map);
    }
}
