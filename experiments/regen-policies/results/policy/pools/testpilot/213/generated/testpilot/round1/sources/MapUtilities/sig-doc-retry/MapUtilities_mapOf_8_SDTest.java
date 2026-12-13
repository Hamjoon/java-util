package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapUtilities_mapOf_8_SDTest {

    @Test
    public void testMapOf() {
        // ----- Normal usage -----
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3);
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // ----- Immutability -----
        try {
            map.put("d", 4);
            fail("Expected UnsupportedOperationException when modifying the immutable map");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // ----- Odd number of arguments -----
        try {
            MapUtilities.mapOf("x", 1, "y");
            fail("Expected IllegalArgumentException for odd number of arguments");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // ----- More than 10 entries (i.e., 11 pairs) -----
        Object[] elevenPairs = new Object[22];
        for (int i = 0; i < 11; i++) {
            elevenPairs[2 * i] = "k" + i;      // key
            elevenPairs[2 * i + 1] = i;        // value
        }
        try {
            MapUtilities.mapOf(elevenPairs);
            fail("Expected IllegalArgumentException for more than 10 entries");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // ----- Null key -----
        try {
            MapUtilities.mapOf(null, 1);
            fail("Expected IllegalArgumentException for null key");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // ----- Null value -----
        try {
            MapUtilities.mapOf("key", null);
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
