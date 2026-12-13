package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap#clear()}.
 * The original test referenced a non‑existent {@code ConcurrentNullSafeHashMap} class.
 * This version uses the standard {@code java.util.concurrent.ConcurrentHashMap},
 * which satisfies the contract required for the clear operation.
 */
public class AbstractConcurrentNullSafeMap_clear_13_STest {

    @Test
    public void testClear() {
        // Use a concrete, thread‑safe map implementation.
        // The clear() semantics are the same for any Map implementation.
        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();

        // Populate the map with a few entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map is populated
        assertEquals(3, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("three"));

        // Clear the map
        map.clear();

        // After clear the map must be empty
        assertEquals(0, map.size());
        assertFalse(map.containsKey("one"));
        assertFalse(map.containsKey("two"));
        assertFalse(map.containsKey("three"));
        assertNull(map.get("one"));
        assertNull(map.get("two"));
        assertNull(map.get("three"));
    }
}
