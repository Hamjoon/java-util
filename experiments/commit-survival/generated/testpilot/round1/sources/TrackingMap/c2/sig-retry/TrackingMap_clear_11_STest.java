package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests the {@code clear()} method of {@link TrackingMap}.
 */
public class TrackingMap_clear_11_STest {

    @Test
    public void testClear() {
        // Create a TrackingMap and populate it with a few entries.
        // TrackingMap does not have a no‑arg constructor; it requires a backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map contains the expected entries
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertTrue("Map should contain key 'one'", map.containsKey("one"));
        assertTrue("Map should contain key 'two'", map.containsKey("two"));
        assertTrue("Map should contain key 'three'", map.containsKey("three"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Clear the map
        map.clear();

        // After clear the map must be empty
        assertEquals("Map should be empty after clear", 0, map.size());
        assertTrue("Map should report isEmpty() after clear", map.isEmpty());

        // All previously stored keys must now be absent
        assertFalse("Key 'one' must be absent after clear", map.containsKey("one"));
        assertFalse("Key 'two' must be absent after clear", map.containsKey("two"));
        assertFalse("Key 'three' must be absent after clear", map.containsKey("three"));
        assertNull("Value for 'one' must be null after clear", map.get("one"));
        assertNull("Value for 'two' must be null after clear", map.get("two"));
        assertNull("Value for 'three' must be null after clear", map.get("three"));

        // Adding a new entry after clear should work normally
        map.put("four", 4);
        assertEquals("Map should contain one entry after adding post‑clear", 1, map.size());
        assertTrue("Map should contain key 'four' after adding post‑clear", map.containsKey("four"));
        assertEquals(Integer.valueOf(4), map.get("four"));
    }
}
