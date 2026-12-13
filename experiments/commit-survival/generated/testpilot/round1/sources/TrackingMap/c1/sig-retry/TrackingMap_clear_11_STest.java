package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_clear_11_STest {

    @Test
    public void testClear() {
        // Create a TrackingMap and populate it with a few entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map contains the expected entries before clear
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertTrue("Map should contain key 'one' before clear", map.containsKey("one"));
        assertTrue("Map should contain key 'two' before clear", map.containsKey("two"));
        assertTrue("Map should contain key 'three' before clear", map.containsKey("three"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Clear the map
        map.clear();

        // After clear the map must be empty and all look‑ups must fail
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Map size should be zero after clear", 0, map.size());
        assertFalse("Map should not contain key 'one' after clear", map.containsKey("one"));
        assertFalse("Map should not contain key 'two' after clear", map.containsKey("two"));
        assertFalse("Map should not contain key 'three' after clear", map.containsKey("three"));
        assertNull("Getting a removed key should return null", map.get("one"));
        assertNull("Getting a removed key should return null", map.get("two"));
        assertNull("Getting a removed key should return null", map.get("three"));

        // Clearing an already empty map must not throw and must remain empty
        map.clear();
        assertTrue("Map should remain empty after clearing an empty map", map.isEmpty());
        assertEquals("Map size should still be zero", 0, map.size());
    }
}
