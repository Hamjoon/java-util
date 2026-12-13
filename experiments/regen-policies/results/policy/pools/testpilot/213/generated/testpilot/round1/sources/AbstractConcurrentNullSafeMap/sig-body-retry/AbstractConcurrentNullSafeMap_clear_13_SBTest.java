package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code clear()} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_clear_13_SBTest {

    /**
     * Verifies that {@code clear()} removes all entries from the map and that subsequent
     * operations behave as if the map were newly created.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testClear() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class requires a ConcurrentMap to be supplied to its constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>((ConcurrentMap) new ConcurrentHashMap<String, Integer>()) {
                    // No additional behaviour is required for this test.
                };

        // Populate the map with a few entries.
        assertTrue(map.isEmpty());
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify that the entries are present.
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsValue(3));

        // Clear the map.
        map.clear();

        // After clear the map must be empty and all look‑ups must return null / false.
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Size should be zero after clear()", 0, map.size());
        assertNull("Getting any key after clear should return null", map.get("one"));
        assertNull("Getting any key after clear should return null", map.get("two"));
        assertFalse("containsKey should be false after clear", map.containsKey("three"));
        assertFalse("containsValue should be false after clear", map.containsValue(2));

        // Re‑use the map after clear to ensure it still functions.
        map.put("four", 4);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(4), map.get("four"));
    }
}
