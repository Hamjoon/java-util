package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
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
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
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

        // Re‑populate the map, seal it, and verify that clear() throws an exception
        map.put("alpha", 10);
        map.put("beta", 20);
        map.seal(); // make the map immutable

        try {
            map.clear();
            fail("Expected IllegalStateException when calling clear() on a sealed map");
        } catch (IllegalStateException e) {
            // Expected path – the map is sealed and cannot be modified
            assertEquals("Map is sealed and cannot be modified.", e.getMessage());
        }

        // Ensure the sealed map still contains its entries
        assertEquals("Sealed map should still contain 2 entries", 2, map.size());
        assertTrue("Sealed map should still contain key 'alpha'", map.containsKey("alpha"));
        assertTrue("Sealed map should still contain key 'beta'", map.containsKey("beta"));
    }
}
