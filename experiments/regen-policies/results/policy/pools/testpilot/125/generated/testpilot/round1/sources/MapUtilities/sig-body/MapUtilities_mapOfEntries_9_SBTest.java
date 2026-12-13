package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.AbstractMap;
import java.util.Collections;

public class MapUtilities_mapOfEntries_9_SBTest {

    @Test
    public void testMapOfEntries() {
        // ----- normal usage -----
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("b", 2);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);

        // verify size and order (LinkedHashMap preserves insertion order)
        assertEquals(2, map.size());
        assertThat(map.keySet(), Matchers.contains("a", "b"));
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));

        // verify immutability
        try {
            map.put("c", 3);
            fail("Expected UnsupportedOperationException for mutating the returned map");
        } catch (UnsupportedOperationException ignored) { }

        // ----- empty varargs -----
        Map<String, Integer> emptyMap = MapUtilities.mapOfEntries();
        assertTrue(emptyMap.isEmpty());
        try {
            emptyMap.put("x", 9);
            fail("Expected UnsupportedOperationException for empty map mutation");
        } catch (UnsupportedOperationException ignored) { }

        // ----- null varargs (null array) -----
        @SuppressWarnings("unchecked")
        Map<String, Integer> nullArrayMap = MapUtilities.mapOfEntries((Map.Entry<String, Integer>[]) null);
        assertTrue(nullArrayMap.isEmpty());
        try {
            nullArrayMap.clear();
            fail("Expected UnsupportedOperationException for null‑array map mutation");
        } catch (UnsupportedOperationException ignored) { }

        // ----- null entry inside varargs -----
        try {
            MapUtilities.mapOfEntries(e1, null);
            fail("Expected NullPointerException when a null entry is supplied");
        } catch (NullPointerException ex) {
            assertEquals("Entries must not be null.", ex.getMessage());
        }
    }
}
