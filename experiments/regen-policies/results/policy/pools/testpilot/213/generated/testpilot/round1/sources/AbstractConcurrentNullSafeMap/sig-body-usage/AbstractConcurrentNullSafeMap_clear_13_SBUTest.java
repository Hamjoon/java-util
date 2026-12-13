package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@link AbstractConcurrentNullSafeMap#clear()} implementation.
 */
public class AbstractConcurrentNullSafeMap_clear_13_SBUTest {

    /**
     * Verifies that {@code clear()} removes all entries from the map,
     * that the map reports being empty afterwards, and that it can be
     * reused after being cleared.
     */
    @Test
    public void testClear() {
        // Create a concrete instance of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            @Override
            protected java.util.concurrent.ConcurrentMap<String, Integer> newMap() {
                // Use a standard ConcurrentHashMap as the backing store.
                return new ConcurrentHashMap<>();
            }
        };

        // Populate the map with a few entries.
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks.
        assertEquals("Map should contain three entries before clear()", 3, map.size());
        assertTrue("Map should contain key 'one' before clear()", map.containsKey("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Invoke the method under test.
        map.clear();

        // Post‑condition checks.
        assertEquals("Map should be empty after clear()", 0, map.size());
        assertTrue("Map should report empty after clear()", map.isEmpty());
        assertNull("Getting any key after clear() should return null", map.get("one"));
        assertFalse("Map should not contain any previous keys after clear()", map.containsKey("two"));

        // Verify that the map can be used again after being cleared.
        map.put("four", 4);
        assertEquals("Map should contain one entry after re‑adding", 1, map.size());
        assertEquals(Integer.valueOf(4), map.get("four"));
    }
}
