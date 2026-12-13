package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.Arrays;
import java.util.List;

public class CaseInsensitiveMap_keySet_17_SBDTest {

    @Test
    public void testKeySet() {
        // Create a map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("Three", 3);

        // Obtain the keySet view
        Set<String> ks = map.keySet();

        // The view reflects the map size
        assertEquals(3, ks.size());
        assertEquals(3, map.size());

        // contains() is case‑insensitive
        assertTrue(ks.contains("one"));
        assertTrue(ks.contains("two"));
        assertTrue(ks.contains("THREE"));
        assertFalse(ks.contains("four"));

        // Removing via the set removes the entry from the map
        assertTrue(ks.remove("ONE"));
        assertEquals(2, ks.size());
        assertFalse(map.containsKey("One"));
        assertFalse(map.containsKey("one"));
        assertTrue(map.containsKey("TWO"));
        assertTrue(map.containsKey("Three"));

        // Removing via the iterator also updates the map
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        String removedKey = it.next();
        it.remove();                     // remove the key returned by next()
        assertEquals(1, ks.size());
        assertFalse(map.containsKey(removedKey));

        // clear() on the set clears the map
        ks.clear();
        assertTrue(ks.isEmpty());
        assertTrue(map.isEmpty());

        // Re‑populate and test toArray() and hashCode()
        map.put("Alpha", 10);
        map.put("Beta", 20);
        ks = map.keySet();

        Object[] array = ks.toArray();
        assertEquals(2, array.length);
        List<String> lowerCaseKeys = Arrays.asList("alpha", "beta");
        for (Object o : array) {
            assertTrue(lowerCaseKeys.contains(((String) o).toLowerCase()));
        }

        // hashCode() should be the sum of the lower‑case key hash codes
        int expectedHash = "alpha".hashCode() + "beta".hashCode();
        assertEquals(expectedHash, ks.hashCode());

        // The set does not support add()
        try {
            ks.add("Gamma");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
