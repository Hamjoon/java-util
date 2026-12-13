package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_entrySet_13_SBDTest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and populate it with keys of varying case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Obtain the entry set view
        Set<Entry<String, Integer>> entrySet = map.entrySet();

        // 1. Size reflects the underlying map
        assertEquals("Entry set size should match map size", 3, entrySet.size());

        // 2. contains() works case‑insensitively for keys
        Entry<String, Integer> containsEntry = new AbstractMap.SimpleEntry<>("one", 1);
        assertTrue("Entry set should contain entry with key 'one' (case‑insensitive)", entrySet.contains(containsEntry));

        // Wrong value should not be considered contained
        Entry<String, Integer> wrongValueEntry = new AbstractMap.SimpleEntry<>("one", 99);
        assertFalse("Entry set should not contain entry with mismatching value", entrySet.contains(wrongValueEntry));

        // 3. Iterator returns entries with the original key case preserved
        boolean foundOriginalKeyOne = false;
        Iterator<Entry<String, Integer>> iterator = entrySet.iterator();
        while (iterator.hasNext()) {
            Entry<String, Integer> entry = iterator.next();
            if ("One".equals(entry.getKey())) {
                foundOriginalKeyOne = true;
                assertEquals("Value for key 'One' should be 1", Integer.valueOf(1), entry.getValue());
            }
        }
        assertTrue("Iterator should expose the original key case for 'One'", foundOriginalKeyOne);

        // 4. remove() via the entry set removes the underlying map entry (case‑insensitively)
        Entry<String, Integer> toRemove = new AbstractMap.SimpleEntry<>("two", 2);
        assertTrue("Removing entry with key 'two' should succeed", entrySet.remove(toRemove));
        assertFalse("Map should no longer contain key 'TWO' after removal", map.containsKey("TWO"));
        assertEquals("Entry set size should decrease after removal", 2, entrySet.size());

        // 5. The entry set is a live view – changes to the map are reflected
        map.put("FOUR", 4);
        assertTrue("Entry set should reflect newly added entry (case‑insensitive lookup)",
                entrySet.contains(new AbstractMap.SimpleEntry<>("four", 4)));
        assertEquals("Entry set size should reflect addition", 3, entrySet.size());

        // 6. toArray() returns entries preserving original key case
        Object[] array = entrySet.toArray();
        boolean foundFour = false;
        for (Object obj : array) {
            @SuppressWarnings("unchecked")
            Entry<String, Integer> entry = (Entry<String, Integer>) obj;
            if ("FOUR".equals(entry.getKey())) {
                foundFour = true;
                assertEquals("Value for key 'FOUR' should be 4", Integer.valueOf(4), entry.getValue());
            }
        }
        assertTrue("toArray() should contain entry with original key case 'FOUR'", foundFour);
    }
}
