package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCIHashMap}.
 * The method is accessed via a concrete subclass that makes it public.
 */
public class CompactCIHashMap_getNewMap_1_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code getNewMap()} method.
     */
    private static class ExposedCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {
        @Override
        public Map<K, V> getNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create an instance of the subclass
        ExposedCompactCIHashMap<String, Integer> map = new ExposedCompactCIHashMap<>();

        // Act: obtain a new underlying map via the protected method
        Map<String, Integer> newMap = map.getNewMap();

        // Assert: the map is non‑null and initially empty
        assertNotNull("The map returned by getNewMap() should not be null", newMap);
        assertTrue("The map should be empty initially", newMap.isEmpty());

        // Put a value using a mixed‑case key
        newMap.put("FooBar", 42);

        // The map should now contain exactly one entry
        assertEquals("Map size should be 1 after one insertion", 1, newMap.size());

        // Retrieve the value using a different case – should be case‑insensitive
        Integer retrieved = newMap.get("foobar");
        assertNotNull("Retrieving with a different case should succeed", retrieved);
        assertEquals("The retrieved value should match the inserted value", Integer.valueOf(42), retrieved);

        // Also verify that the original key can still be used
        assertEquals("Original key should still return the same value", Integer.valueOf(42), newMap.get("FooBar"));
    }
}
