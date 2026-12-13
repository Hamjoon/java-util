package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class CompactMap_entrySet_15_SBDTest {

    @Test
    public void testEntrySet() {
        // Create a CompactMap and populate it with several entries, including a null value
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", null);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set size must reflect the map size
        assertEquals(3, entrySet.size());

        // entrySet.contains should work for existing entries (including null values)
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("a", 1)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("c", null)));
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("d", 4)));

        // Removing an entry via the entry set must remove it from the map as well
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>("b", 2));
        assertTrue("Entry should be removed via entrySet.remove()", removed);
        assertFalse("Map should no longer contain key 'b'", map.containsKey("b"));
        assertEquals(2, entrySet.size());

        // Iterator removal must also affect the underlying map
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("a".equals(e.getKey())) {
                it.remove();
            }
        }
        assertFalse("Key 'a' should have been removed via iterator", map.containsKey("a"));
        assertEquals(1, map.size());

        // The entry set is backed – adding a new mapping to the map appears in the entry set
        map.put("x", 10);
        assertEquals(2, entrySet.size());
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("x", 10)));

        // Clearing the entry set must clear the map
        entrySet.clear();
        assertTrue("Map should be empty after entrySet.clear()", map.isEmpty());
        assertEquals(0, entrySet.size());
    }
}
