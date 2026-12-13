package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapUtilities_mapOf_12_SBTest {

    @Test
    public void testMapOf() {
        // Create a map with five distinct key/value pairs
        Map<String, Integer> map = MapUtilities.mapOf(
                "a", 1,
                "b", 2,
                "c", 3,
                "d", 4,
                "e", 5);

        // Verify the map contains exactly five entries
        assertEquals("Map should contain 5 entries", 5, map.size());

        // Verify each key maps to the expected value
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
        assertEquals(Integer.valueOf(4), map.get("d"));
        assertEquals(Integer.valueOf(5), map.get("e"));

        // Verify iteration order (LinkedHashMap preserves insertion order)
        assertArrayEquals(
                new String[]{"a", "b", "c", "d", "e"},
                map.keySet().toArray()
        );

        // Verify the map is unmodifiable – attempts to modify should throw
        try {
            map.put("f", 6);
            fail("Expected UnsupportedOperationException when adding to unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.remove("a");
            fail("Expected UnsupportedOperationException when removing from unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
