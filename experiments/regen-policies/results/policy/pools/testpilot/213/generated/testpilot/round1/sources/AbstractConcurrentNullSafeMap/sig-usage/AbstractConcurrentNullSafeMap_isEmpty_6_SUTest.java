package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code isEmpty()} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_SUTest {

    /**
     * Verifies that {@code isEmpty()} correctly reflects the state of the underlying
     * delegate map – it should be {@code true} for a newly‑created map, {@code false}
     * after a non‑null entry is added, and {@code true} again after the map is cleared.
     */
    @Test
    public void testIsEmpty() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
            private final ConcurrentMap<String, String> delegate = new ConcurrentHashMap<>();

            @Override
            protected ConcurrentMap<String, String> getDelegate() {
                return delegate;
            }
        };

        // 1. Fresh map must be empty.
        assertTrue("New map should be empty", map.isEmpty());

        // 2. After adding a non‑null entry, map must report not empty.
        map.put("key", "value");
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // 3. Removing the entry (or clearing) must bring the map back to empty state.
        map.clear();
        assertTrue("Map after clear() should be empty again", map.isEmpty());

        // 4. Adding a null key/value should not affect emptiness (null‑safe behavior).
        //    The abstract implementation is expected to ignore nulls.
        map.put(null, null);
        assertTrue("Map should still be empty after attempting to add null key/value", map.isEmpty());
    }
}
