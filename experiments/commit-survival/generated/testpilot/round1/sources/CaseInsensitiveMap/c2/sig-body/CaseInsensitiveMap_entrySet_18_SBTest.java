package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link CaseInsensitiveMap#entrySet()}.
 */
public class CaseInsensitiveMap_entrySet_18_SBTest {

    @Test
    public void testEntrySet() {
        // --------------------------------------------------------------------
        // Setup a case‑insensitive map with a few entries
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("THREE", 3);

        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic size / emptiness checks
        assertEquals("Initial size should be 3", 3, entrySet.size());
        assertFalse("Entry set should not be empty", entrySet.isEmpty());

        // --------------------------------------------------------------------
        // contains – case‑insensitive key matching
        // --------------------------------------------------------------------
        Map.Entry<String, Integer> eSameKeyDiffCase = new AbstractMap.SimpleEntry<>("one", 1);
        assertTrue("Entry set must contain entry with key differing only by case",
                entrySet.contains(eSameKeyDiffCase));

        Map.Entry<String, Integer> eWrongValue = new AbstractMap.SimpleEntry<>("one", 99);
        assertFalse("Entry set must not contain entry with wrong value",
                entrySet.contains(eWrongValue));

        // --------------------------------------------------------------------
        // remove – should delete the mapping regardless of key case
        // --------------------------------------------------------------------
        Map.Entry<String, Integer> eRemove = new AbstractMap.SimpleEntry<>("TWO", 2);
        assertTrue("remove() should succeed for existing entry (case‑insensitive)", entrySet.remove(eRemove));
        assertEquals("Map size after removal", 2, map.size());
        assertFalse("Key \"Two\" should be gone", map.containsKey("Two"));
        assertFalse("Entry set should no longer contain the removed entry", entrySet.contains(eRemove));

        // --------------------------------------------------------------------
        // removeAll – mixed existing / non‑existing entries
        // --------------------------------------------------------------------
        Collection<Map.Entry<String, Integer>> toRemove = new ArrayList<>();
        toRemove.add(new AbstractMap.SimpleEntry<>("THREE", 3)); // exists
        toRemove.add(new AbstractMap.SimpleEntry<>("four", 4)); // does not exist
        assertTrue("removeAll() must report a change when at least one entry is removed", entrySet.removeAll(toRemove));
        assertEquals("Map should contain only one entry after removeAll", 1, map.size());
        assertTrue("Remaining key should be \"One\"", map.containsKey("One"));
        assertFalse("Key \"Three\" should be gone", map.containsKey("Three"));

        // --------------------------------------------------------------------
        // retainAll – keep only a subset (case‑insensitive)
        // --------------------------------------------------------------------
        map.put("Two", 2);
        map.put("Three", 3);
        Set<Map.Entry<String, Integer>> entrySet2 = map.entrySet();

        Collection<Map.Entry<String, Integer>> toRetain = new ArrayList<>();
        toRetain.add(new AbstractMap.SimpleEntry<>("ONE", 1));   // keep
        toRetain.add(new AbstractMap.SimpleEntry<>("three", 3)); // keep
        // "Two" is omitted and should be removed
        assertTrue("retainAll() must report a change when entries are dropped", entrySet2.retainAll(toRetain));
        assertEquals("Map should now contain exactly two entries", 2, map.size());
        assertTrue("Key \"One\" must still be present", map.containsKey("One"));
        assertTrue("Key \"Three\" must still be present", map.containsKey("Three"));
        assertFalse("Key \"Two\" must have been removed", map.containsKey("Two"));

        // --------------------------------------------------------------------
        // iterator – verify that the iterator returns the expected keys (original case)
        // --------------------------------------------------------------------
        List<String> iteratedKeys = new ArrayList<>();
        for (Map.Entry<String, Integer> e : entrySet2) {
            iteratedKeys.add(e.getKey());
        }
        assertThat("Iterator should yield the remaining keys (any order)",
                iteratedKeys, Matchers.containsInAnyOrder("One", "Three"));

        // --------------------------------------------------------------------
        // clear – should empty the underlying map
        // --------------------------------------------------------------------
        entrySet2.clear();
        assertTrue("Map must be empty after clear()", map.isEmpty());
        assertTrue("Entry set must be empty after clear()", entrySet2.isEmpty());
    }
}
