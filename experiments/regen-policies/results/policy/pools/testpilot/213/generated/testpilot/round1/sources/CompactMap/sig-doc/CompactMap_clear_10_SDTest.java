package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_10_SDTest {

    @Test
    public void testClear() {
        // Arrange: create a map with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks
        assertEquals("Map should contain 3 entries before clear", 3, map.size());
        assertTrue("Map should contain key 'one'", map.containsKey("one"));
        assertTrue("Map should contain key 'two'", map.containsKey("two"));
        assertTrue("Map should contain key 'three'", map.containsKey("three"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and behaves as a fresh instance
        assertEquals("Map should be empty after clear", 0, map.size());
        assertTrue("Map should report empty after clear", map.isEmpty());
        assertNull("Getting any key after clear should return null", map.get("one"));
        assertNull("Getting any key after clear should return null", map.get("two"));
        assertNull("Getting any key after clear should return null", map.get("three"));

        // Act again: reuse the map after clear
        map.put("four", 4);
        map.put("five", 5);

        // Assert: map works normally after being cleared
        assertEquals("Map should contain 2 entries after re‑adding", 2, map.size());
        assertTrue("Map should contain key 'four' after re‑adding", map.containsKey("four"));
        assertTrue("Map should contain key 'five' after re‑adding", map.containsKey("five"));
        assertEquals(Integer.valueOf(4), map.get("four"));
        assertEquals(Integer.valueOf(5), map.get("five"));
    }
}
