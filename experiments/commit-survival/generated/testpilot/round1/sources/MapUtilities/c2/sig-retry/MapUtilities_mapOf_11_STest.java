package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link MapUtilities#mapOf(Object, Object, Object, Object, Object, Object, Object, Object)}.
 */
public class MapUtilities_mapOf_11_STest {

    @Test
    public void testMapOf() {
        // ---- Normal usage: four distinct keys ----
        Map<String, Integer> map = MapUtilities.mapOf(
                "a", 1,
                "b", 2,
                "c", 3,
                "d", 4);

        // size and content
        assertEquals("Map should contain four entries", 4, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
        assertEquals(Integer.valueOf(4), map.get("d"));

        // insertion order of keys (LinkedHashMap semantics)
        List<String> keyOrder = new ArrayList<>(map.keySet());
        assertThat("Key order should follow insertion order", keyOrder,
                Matchers.contains("a", "b", "c", "d"));

        // ---- Verify immutability (MapUtilities.mapOf returns an unmodifiable map) ----
        try {
            map.put("e", 5);
            fail("Expected UnsupportedOperationException when attempting to modify the map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // ---- Edge case: duplicate keys – later value wins ----
        Map<String, Integer> dupMap = MapUtilities.mapOf(
                "x", 10,
                "y", 20,
                "x", 30,   // duplicate key, should overwrite previous value
                "z", 40);

        // duplicate key should be collapsed, size = 3
        assertEquals("Map should contain three distinct keys after duplicate", 3, dupMap.size());
        // value for "x" should be the last one supplied (30)
        assertEquals(Integer.valueOf(30), dupMap.get("x"));
        assertEquals(Integer.valueOf(20), dupMap.get("y"));
        assertEquals(Integer.valueOf(40), dupMap.get("z"));
    }
}
