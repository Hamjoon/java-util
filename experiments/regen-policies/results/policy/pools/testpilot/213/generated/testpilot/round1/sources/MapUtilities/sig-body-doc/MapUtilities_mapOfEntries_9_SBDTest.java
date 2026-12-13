package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.AbstractMap;
import java.util.Iterator;

public class MapUtilities_mapOfEntries_9_SBDTest {

    @Test
    public void testMapOfEntries() {
        // ----- normal usage -------------------------------------------------
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("b", 2);
        Map.Entry<String, Integer> e3 = new AbstractMap.SimpleEntry<>("c", 3);

        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2, e3);

        // size and content
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // order preservation (LinkedHashMap semantics)
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("First key should be 'a'", "a", keyIter.next());
        assertEquals("Second key should be 'b'", "b", keyIter.next());
        assertEquals("Third key should be 'c'", "c", keyIter.next());

        // immutability – any mutating operation must fail
        try {
            map.put("d", 4);
            fail("Expected UnsupportedOperationException when modifying the returned map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // ----- null entry handling -------------------------------------------
        try {
            MapUtilities.mapOfEntries(e1, null);
            fail("Expected NullPointerException when a null entry is supplied");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
