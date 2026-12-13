package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

public class CaseInsensitiveMap_keySet_12_SDTest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and populate it with keys of varying case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The set should contain the original keys (preserving case) and have the correct size
        assertEquals(3, keySet.size());
        assertTrue(keySet.contains("One"));
        assertTrue(keySet.contains("two"));
        assertTrue(keySet.contains("THREE"));

        // The set's contains method is case‑insensitive, so it should also recognise
        // different‑cased representations of the same logical key
        assertTrue(keySet.contains("ONE"));
        assertTrue(keySet.contains("Two"));
        assertTrue(keySet.contains("three"));

        // However, the iterator (and thus the actual stored keys) must preserve the original case
        boolean hasOne = false, hasTwo = false, hasThree = false;
        for (String k : keySet) {
            if (k.equals("One"))   hasOne   = true;
            if (k.equals("two"))   hasTwo   = true;
            if (k.equals("THREE")) hasThree = true;
        }
        assertTrue(hasOne);
        assertTrue(hasTwo);
        assertTrue(hasThree);

        // Removing a key via the set must remove it from the map as well
        assertTrue(keySet.remove("two"));
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());
        assertEquals(2, keySet.size());

        // Adding a new entry to the map must be reflected in the key set
        map.put("Four", 4);
        assertTrue(keySet.contains("Four"));
        assertEquals(3, keySet.size());

        // Updating an existing entry with a different case must not change the key stored in the set
        map.put("ONE", 10); // should replace the value for "One"
        // The original key ("One") is still the one returned by the iterator
        assertTrue(keySet.contains("One"));
        // The set's contains method still recognises the new case
        assertTrue(keySet.contains("ONE"));
        // The value is updated for both case‑insensitive look‑ups
        assertEquals(Integer.valueOf(10), map.get("One"));
        assertEquals(Integer.valueOf(10), map.get("ONE"));
        // No extra key has been added – size stays the same
        assertEquals(3, keySet.size());

        // Verify that the iterator still yields the original case for the replaced key
        boolean foundOriginalOne = false;
        Iterator<String> it = keySet.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if (k.equals("One")) {
                foundOriginalOne = true;
                break;
            }
        }
        assertTrue("Key set should still contain the original case key \"One\"", foundOriginalOne);
    }
}
