package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactMap_entrySet_16_SBTest {

    @Test
    public void testEntrySet() {
        // --------------------------------------------------------------------
        // Basic population and size checks
        // --------------------------------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals("entrySet size must match map size", 3, entrySet.size());
        assertEquals("map size must be 3", 3, map.size());

        // --------------------------------------------------------------------
        // contains() – positive and negative cases
        // --------------------------------------------------------------------
        Map.Entry<String, Integer> entryA = new AbstractMap.SimpleEntry<>("a", 1);
        assertTrue("entrySet should contain exact entry (a,1)", entrySet.contains(entryA));

        Map.Entry<String, Integer> entryAWrong = new AbstractMap.SimpleEntry<>("a", 99);
        assertFalse("entrySet must not contain entry with wrong value", entrySet.contains(entryAWrong));

        // --------------------------------------------------------------------
        // iterator.remove()
        // --------------------------------------------------------------------
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("b".equals(e.getKey())) {
                it.remove();               // remove via iterator
            }
        }
        assertFalse("Key 'b' must have been removed", map.containsKey("b"));
        assertEquals("Map size after iterator removal", 2, map.size());
        assertEquals("entrySet size after iterator removal", 2, entrySet.size());

        // --------------------------------------------------------------------
        // entrySet.remove(Object)
        // --------------------------------------------------------------------
        Map.Entry<String, Integer> entryC = new AbstractMap.SimpleEntry<>("c", 3);
        assertTrue("remove(entryC) must succeed", entrySet.remove(entryC));
        assertFalse("Key 'c' must have been removed", map.containsKey("c"));
        assertEquals("Map size after entrySet.remove", 1, map.size());

        // --------------------------------------------------------------------
        // entrySet.clear()
        // --------------------------------------------------------------------
        entrySet.clear();
        assertTrue("Map must be empty after clear()", map.isEmpty());
        assertTrue("entrySet must be empty after clear()", entrySet.isEmpty());

        // --------------------------------------------------------------------
        // removeAll(Collection) – mixed present / absent entries
        // --------------------------------------------------------------------
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);
        entrySet = map.entrySet();

        Collection<Map.Entry<String, Integer>> toRemove = java.util.Arrays.asList(
                new AbstractMap.SimpleEntry<>("x", 10),   // present
                new AbstractMap.SimpleEntry<>("non", 0)    // absent
        );
        assertTrue("removeAll must report a change", entrySet.removeAll(toRemove));
        assertFalse("Key 'x' must have been removed", map.containsKey("x"));
        assertTrue("Key 'y' must still be present", map.containsKey("y"));
        assertTrue("Key 'z' must still be present", map.containsKey("z"));
        assertEquals("Map size after removeAll", 2, map.size());

        // --------------------------------------------------------------------
        // retainAll(Collection) – keep only matching key/value pairs
        // --------------------------------------------------------------------
        Collection<Map.Entry<String, Integer>> toRetain = java.util.Arrays.asList(
                new AbstractMap.SimpleEntry<>("y", 20),   // exact match – keep
                new AbstractMap.SimpleEntry<>("z", 999)   // same key, different value – should be removed
        );
        assertTrue("retainAll must report a change", entrySet.retainAll(toRetain));
        assertTrue("Key 'y' must remain after retainAll", map.containsKey("y"));
        assertFalse("Key 'z' must be removed due to value mismatch", map.containsKey("z"));
        assertEquals("Final map size after retainAll", 1, map.size());
    }
}
