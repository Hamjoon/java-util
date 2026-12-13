package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code remove(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_remove_11_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testRemove() {
        // Create a map and populate it with a normal key/value and a null key/value.
        TestMap<String, String> map = new TestMap<>();

        // Normal entry
        String normalKey = "key1";
        String normalValue = "value1";
        map.put(normalKey, normalValue);

        // Null key entry (the map is null‑safe, so this should be allowed)
        String nullKeyValue = "nullKeyValue";
        map.put(null, nullKeyValue);

        // ---- Remove normal key -------------------------------------------------
        // The remove method should return the previously associated value.
        String removedNormal = map.remove(normalKey);
        assertEquals("remove should return the previous value for a normal key", normalValue, removedNormal);
        // After removal the key must no longer be present.
        assertFalse("map should not contain the normal key after removal", map.containsKey(normalKey));
        // The size should have decreased by one.
        assertEquals("map size should be 1 after removing the normal key", 1, map.size());

        // ---- Remove null key ---------------------------------------------------
        // Removing a null key should also work and return the associated value.
        String removedNullKey = map.remove(null);
        assertEquals("remove should return the previous value for a null key", nullKeyValue, removedNullKey);
        // The map must no longer contain the null key.
        assertFalse("map should not contain the null key after removal", map.containsKey(null));
        // The map should now be empty.
        assertTrue("map should be empty after removing both entries", map.isEmpty());
    }
}
