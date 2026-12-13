package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#clear()}.
 */
public class SealableNavigableMap_clear_39_STest {

    @Test
    public void testClear() {
        // Create a SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify that the map contains the expected entries
        assertEquals("Map should contain 3 entries before clear", 3, map.size());
        assertTrue("Map should contain key 'one'", map.containsKey("one"));
        assertTrue("Map should contain key 'two'", map.containsKey("two"));
        assertTrue("Map should contain key 'three'", map.containsKey("three"));

        // Clear the map and verify it is empty
        map.clear();
        assertEquals("Map should be empty after clear", 0, map.size());
        assertTrue("Map should not contain any keys after clear", map.isEmpty());

        // Re‑populate the map to ensure it can be used again after clear
        map.put("alpha", 10);
        map.put("beta", 20);
        assertEquals("Map should contain 2 entries after re‑population", 2, map.size());
        assertTrue("Map should contain key 'alpha'", map.containsKey("alpha"));
        assertTrue("Map should contain key 'beta'", map.containsKey("beta"));
    }
}
