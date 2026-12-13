package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

public class MapUtilities_mapOf_12_STest {

    @Test
    public void testMapOf() {
        // Create a map with five distinct key/value pairs
        Map<String, Integer> map = MapUtilities.mapOf(
                "alpha", 1,
                "bravo", 2,
                "charlie", 3,
                "delta", 4,
                "echo", 5);

        // Verify the map contains exactly five entries
        assertEquals("Map should contain 5 entries", 5, map.size());

        // Verify each key maps to the expected value
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(Integer.valueOf(2), map.get("bravo"));
        assertEquals(Integer.valueOf(3), map.get("charlie"));
        assertEquals(Integer.valueOf(4), map.get("delta"));
        assertEquals(Integer.valueOf(5), map.get("echo"));

        // Verify the key set contains exactly the supplied keys (order‑independent)
        assertThat(map.keySet(),
                Matchers.containsInAnyOrder("alpha", "bravo", "charlie", "delta", "echo"));

        // Verify the values collection contains exactly the supplied values (order‑independent)
        assertThat(map.values(),
                Matchers.containsInAnyOrder(1, 2, 3, 4, 5));

        // Verify that a later duplicate key overwrites the earlier one (if the implementation allows it)
        Map<String, Integer> dupMap = MapUtilities.mapOf(
                "key", 10,
                "key", 20,
                "k2", 30,
                "k3", 40,
                "k4", 50);
        assertEquals("Duplicate key should retain the last supplied value", Integer.valueOf(20), dupMap.get("key"));
        assertEquals(4, dupMap.size()); // one key was duplicated, so total entries = 4
    }
}
