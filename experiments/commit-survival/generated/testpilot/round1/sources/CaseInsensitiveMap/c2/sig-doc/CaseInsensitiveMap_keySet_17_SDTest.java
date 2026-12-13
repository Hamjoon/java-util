package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_keySet_17_SDTest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The set should reflect the map size and contain the original keys
        assertEquals("Key set size should match map size", 3, keySet.size());
        assertTrue("Key set should contain 'One'", keySet.contains("One"));
        assertTrue("Key set should contain 'TWO'", keySet.contains("TWO"));
        assertTrue("Key set should contain 'three'", keySet.contains("three"));

        // Removing a key via the set (using a different case) must remove the entry from the map
        assertTrue("Removing 'ONE' (different case) should succeed", keySet.remove("ONE"));
        assertEquals("Key set size should decrease after removal", 2, keySet.size());
        assertFalse("Map should no longer contain key 'One' (any case)", map.containsKey("One"));
        assertFalse("Map should no longer contain key 'ONE'", map.containsKey("ONE"));
        assertFalse("Map should no longer contain key 'one'", map.containsKey("one"));

        // The set view must be unmodifiable for addition operations
        try {
            keySet.add("four");
            fail("Adding to the key set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Iterator.remove() must also remove the underlying map entry
        Iterator<String> iterator = keySet.iterator();
        while (iterator.hasNext()) {
            String k = iterator.next();
            if (k.equalsIgnoreCase("two")) {
                iterator.remove();
            }
        }
        assertEquals("Key set size should be 1 after iterator removal", 1, keySet.size());
        assertFalse("Map should no longer contain key 'TWO' (any case)", map.containsKey("TWO"));
        assertFalse("Map should no longer contain key 'two'", map.containsKey("two"));
    }
}
