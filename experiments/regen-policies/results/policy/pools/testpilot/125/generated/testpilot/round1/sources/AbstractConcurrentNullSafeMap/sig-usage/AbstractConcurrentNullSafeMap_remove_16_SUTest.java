package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#remove(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_remove_16_SUTest {

    /**
     * Simple concrete implementation of the abstract class that uses a
     * {@link ConcurrentHashMap} as the backing store.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        @Override
        protected java.util.concurrent.ConcurrentMap<String, Integer> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testRemove() {
        SimpleMap map = new SimpleMap();

        // Removing a non‑existent entry should return false
        assertFalse("remove on empty map must return false", map.remove("key", 1));

        // Normal put‑remove cycle
        map.put("key", 1);
        assertTrue("remove with matching value must succeed", map.remove("key", 1));
        assertFalse("key must no longer be present after successful remove", map.containsKey("key"));

        // Put another entry and try to remove with a mismatching value
        map.put("other", 2);
        assertFalse("remove with non‑matching value must fail", map.remove("other", 99));
        assertTrue("entry must still be present after failed conditional remove", map.containsKey("other"));

        // Remove with the correct value now
        assertTrue("remove with correct value must succeed", map.remove("other", 2));
        assertTrue("map should be empty after removing all entries", map.isEmpty());

        // Null handling – the implementation is null‑safe, so it should simply return false
        // rather than throwing NPE.
        assertFalse("remove with null key should return false", map.remove(null, 1));
        assertFalse("remove with null value should return false", map.remove("any", null));
    }
}
