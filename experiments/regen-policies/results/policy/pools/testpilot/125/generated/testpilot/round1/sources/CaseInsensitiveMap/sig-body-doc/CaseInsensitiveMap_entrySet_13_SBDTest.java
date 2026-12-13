package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link CaseInsensitiveMap#entrySet()}.
 */
public class CaseInsensitiveMap_entrySet_13_SBDTest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and add entries with mixed case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Abc", 10);
        map.put("Def", 20);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic size check
        assertEquals("Entry set should contain two entries", 2, entrySet.size());

        // contains() must be case‑insensitive for the key
        Map.Entry<String, Integer> lookupEntry = new AbstractMap.SimpleEntry<>("aBC", 10);
        assertTrue("Entry set should contain entry with key 'aBC' (case‑insensitive)", entrySet.contains(lookupEntry));

        // Verify that iterator returns entries with the original key case
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        List<String> observedKeys = new ArrayList<>();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            observedKeys.add(e.getKey()); // should be the original case
        }
        assertThat("Iterator should expose original key case",
                observedKeys, Matchers.containsInAnyOrder("Abc", "Def"));

        // Remove an entry using a different case for the key
        Map.Entry<String, Integer> removeEntry = new AbstractMap.SimpleEntry<>("DEF", 20);
        boolean removed = entrySet.remove(removeEntry);
        assertTrue("Removal via entrySet should succeed (case‑insensitive key)", removed);
        assertFalse("Map should no longer contain key 'def' after removal", map.containsKey("def"));
        assertEquals("Entry set size should decrease after removal", 1, entrySet.size());

        // toArray() must return entries with original key case
        Object[] array = entrySet.toArray();
        assertEquals("toArray should return one element after removal", 1, array.length);
        @SuppressWarnings("unchecked")
        Map.Entry<String, Integer> arrayEntry = (Map.Entry<String, Integer>) array[0];
        assertEquals("Remaining entry should have original key 'Abc'", "Abc", arrayEntry.getKey());
        assertEquals(Integer.valueOf(10), arrayEntry.getValue());
    }
}
