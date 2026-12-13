package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class CompactMap_entrySet_15_SBTest {

    @Test
    public void testEntrySet() {
        // --------------------------------------------------------------------
        // Basic size and iterator behavior
        // --------------------------------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals("Entry set size should match map size", 3, entrySet.size());

        // Verify iterator returns all entries
        Set<String> keysSeen = new java.util.HashSet<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            keysSeen.add(e.getKey());
        }
        assertTrue(keysSeen.containsAll(java.util.Arrays.asList("a", "b", "c")));

        // --------------------------------------------------------------------
        // contains() semantics
        // --------------------------------------------------------------------
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("a", 1)));
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("a", 99)));
        assertFalse(entrySet.contains("not an entry"));

        // --------------------------------------------------------------------
        // remove(Object) semantics
        // --------------------------------------------------------------------
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>("b", 2));
        assertTrue("remove should succeed for existing entry", removed);
        assertFalse("Map should no longer contain key 'b'", map.containsKey("b"));
        assertEquals(2, entrySet.size());

        // --------------------------------------------------------------------
        // clear() semantics
        // --------------------------------------------------------------------
        entrySet.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals(0, entrySet.size());

        // --------------------------------------------------------------------
        // retainAll(Collection) semantics
        // --------------------------------------------------------------------
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        entrySet = map.entrySet();

        Collection<Map.Entry<String, Integer>> retainColl = new ArrayList<>();
        retainColl.add(new AbstractMap.SimpleEntry<>("a", 1)); // matches
        retainColl.add(new AbstractMap.SimpleEntry<>("c", 4)); // same key, different value

        boolean changed = entrySet.retainAll(retainColl);
        assertTrue("retainAll should report a change", changed);
        assertEquals("Only matching entry should remain", 1, entrySet.size());
        assertTrue(map.containsKey("a"));
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertFalse(map.containsKey("b"));
        assertFalse(map.containsKey("c"));

        // --------------------------------------------------------------------
        // removeAll(Collection) semantics
        // --------------------------------------------------------------------
        map.clear();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        entrySet = map.entrySet();

        Collection<Map.Entry<String, Integer>> removeColl = new ArrayList<>();
        removeColl.add(new AbstractMap.SimpleEntry<>("a", 1)); // present
        removeColl.add(new AbstractMap.SimpleEntry<>("d", 4)); // absent

        changed = entrySet.removeAll(removeColl);
        assertTrue("removeAll should report a change", changed);
        assertEquals(2, entrySet.size());
        assertFalse(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("c"));
    }
}
