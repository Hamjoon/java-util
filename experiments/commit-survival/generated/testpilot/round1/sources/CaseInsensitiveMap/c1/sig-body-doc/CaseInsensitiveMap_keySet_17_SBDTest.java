package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class CaseInsensitiveMap_keySet_17_SBDTest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and populate it with keys of mixed case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The set should reflect case‑insensitive containment
        assertTrue(keySet.contains("one"));
        assertTrue(keySet.contains("Two"));
        assertTrue(keySet.contains("THREE"));
        assertEquals(3, keySet.size());

        // Removing a key via the set must remove the entry from the map
        assertTrue(keySet.remove("ONE"));
        assertFalse(map.containsKey("one"));
        assertEquals(2, map.size());
        assertEquals(2, keySet.size());

        // The iterator should return the original key strings (preserving case)
        List<String> iterated = new ArrayList<>();
        for (String k : keySet) {
            iterated.add(k);
        }
        // After removal we expect the remaining original keys
        assertThat(iterated, Matchers.containsInAnyOrder("TWO", "three"));

        // toArray must return an array with the same elements (original case)
        Object[] array = keySet.toArray();
        assertThat(array, Matchers.arrayContainingInAnyOrder("TWO", "three"));

        // The set view does not support add operations
        try {
            keySet.add("four");
            fail("Expected UnsupportedOperationException when adding to keySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Removing via iterator's remove should also affect the map
        Iterator<String> it = keySet.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("TWO".equals(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("TWO"));
        assertEquals(1, map.size());
        assertEquals(1, keySet.size());

        // Finally, clearing the set should clear the map
        keySet.clear();
        assertTrue(map.isEmpty());
        assertTrue(keySet.isEmpty());
    }
}
