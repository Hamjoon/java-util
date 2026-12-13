package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Iterator;

public class MapUtilities_mapOf_13_SBTest {

    @Test
    public void testMapOf() {
        // -----------------------------------------------------------------
        // 1. Normal usage – six distinct key/value pairs, order preserved
        // -----------------------------------------------------------------
        Map<String, Integer> map = MapUtilities.mapOf(
                "a", 1,
                "b", 2,
                "c", 3,
                "d", 4,
                "e", 5,
                "f", 6);

        assertEquals("Map should contain six entries", 6, map.size());

        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("a", keyIter.next());
        assertEquals("b", keyIter.next());
        assertEquals("c", keyIter.next());
        assertEquals("d", keyIter.next());
        assertEquals("e", keyIter.next());
        assertEquals("f", keyIter.next());

        // -----------------------------------------------------------------
        // 2. The returned map must be unmodifiable
        // -----------------------------------------------------------------
        try {
            map.put("g", 7);
            fail("Expected UnsupportedOperationException when modifying the map");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // -----------------------------------------------------------------
        // 3. Duplicate keys – later value overwrites earlier one
        // -----------------------------------------------------------------
        Map<String, Integer> dupKeyMap = MapUtilities.mapOf(
                "x", 1,
                "y", 2,
                "x", 3,   // duplicate key – should replace the first entry
                "z", 4,
                "w", 5,
                "v", 6);

        // Because the duplicate key "x" replaces the earlier entry, the map
        // ends up with 5 distinct keys, not 6.
        assertEquals("Map should contain five entries after duplicate key", 5, dupKeyMap.size());
        assertEquals("Later value should win for duplicate key", Integer.valueOf(3), dupKeyMap.get("x"));

        // -----------------------------------------------------------------
        // 4. Null keys and null values are allowed
        // -----------------------------------------------------------------
        Map<String, Object> nullMap = MapUtilities.mapOf(
                null, "nullKey",
                "k", null,
                "c", 3,
                "d", 4,
                "e", 5,
                "f", 6);

        assertEquals("Map should contain six entries even with nulls", 6, nullMap.size());
        assertEquals("nullKey", nullMap.get(null));
        assertNull(nullMap.get("k"));

        // Verify that the null‑containing map is also unmodifiable
        try {
            nullMap.remove(null);
            fail("Expected UnsupportedOperationException when modifying a map containing nulls");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
