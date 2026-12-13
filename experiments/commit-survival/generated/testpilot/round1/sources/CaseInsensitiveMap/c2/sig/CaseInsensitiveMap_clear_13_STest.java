package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_clear_13_STest {

    @Test
    public void testClear() {
        // Arrange: create a map and populate it with a few entries using mixed case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Pre‑condition checks: size and case‑insensitive look‑ups work
        assertEquals(3, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("Two"));
        assertTrue(map.containsKey("THREE"));
        assertEquals(Integer.valueOf(1), map.get("ONE"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("ThReE"));

        // Act: clear the map
        map.clear();

        // Post‑condition checks: map is empty and look‑ups fail
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey("one"));
        assertFalse(map.containsKey("TWO"));
        assertFalse(map.containsKey("three"));
        assertNull(map.get("ONE"));

        // Clearing an already empty map should be a no‑op and not throw
        map.clear();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());

        // The map should still behave correctly after being cleared
        map.put("Four", 4);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("four"));
        assertEquals(Integer.valueOf(4), map.get("FOUR"));
    }
}
