package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that makes it public.
 */
public class CompactMap_getNewMap_20_SDTest {

    /**
     * Simple subclass that exposes the protected {@code getNewMap()} method as public.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        public ExposedCompactMap() {
            super();
        }

        @Override
        public Map<K, V> getNewMap() {
            // Call the original protected implementation
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create an instance of the subclass
        ExposedCompactMap<String, Integer> compactMap = new ExposedCompactMap<>();

        // Act: obtain two separate map instances from getNewMap()
        Map<String, Integer> firstMap = compactMap.getNewMap();
        Map<String, Integer> secondMap = compactMap.getNewMap();

        // Assert: both maps are non‑null, empty, and of the expected concrete type
        assertNotNull("First map should not be null", firstMap);
        assertNotNull("Second map should not be null", secondMap);

        assertTrue("First map should be empty", firstMap.isEmpty());
        assertTrue("Second map should be empty", secondMap.isEmpty());

        assertTrue("First map should be a HashMap", firstMap instanceof HashMap);
        assertTrue("Second map should be a HashMap", secondMap instanceof HashMap);

        // Assert: the two maps are distinct objects
        assertNotSame("Each call should return a new map instance", firstMap, secondMap);

        // Additional sanity check: mutating one map does not affect the other
        firstMap.put("key", 42);
        assertEquals("First map should contain the inserted entry", Integer.valueOf(42), firstMap.get("key"));
        assertFalse("Second map must remain unchanged after mutating the first", secondMap.containsKey("key"));
    }
}
