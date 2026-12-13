package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_clear_13_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);
        map.put("ONE", 10); // should replace the previous "One" entry (case‑insensitive)

        // Verify the map is populated as expected before clear
        assertEquals("Map should contain 3 distinct keys (case‑insensitive)", 3, map.size());
        assertEquals(Integer.valueOf(10), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("THREE"));
        assertTrue(map.containsKey("ONE"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("Three"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and behaves correctly after clear
        assertEquals("Map should be empty after clear()", 0, map.size());
        assertNull("Getting any key after clear should return null", map.get("one"));
        assertNull("Getting any key after clear should return null", map.get("TWO"));
        assertFalse("containsKey should be false for any key after clear", map.containsKey("three"));
        assertFalse("containsKey should be false for a key never added", map.containsKey("four"));

        // Act again: clear an already empty map (should be a no‑op, no exception)
        map.clear();

        // Assert: still empty
        assertEquals("Map should remain empty after second clear()", 0, map.size());
    }
}
