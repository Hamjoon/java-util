package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code remove(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_remove_11_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<String, Integer> getMap() {
            return delegate;
        }
    }

    @Test
    public void testRemove() {
        TestMap map = new TestMap();

        // put some entries
        assertNull(map.put("one", 1));
        assertNull(map.put("two", 2));

        // remove an existing key – should return the previous value
        Integer removed = map.remove("one");
        assertEquals(Integer.valueOf(1), removed);
        assertFalse("Key \"one\" should no longer be present", map.containsKey("one"));
        assertTrue("Map should still contain the other key", map.containsKey("two"));

        // remove another existing key
        removed = map.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        assertTrue("Map should be empty after removing all entries", map.isEmpty());

        // remove a non‑existent key – should return null
        assertNull("Removing a missing key must return null", map.remove("missing"));

        // remove a null key – AbstractConcurrentNullSafeMap is null‑safe, so it must return null
        assertNull("Removing a null key must return null (null‑safe behavior)", map.remove(null));
    }
}
