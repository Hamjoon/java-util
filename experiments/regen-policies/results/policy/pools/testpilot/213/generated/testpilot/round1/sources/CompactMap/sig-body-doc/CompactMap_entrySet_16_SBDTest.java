package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactMap_entrySet_16_SBDTest {

    @Test
    public void testEntrySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // 1. The entry set size must reflect the map size
        assertEquals(3, entrySet.size());

        // 2. contains() should work for an existing entry
        Map.Entry<String, Integer> entryA = new AbstractMap.SimpleEntry<>("a", 1);
        assertTrue(entrySet.contains(entryA));

        // 3. contains() must return false for a mismatched value
        Map.Entry<String, Integer> entryWrong = new AbstractMap.SimpleEntry<>("a", 99);
        assertFalse(entrySet.contains(entryWrong));

        // 4. Removing an element via the iterator must affect the map
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("b".equals(e.getKey())) {
                it.remove();               // remove entry "b" through iterator
            }
        }
        assertFalse(map.containsKey("b"));
        assertEquals(2, map.size());
        assertEquals(2, entrySet.size());

        // 5. Removing an entry via entrySet.remove(Object) must also affect the map
        Map.Entry<String, Integer> entryC = new AbstractMap.SimpleEntry<>("c", 3);
        assertTrue(entrySet.remove(entryC));
        assertFalse(map.containsKey("c"));
        assertEquals(1, entrySet.size());

        // 6. Clearing the entry set must clear the underlying map
        entrySet.clear();
        assertTrue(map.isEmpty());
        assertTrue(entrySet.isEmpty());
    }
}
