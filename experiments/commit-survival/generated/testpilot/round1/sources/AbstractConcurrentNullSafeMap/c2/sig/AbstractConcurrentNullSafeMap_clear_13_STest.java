package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#clear()}.
 */
public class AbstractConcurrentNullSafeMap_clear_13_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        @Override
        protected java.util.concurrent.ConcurrentMap<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testClear() {
        // create map and verify it starts empty
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestMap<>();
        assertTrue("Map should be empty initially", map.isEmpty());

        // populate map
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should contain 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // clear the map and verify it is empty
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, map.size());
        assertNull("Getting a cleared key should return null", map.get("one"));
        assertNull("Getting a cleared key should return null", map.get("two"));

        // calling clear again on an already empty map must be safe
        map.clear();
        assertTrue("Map should remain empty after second clear()", map.isEmpty());
        assertEquals("Size should remain 0 after second clear()", 0, map.size());
    }
}
