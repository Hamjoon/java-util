package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MapUtilities_mapOf_12_STest {

    @Test
    public void testMapOf() {
        // Basic usage – five distinct key/value pairs
        java.util.Map<String, Integer> map = MapUtilities.mapOf(
                "a", 1,
                "b", 2,
                "c", 3,
                "d", 4,
                "e", 5);

        // Verify size and contents
        assertEquals("Map should contain 5 entries", 5, map.size());
        assertThat(map.keySet(), Matchers.contains("a", "b", "c", "d", "e"));
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
        assertEquals(Integer.valueOf(4), map.get("d"));
        assertEquals(Integer.valueOf(5), map.get("e"));

        // Duplicate keys – later values should overwrite earlier ones
        java.util.Map<String, Integer> dupMap = MapUtilities.mapOf(
                "x", 10,
                "y", 20,
                "x", 30,   // duplicate key "x"
                "z", 40,
                "y", 50);  // duplicate key "y"

        // Expected: x->30, y->50, z->40 (3 distinct keys)
        assertEquals("Map should contain 3 entries after duplicates are collapsed", 3, dupMap.size());
        assertEquals(Integer.valueOf(30), dupMap.get("x"));
        assertEquals(Integer.valueOf(50), dupMap.get("y"));
        assertEquals(Integer.valueOf(40), dupMap.get("z"));
        // Ensure no stray keys are present
        assertFalse("Map should not contain key 'a'", dupMap.containsKey("a"));
    }
}
