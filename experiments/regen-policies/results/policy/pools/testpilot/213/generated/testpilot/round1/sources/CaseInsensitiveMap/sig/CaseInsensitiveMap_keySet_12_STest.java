package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

public class CaseInsensitiveMap_keySet_12_STest {

    @Test
    public void testKeySet() {
        // Create a CaseInsensitiveMap and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Obtain the live keySet view
        Set<String> keySet = map.keySet();

        // The keySet should reflect the current size of the map
        assertEquals(3, keySet.size());

        // The keySet should be case‑insensitive for contains()
        assertTrue(keySet.contains("one"));
        assertTrue(keySet.contains("ONE"));
        assertTrue(keySet.contains("Two"));
        assertTrue(keySet.contains("tWo"));
        assertTrue(keySet.contains("THREE"));
        assertTrue(keySet.contains("three"));

        // The keySet should contain the original key forms as returned by the iterator
        // (iteration order is not guaranteed, but all original keys must appear)
        boolean foundOne = false, foundTwo = false, foundThree = false;
        for (String k : keySet) {
            if ("One".equals(k)) foundOne = true;
            if ("TWO".equals(k)) foundTwo = true;
            if ("three".equals(k)) foundThree = true;
        }
        assertTrue(foundOne);
        assertTrue(foundTwo);
        assertTrue(foundThree);

        // Removing a key via the keySet should remove the entry from the map
        assertTrue(keySet.remove("ONE"));
        assertFalse(map.containsKey("One"));
        assertEquals(2, map.size());
        assertEquals(2, keySet.size());

        // Adding a new entry to the map should be reflected in the keySet
        map.put("FoUr", 4);
        assertTrue(keySet.contains("four"));
        assertEquals(3, keySet.size());

        // Removing via iterator should also affect the map
        Iterator<String> it = keySet.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("two".equalsIgnoreCase(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("TWO"));
        assertEquals(2, map.size());
        assertEquals(2, keySet.size());
    }
}
