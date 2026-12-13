package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactMap_entrySet_15_SBTest {

    @Test
    public void testEntrySet() {
        // --------------------------------------------------------------------
        // 1. Basic population and size checks
        // --------------------------------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", null);               // include a null value entry
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        assertEquals("entrySet size must reflect map size", 3, entrySet.size());
        assertEquals("map size must be 3", 3, map.size());

        // --------------------------------------------------------------------
        // 2. Iterator yields all entries with correct key/value pairs
        // --------------------------------------------------------------------
        boolean aSeen = false, bSeen = false, cSeen = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            switch (e.getKey()) {
                case "a":
                    aSeen = true;
                    assertEquals(Integer.valueOf(1), e.getValue());
                    break;
                case "b":
                    bSeen = true;
                    assertEquals(Integer.valueOf(2), e.getValue());
                    break;
                case "c":
                    cSeen = true;
                    assertNull(e.getValue());
                    break;
                default:
                    fail("Unexpected key in entrySet: " + e.getKey());
            }
        }
        assertTrue("Iterator must have visited entry 'a'", aSeen);
        assertTrue("Iterator must have visited entry 'b'", bSeen);
        assertTrue("Iterator must have visited entry 'c'", cSeen);

        // --------------------------------------------------------------------
        // 3. contains() – positive and negative cases
        // --------------------------------------------------------------------
        Map.Entry<String, Integer> entryA = new AbstractMap.SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> entryANull = new AbstractMap.SimpleEntry<>("c", null);
        Map.Entry<String, Integer> entryWrong = new AbstractMap.SimpleEntry<>("b", 99);

        assertTrue("entrySet should contain exact matching entry", entrySet.contains(entryA));
        assertTrue("entrySet should contain entry with null value", entrySet.contains(entryANull));
        assertFalse("entrySet must not contain entry with wrong value", entrySet.contains(entryWrong));

        // --------------------------------------------------------------------
        // 4. remove(Object) – removes the mapping from the underlying map
        // --------------------------------------------------------------------
        assertTrue("remove should succeed for existing entry", entrySet.remove(entryA));
        assertFalse("Map must no longer contain key 'a' after removal", map.containsKey("a"));
        assertEquals("Map size must shrink after removal", 2, map.size());

        // --------------------------------------------------------------------
        // 5. clear() via entrySet – empties the map
        // --------------------------------------------------------------------
        entrySet.clear();
        assertTrue("Map must be empty after clear()", map.isEmpty());
        assertTrue("entrySet must be empty after clear()", entrySet.isEmpty());

        // --------------------------------------------------------------------
        // 6. removeAll(Collection) – bulk removal
        // --------------------------------------------------------------------
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);
        entrySet = map.entrySet(); // refresh reference (same object but clearer)

        Collection<Map.Entry<String, Integer>> toRemove = new ArrayList<>();
        toRemove.add(new AbstractMap.SimpleEntry<>("x", 10));
        toRemove.add(new AbstractMap.SimpleEntry<>("nonexistent", 999)); // should be ignored

        assertTrue("removeAll must report change when something is removed", entrySet.removeAll(toRemove));
        assertFalse("Key 'x' must be gone after removeAll", map.containsKey("x"));
        assertTrue("Key 'y' must still be present", map.containsKey("y"));
        assertTrue("Key 'z' must still be present", map.containsKey("z"));
        assertEquals(2, map.size());

        // --------------------------------------------------------------------
        // 7. retainAll(Collection) – keep only supplied entries
        // --------------------------------------------------------------------
        // Build a collection that contains only the entry we want to keep
        Collection<Map.Entry<String, Integer>> toRetain = new ArrayList<>();
        toRetain.add(new AbstractMap.SimpleEntry<>("y", 20)); // keep this one
        // also add an entry with a mismatching value to ensure it gets removed
        toRetain.add(new AbstractMap.SimpleEntry<>("z", 999));

        assertTrue("retainAll must report change when entries are dropped", entrySet.retainAll(toRetain));
        assertTrue("Key 'y' must remain after retainAll", map.containsKey("y"));
        assertEquals(Integer.valueOf(20), map.get("y"));
        assertFalse("Key 'z' must be removed because value mismatched", map.containsKey("z"));
        assertEquals(1, map.size());

        // --------------------------------------------------------------------
        // 8. iterator.remove() – remove via iterator should affect map
        // --------------------------------------------------------------------
        map.put("p", 5);
        map.put("q", 6);
        entrySet = map.entrySet();
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("p".equals(e.getKey())) {
                it.remove(); // remove entry 'p'
            }
        }
        assertFalse("Key 'p' must be removed via iterator.remove()", map.containsKey("p"));
        assertTrue("Key 'q' must still exist", map.containsKey("q"));
        assertEquals(2, map.size()); // 'y' and 'q' remain
    }
}
