package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for the protected {@code getNewMap()} method of {@link CompactMap}.
 */
public class CompactMap_getNewMap_22_SDTest {

    /**
     * Subclass that makes the protected {@code getNewMap()} method visible for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        TestCompactMap(int compactSize) {
            super(compactSize);
        }

        /**
         * Exposes the protected {@code getNewMap()} method.
         */
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create a CompactMap with a small compact size so that it will switch to a new map
        TestCompactMap<String, Integer> map = new TestCompactMap<>(2);

        // Act: obtain a fresh map via the protected method
        Map<String, Integer> newMap = map.exposeGetNewMap();

        // Assert: the returned map must be non‑null and empty
        assertNotNull("getNewMap() should not return null", newMap);
        assertTrue("The map returned by getNewMap() should be empty", newMap.isEmpty());

        // Assert: each call should return a distinct instance
        Map<String, Integer> anotherMap = map.exposeGetNewMap();
        assertNotSame("Each call to getNewMap() should return a new instance", newMap, anotherMap);

        // Assert: modifications to the returned map must not affect the original CompactMap
        newMap.put("key", 42);
        assertEquals("Original CompactMap should still be empty after mutating the new map",
                     0, map.size());
        assertFalse("The new map should contain the inserted entry", newMap.isEmpty());
        assertEquals(Integer.valueOf(42), newMap.get("key"));
    }
}
