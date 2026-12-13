package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class CompactMap_entrySet_15_SBTest {

    @Test
    public void testEntrySet() {
        // ----- Setup -----
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // ----- Basic size & iterator -----
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals(3, entrySet.size());

        // verify iterator yields all entries
        boolean aSeen = false, bSeen = false, cSeen = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("a".equals(e.getKey())) aSeen = true;
            if ("b".equals(e.getKey())) bSeen = true;
            if ("c".equals(e.getKey())) cSeen = true;
        }
        assertTrue(aSeen && bSeen && cSeen);

        // ----- contains -----
        Map.Entry<String, Integer> entryA = new AbstractMap.SimpleEntry<>("a", 1);
        assertTrue(entrySet.contains(entryA));

        // same key, different value -> should be false
        Map.Entry<String, Integer> entryADiff = new AbstractMap.SimpleEntry<>("a", 99);
        assertFalse(entrySet.contains(entryADiff));

        // non‑existent key
        Map.Entry<String, Integer> entryX = new AbstractMap.SimpleEntry<>("x", 1);
        assertFalse(entrySet.contains(entryX));

        // ----- remove -----
        assertTrue(entrySet.remove(entryA));               // remove existing entry
        assertFalse(map.containsKey("a"));                // map reflects removal
        assertEquals(2, entrySet.size());

        // removing a non‑present entry should return false and not change size
        assertFalse(entrySet.remove(entryA));
        assertEquals(2, entrySet.size());

        // ----- clear -----
        entrySet.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, entrySet.size());

        // ----- removeAll -----
        map.put("d", 4);
        map.put("e", 5);
        map.put("f", 6);
        entrySet = map.entrySet(); // refresh after clear
        Collection<Map.Entry<String, Integer>> toRemove = java.util.Arrays.asList(
                new AbstractMap.SimpleEntry<>("d", 4),
                new AbstractMap.SimpleEntry<>("e", 5)
        );
        assertTrue(entrySet.removeAll(toRemove));
        assertFalse(map.containsKey("d"));
        assertFalse(map.containsKey("e"));
        assertTrue(map.containsKey("f"));
        assertEquals(1, entrySet.size());

        // ----- retainAll -----
        map.put("g", 7);
        map.put("h", 8);
        entrySet = map.entrySet(); // now contains f, g, h
        Collection<Map.Entry<String, Integer>> toRetain = java.util.Arrays.asList(
                new AbstractMap.SimpleEntry<>("f", 6), // keep f
                new AbstractMap.SimpleEntry<>("h", 8)  // keep h
        );
        assertTrue(entrySet.retainAll(toRetain));
        assertTrue(map.containsKey("f"));
        assertTrue(map.containsKey("h"));
        assertFalse(map.containsKey("g"));
        assertEquals(2, entrySet.size());

        // Verify that retainAll with an empty collection empties the set
        assertTrue(entrySet.retainAll(java.util.Collections.emptyList()));
        assertTrue(map.isEmpty());
        assertEquals(0, entrySet.size());
    }
}
