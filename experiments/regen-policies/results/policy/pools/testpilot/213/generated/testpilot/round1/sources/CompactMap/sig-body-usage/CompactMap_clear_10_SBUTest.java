package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_10_SBUTest {

    @Test
    public void testClear() {
        // Arrange: create a CompactMap and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks
        assertEquals("Map should contain 3 entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and behaves like a fresh instance
        assertEquals("Map size must be 0 after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertNull("Getting any key after clear should return null", map.get("one"));
        assertNull("Getting any key after clear should return null", map.get("two"));
        assertNull("Getting any key after clear should return null", map.get("three"));

        // Additional check: map can be reused after clear
        map.put("four", 4);
        assertEquals("Map should contain the newly added entry after clear", 1, map.size());
        assertEquals(Integer.valueOf(4), map.get("four"));
    }
}
