package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_9_SBTest {

    @Test
    public void testClear() {
        // 1. Populate a map, verify contents, then clear it.
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should contain two entries before clear", 2, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Clear the map.
        map.clear();

        // Verify that the map is now empty.
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size should be zero after clear", 0, map.size());
        assertNull("Getting a previous key should return null after clear", map.get("one"));
        assertNull("Getting another previous key should return null after clear", map.get("two"));

        // Verify that the map can be reused after clear.
        map.put("three", 3);
        assertEquals("Map should contain the newly added entry after clear", Integer.valueOf(3), map.get("three"));
        assertEquals("Size should be one after adding a new entry post‑clear", 1, map.size());

        // 2. Clear an already empty map – should remain empty and not throw.
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertTrue("New map should be empty", emptyMap.isEmpty());
        emptyMap.clear(); // should be a no‑op
        assertTrue("Empty map should still be empty after clear", emptyMap.isEmpty());
        assertEquals("Size of empty map should still be zero after clear", 0, emptyMap.size());
    }
}
