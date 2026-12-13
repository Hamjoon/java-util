package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#size()}.
 */
public class SealableNavigableMap_size_7_STest {

    @Test
    public void testSize() {
        // Create an empty SealableNavigableMap backed by a TreeMap and verify initial size
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(new TreeMap<>());
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments
        map.put("one", 1);
        assertEquals("Size should be 1 after one put", 1, map.size());

        // Add multiple entries via putAll and verify cumulative size
        map.putAll(Map.of("two", 2, "three", 3, "four", 4));
        assertEquals("Size should be 4 after adding three more entries", 4, map.size());

        // Seal the map – after sealing the size must stay the same
        map.seal();
        assertEquals("Size must remain unchanged after sealing", 4, map.size());

        // Attempt to modify the sealed map; it should throw IllegalStateException
        try {
            map.put("five", 5);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException ignored) {
            // Expected exception
        }

        // Verify that size is still unchanged after the failed mutation attempt
        assertEquals("Size must stay unchanged after failed put on sealed map", 4, map.size());

        // Attempt to remove an entry from the sealed map; it should also throw IllegalStateException
        try {
            map.remove("one");
            fail("Expected IllegalStateException when removing from a sealed map");
        } catch (IllegalStateException ignored) {
            // Expected exception
        }

        // Final size check
        assertEquals("Final size should still be 4", 4, map.size());
    }
}
