package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class CaseInsensitiveMap_entrySet_13_SBTest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Verify case‑insensitive look‑ups work
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("THREE"));

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Size must reflect the number of entries
        assertEquals(3, entrySet.size());

        // contains() should be case‑insensitive for the key
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("ONE", 1)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("two", 2)));
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("Three", 4)));

        // Iterator must return entries whose keys retain the original case
        Set<String> originalKeys = new HashSet<>(Arrays.asList("One", "TWO", "three"));
        for (Map.Entry<String, Integer> e : entrySet) {
            assertTrue("Key should retain original case", originalKeys.contains(e.getKey()));
        }

        // Removing an entry via the entry set must affect the underlying map
        Map.Entry<String, Integer> toRemove = new AbstractMap.SimpleEntry<>("ONE", 1);
        assertTrue(entrySet.remove(toRemove));
        assertFalse(map.containsKey("One"));
        assertEquals(2, map.size());

        // toArray() must return an array of the remaining entries
        Object[] array = entrySet.toArray();
        assertEquals(2, array.length);
        for (Object obj : array) {
            assertTrue("Array elements must be Map.Entry", obj instanceof Map.Entry);
            Map.Entry<String, Integer> e = (Map.Entry<String, Integer>) obj;
            assertTrue(map.containsKey(e.getKey()));
            assertEquals(map.get(e.getKey()), e.getValue());
        }

        // toArray(T[]) variant
        @SuppressWarnings("unchecked")
        Map.Entry<String, Integer>[] typedArray = entrySet.toArray(new Map.Entry[0]);
        assertEquals(2, typedArray.length);
        for (Map.Entry<String, Integer> e : typedArray) {
            assertTrue(map.containsKey(e.getKey()));
            assertEquals(map.get(e.getKey()), e.getValue());
        }
    }
}
