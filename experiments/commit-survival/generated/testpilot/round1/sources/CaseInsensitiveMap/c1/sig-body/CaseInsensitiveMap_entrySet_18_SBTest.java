package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_entrySet_18_SBTest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic size / emptiness checks
        assertEquals(3, entrySet.size());
        assertFalse(entrySet.isEmpty());

        // contains() should be case‑insensitive for the key
        Map.Entry<String, Integer> containsEntry = new AbstractMap.SimpleEntry<>("one", 1);
        assertTrue(entrySet.contains(containsEntry));

        // contains() should fail if the value differs
        Map.Entry<String, Integer> wrongValue = new AbstractMap.SimpleEntry<>("ONE", 99);
        assertFalse(entrySet.contains(wrongValue));

        // remove() should remove the mapping regardless of key case
        Map.Entry<String, Integer> removeEntry = new AbstractMap.SimpleEntry<>("tWo", 2);
        assertTrue(entrySet.remove(removeEntry));
        assertEquals(2, map.size());
        assertNull(map.get("two")); // key no longer present

        // iterator() should return entries that are still case‑insensitive wrappers
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            // The key returned by the iterator must be the original key (preserved case)
            assertNotNull(e.getKey());
            assertNotNull(e.getValue());
        }

        // removeAll() – try to remove a collection containing an existing entry and a non‑existing one
        Collection<Map.Entry<String, Integer>> toRemove = new ArrayList<>();
        toRemove.add(new AbstractMap.SimpleEntry<>("THREE", 3)); // present (different case)
        toRemove.add(new AbstractMap.SimpleEntry<>("four", 4));   // absent
        assertTrue(entrySet.removeAll(toRemove));
        assertEquals(1, map.size());
        assertFalse(map.containsKey("three"));

        // Add back some entries for retainAll test
        map.put("Alpha", 10);
        map.put("Beta", 20);
        map.put("Gamma", 30);
        // entrySet now contains 4 entries (Alpha, Beta, Gamma, and the original "One")
        assertEquals(4, entrySet.size());

        // retainAll() – keep only Alpha (different case) and a non‑existent entry
        Collection<Map.Entry<String, Integer>> toRetain = new ArrayList<>();
        toRetain.add(new AbstractMap.SimpleEntry<>("ALPHA", 10)); // should be kept
        toRetain.add(new AbstractMap.SimpleEntry<>("delta", 40)); // not present
        assertTrue(entrySet.retainAll(toRetain));
        // Only Alpha should remain
        assertEquals(1, map.size());
        assertTrue(map.containsKey("Alpha"));
        assertEquals(Integer.valueOf(10), map.get("alpha"));
    }
}
