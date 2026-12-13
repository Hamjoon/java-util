package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_10_SBDTest {

    @Test
    public void testClear() {
        // Arrange: create a map and populate it with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Pre‑condition checks
        assertEquals("Map should contain two entries before clear", 2, map.size());
        assertTrue("Map should contain key 'one' before clear", map.containsKey("one"));
        assertTrue("Map should contain key 'two' before clear", map.containsKey("two"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and behaves as a fresh instance
        assertEquals("Map should be empty after clear", 0, map.size());
        assertFalse("Map should not contain key 'one' after clear", map.containsKey("one"));
        assertFalse("Map should not contain key 'two' after clear", map.containsKey("two"));
        assertNull("Getting any key should return null after clear", map.get("one"));
        assertNull("Getting any key should return null after clear", map.get("two"));

        // Additional check: map can be reused after clear
        map.put("three", 3);
        assertEquals("Map should contain one entry after re‑adding", 1, map.size());
        assertTrue("Map should contain newly added key 'three'", map.containsKey("three"));
        assertEquals(Integer.valueOf(3), map.get("three"));
    }
}
