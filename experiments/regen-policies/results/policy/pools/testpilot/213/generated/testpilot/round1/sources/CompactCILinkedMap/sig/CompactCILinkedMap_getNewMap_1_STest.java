package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCILinkedMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactCILinkedMap_getNewMap_1_STest {

    /**
     * Simple concrete subclass that makes the protected {@code getNewMap()} method visible.
     */
    private static class ExposedMap<K, V> extends CompactCILinkedMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create a map with a few entries.
        ExposedMap<String, Integer> map = new ExposedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Act: obtain a fresh map via the protected method.
        Map<String, Integer> fresh = map.exposeGetNewMap();

        // Assert: the returned map is not null and is empty.
        assertNotNull("getNewMap() should never return null", fresh);
        assertTrue("The new map must be empty", fresh.isEmpty());

        // Assert: the returned map is a distinct instance (different identity) from the original map.
        assertNotSame("The new map must be a different instance", map, fresh);

        // Assert: modifications to the fresh map do not affect the original map.
        fresh.put("newKey", 99);
        assertEquals("Original map size should remain unchanged after mutating the fresh map",
                3, map.size());
        assertFalse("Original map must not contain the key added to the fresh map",
                map.containsKey("newKey"));
        assertEquals("Fresh map should contain exactly one entry after the put",
                1, fresh.size());
        assertTrue("Fresh map must contain the key we just added",
                fresh.containsKey("newKey"));
        assertEquals("Value associated with the new key must be correct",
                Integer.valueOf(99), fresh.get("newKey"));
    }
}
