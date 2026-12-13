package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.AbstractMap;
import java.util.Iterator;

public class MapUtilities_mapOfEntries_9_SBTest {

    @Test
    public void testMapOfEntries() {
        // Normal usage with two entries
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("b", 2);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);

        // Verify size and contents
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));

        // Verify iteration order (LinkedHashMap preserves insertion order)
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("a", keyIter.next());
        assertEquals("b", keyIter.next());

        // Verify the map is unmodifiable
        try {
            map.put("c", 3);
            fail("Expected UnsupportedOperationException for modifying the returned map");
        } catch (UnsupportedOperationException ignored) {
        }

        // Empty var‑args should yield an empty, unmodifiable map
        Map<String, Integer> empty = MapUtilities.mapOfEntries();
        assertTrue(empty.isEmpty());
        try {
            empty.put("x", 0);
            fail("Expected UnsupportedOperationException for modifying the empty map");
        } catch (UnsupportedOperationException ignored) {
        }

        // Null entry in the var‑args should cause a NullPointerException
        try {
            MapUtilities.mapOfEntries(e1, null);
            fail("Expected NullPointerException when a null entry is supplied");
        } catch (NullPointerException ignored) {
        }
    }
}
