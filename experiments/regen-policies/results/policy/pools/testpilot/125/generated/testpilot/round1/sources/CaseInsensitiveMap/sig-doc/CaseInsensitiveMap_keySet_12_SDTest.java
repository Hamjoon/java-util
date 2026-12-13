package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

public class CaseInsensitiveMap_keySet_12_SDTest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);
        // Insert a duplicate key with different case – the value should be replaced,
        // but the original key (the first one inserted) should stay in the key set
        map.put("one", 10);

        // Obtain the key set view
        Set<String> keys = map.keySet();

        // The map should contain three distinct keys (the duplicate "One"/"one" counts as one)
        assertEquals(3, keys.size());

        // The key set must contain the original key strings, not the case‑normalized forms
        assertTrue(keys.contains("One"));
        assertTrue(keys.contains("two"));
        assertTrue(keys.contains("THREE"));

        // Changes to the map must be reflected in the key set
        map.put("Four", 4);
        assertTrue(keys.contains("Four"));
        assertEquals(4, keys.size());

        // Removing a key via the key set must remove the entry from the map as well
        boolean removed = keys.remove("two");
        assertTrue("Key \"two\" should be removable via the key set", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("two"));
        assertEquals(3, map.size());

        // Removing via the iterator must also affect the underlying map
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("THREE".equals(k)) {
                it.remove();
            }
        }
        assertFalse("Map should no longer contain \"THREE\" after iterator removal", map.containsKey("THREE"));
        assertEquals(2, map.size());

        // Finally, verify that the remaining keys are exactly the ones we expect
        assertTrue(keys.contains("One"));
        assertTrue(keys.contains("Four"));
        assertEquals(2, keys.size());
    }
}
