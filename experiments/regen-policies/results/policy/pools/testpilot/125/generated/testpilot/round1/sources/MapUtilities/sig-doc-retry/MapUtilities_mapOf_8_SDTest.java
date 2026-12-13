package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapUtilities_mapOf_8_SDTest {

    @Test
    public void testMapOf() {
        // ----- normal usage -----
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3);
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // ----- immutability -----
        try {
            map.put("d", 4);
            fail("Expected UnsupportedOperationException when modifying the immutable map");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- odd number of arguments -----
        try {
            MapUtilities.mapOf("x", 10, "y");
            fail("Expected IllegalArgumentException for odd number of arguments");
        } catch (IllegalArgumentException ignored) {
        }

        // ----- more than 10 entries (i.e., >20 arguments) -----
        Object[] many = new Object[22]; // 11 key/value pairs
        for (int i = 0; i < 11; i++) {
            many[2 * i] = "k" + i;
            many[2 * i + 1] = i;
        }
        try {
            MapUtilities.mapOf(many);
            fail("Expected IllegalArgumentException when exceeding 10 entries");
        } catch (IllegalArgumentException ignored) {
        }

        // ----- null key -----
        try {
            MapUtilities.mapOf(null, 1);
            fail("Expected IllegalArgumentException for null key");
        } catch (IllegalArgumentException ignored) {
        }

        // ----- null value -----
        try {
            MapUtilities.mapOf("z", null);
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
