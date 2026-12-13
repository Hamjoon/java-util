package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@link AbstractConcurrentNullSafeMap#remove(Object)} implementation,
 * including handling of {@code null} keys.
 */
public class AbstractConcurrentNullSafeMap_remove_11_STest {

    /**
     * Provides a minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * for testing purposes. The underlying map is a {@link ConcurrentHashMap},
     * while the abstract class supplies the null‑key handling logic.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        @Override
        protected java.util.concurrent.ConcurrentMap<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract map
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();

        // Populate the map with a normal key and a null key
        map.put("one", 1);
        map.put(null, 2);

        // Remove an existing non‑null key and verify the returned value
        Integer removed = map.remove("one");
        assertEquals(Integer.valueOf(1), removed);
        // The key should no longer be present
        assertFalse(map.containsKey("one"));

        // Removing a key that is not present should return null
        assertNull(map.remove("missing"));

        // Remove the null key and verify the returned value
        Integer nullKeyRemoved = map.remove(null);
        assertEquals(Integer.valueOf(2), nullKeyRemoved);
        // After removal the null key must be absent
        assertFalse(map.containsKey(null));
    }
}
