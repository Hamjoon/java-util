package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_keySet_12_SBTest {

    @Test
    public void testKeySet() {
        // Create a map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", 3);

        // Obtain the key set
        Set<String> keySet = map.keySet();

        // Basic size check
        assertEquals("Key set should contain three elements", 3, keySet.size());

        // contains() must be case‑insensitive (delegates to map.containsKey)
        assertTrue(keySet.contains("keyone"));
        assertTrue(keySet.contains("KEYONE"));
        assertTrue(keySet.contains("KeyOne"));
        assertTrue(keySet.contains("KeYtWo"));
        assertTrue(keySet.contains("keythree"));

        // The iterator must return the original strings, not the internal case‑insensitive representation
        Set<String> originalKeys = new HashSet<>(Arrays.asList("KeyOne", "keyTwo", "KEYTHREE"));
        for (String k : keySet) {
            assertTrue("Iterator returned an unexpected key: " + k, originalKeys.contains(k));
        }

        // Removing via the key set must affect the underlying map (case‑insensitive)
        boolean removed = keySet.remove("kEyOnE");
        assertTrue("Removal should succeed", removed);
        assertFalse("Map should no longer contain the removed key (any case)", map.containsKey("KeyOne"));
        assertEquals("Key set size should shrink after removal", 2, keySet.size());

        // toArray() without a pre‑sized array
        Object[] array = keySet.toArray();
        assertEquals(2, array.length);
        for (Object o : array) {
            assertTrue("Array element not expected: " + o, originalKeys.contains(o));
        }

        // toArray(T[]) with a typed array
        String[] typedArray = keySet.toArray(new String[0]);
        assertEquals(2, typedArray.length);
        for (String s : typedArray) {
            assertTrue("Typed array element not expected: " + s, originalKeys.contains(s));
        }
    }
}
