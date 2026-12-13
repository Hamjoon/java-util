package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class MapUtilities_mapOf_13_SBTest {

    @Test
    public void testMapOf() {
        // --------------------------------------------------------------------
        // 1. Normal usage – six distinct key/value pairs
        // --------------------------------------------------------------------
        Map<String, Integer> map = MapUtilities.mapOf(
                "a", 1,
                "b", 2,
                "c", 3,
                "d", 4,
                "e", 5,
                "f", 6);

        // size must be six
        assertEquals(6, map.size());

        // insertion order must be preserved (LinkedHashMap semantics)
        List<String> expectedKeys = Arrays.asList("a", "b", "c", "d", "e", "f");
        assertThat(new ArrayList<>(map.keySet()), Matchers.contains(expectedKeys.toArray()));

        // values must match the supplied ones
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(6), map.get("f"));

        // the map returned by mapOf is unmodifiable
        try {
            map.put("g", 7);
            fail("Expected UnsupportedOperationException when attempting to modify the map");
        } catch (UnsupportedOperationException ignored) {
            // expected – map is immutable
        }

        // --------------------------------------------------------------------
        // 2. Duplicate key – later value should overwrite earlier one,
        //    order of the key should stay at its first insertion point
        // --------------------------------------------------------------------
        Map<String, Integer> dupMap = MapUtilities.mapOf(
                "x", 10,
                "y", 20,
                "x", 30,   // duplicate key – should replace the previous value
                "z", 40,
                "w", 50,
                "v", 60);

        // because "x" appears twice, the resulting map has five entries
        assertEquals(5, dupMap.size());

        // the value associated with "x" must be the later one (30)
        assertEquals(Integer.valueOf(30), dupMap.get("x"));

        // order must reflect the first position of each distinct key
        List<String> expectedDupOrder = Arrays.asList("x", "y", "z", "w", "v");
        assertThat(new ArrayList<>(dupMap.keySet()), Matchers.contains(expectedDupOrder.toArray()));
    }
}
