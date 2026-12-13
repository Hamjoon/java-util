package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;

/**
 * Tests the {@code remove(Object)} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_remove_11_STest {

    @Test
    public void testRemove() {
        // Concrete implementation of AbstractConcurrentNullSafeMap
        ConcurrentNullSafeHashMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Populate the map with two entries
        map.put("first", 1);
        map.put("second", 2);

        // 1. Removing an existing key should return the associated value
        Integer removed = map.remove("first");
        assertEquals(Integer.valueOf(1), removed);
        assertFalse("Key \"first\" should no longer be present", map.containsKey("first"));

        // 2. Removing a non‑existent key should return null
        assertNull("Removing a missing key must return null", map.remove("missing"));

        // 3. Removing a null key must be null‑safe – it should return null and not throw
        assertNull("Removing a null key must return null", map.remove(null));
    }
}
