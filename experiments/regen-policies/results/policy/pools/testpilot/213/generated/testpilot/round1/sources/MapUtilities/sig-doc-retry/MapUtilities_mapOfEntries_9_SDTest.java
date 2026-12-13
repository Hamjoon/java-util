package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.AbstractMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapOfEntries(java.util.Map.Entry[])}.
 */
public class MapUtilities_mapOfEntries_9_SDTest {

    @Test
    public void testMapOfEntries() {
        // ----- normal usage -------------------------------------------------
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("one", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("two", 2);
        Map.Entry<String, Integer> e3 = new AbstractMap.SimpleEntry<>("three", 3);

        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2, e3);

        // map contains all entries
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));
        assertThat(map.keySet(), Matchers.containsInAnyOrder("one", "two", "three"));
        assertThat(map.values(), Matchers.containsInAnyOrder(1, 2, 3));

        // map is immutable – any mutating operation must throw
        try {
            map.put("four", 4);
            fail("Expected UnsupportedOperationException when modifying the immutable map");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- null entry ---------------------------------------------------
        try {
            MapUtilities.mapOfEntries((Map.Entry<String, Integer>) null);
            fail("Expected NullPointerException for null entry");
        } catch (NullPointerException ignored) {
        }

        // ----- entry with null key -------------------------------------------
        Map.Entry<String, Integer> nullKey = new AbstractMap.SimpleEntry<>(null, 10);
        Map<String, Integer> mapWithNullKey = MapUtilities.mapOfEntries(nullKey);
        assertEquals(1, mapWithNullKey.size());
        assertTrue(mapWithNullKey.containsKey(null));
        assertEquals(Integer.valueOf(10), mapWithNullKey.get(null));

        // ----- entry with null value -----------------------------------------
        Map.Entry<String, Integer> nullValue = new AbstractMap.SimpleEntry<>("key", null);
        Map<String, Integer> mapWithNullValue = MapUtilities.mapOfEntries(nullValue);
        assertEquals(1, mapWithNullValue.size());
        assertTrue(mapWithNullValue.containsKey("key"));
        assertNull(mapWithNullValue.get("key"));
    }
}
