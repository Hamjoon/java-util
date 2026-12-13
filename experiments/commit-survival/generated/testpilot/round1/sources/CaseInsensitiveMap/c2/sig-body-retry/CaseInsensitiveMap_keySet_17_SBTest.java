package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import java.util.*;

public class CaseInsensitiveMap_keySet_17_SBTest {

    @Test
    public void testKeySet() {
        // Create a map and put keys with mixed case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", 3);

        // Obtain the keySet view
        Set<String> keySet = map.keySet();

        // ---- basic size and containment (case‑insensitive) ----
        assertEquals("keySet should contain three entries", 3, keySet.size());
        assertTrue("keySet should contain 'keyone' (different case)", keySet.contains("keyone"));
        assertTrue("keySet should contain 'KEYONE' (different case)", keySet.contains("KEYONE"));
        assertTrue("keySet should contain 'KeYtWo' (different case)", keySet.contains("KeYtWo"));
        assertTrue("keySet should contain 'keythree' (different case)", keySet.contains("keythree"));

        // ---- removal via the keySet view (case‑insensitive) ----
        boolean removed = keySet.remove("kEyOnE");
        assertTrue("remove should succeed for case‑insensitive key", removed);
        assertEquals("size should decrease after removal", 2, keySet.size());
        assertFalse("map should no longer contain the removed key", map.containsKey("KeyOne"));
        assertFalse("keySet should no longer contain the removed key", keySet.contains("keyone"));

        // ---- iterator returns the keys as plain Strings (original case is not guaranteed) ----
        List<String> iterated = new ArrayList<>();
        for (String k : keySet) {
            iterated.add(k);
        }
        // The iterator should have exactly the remaining keys, ignoring case
        assertThat(iterated, containsInAnyOrder("keyTwo", "KEYTHREE"));
        // Each element returned must be a String and must be case‑insensitively equal to a key in the map
        for (String k : iterated) {
            assertTrue("Iterated key must be present in map (case‑insensitive)",
                    map.containsKey(k));
        }

        // ---- toArray should return an Object[] of the keys as Strings ----
        Object[] array = keySet.toArray();
        assertEquals("toArray length must match keySet size", keySet.size(), array.length);
        for (Object o : array) {
            assertTrue("Elements of toArray must be Strings", o instanceof String);
            assertTrue("toArray element must be present in map (case‑insensitive)",
                    map.containsKey((String) o));
        }

        // ---- hashCode of the keySet must be the sum of the lower‑case hash codes of the keys ----
        int expectedHash = 0;
        for (String original : map.keySet()) {
            // map.keySet() returns the same view we are testing, but the underlying map stores
            // CaseInsensitiveString objects whose hashCode is based on lower‑case value.
            // To compute the expected hash we simply use the lower‑case string's hashCode.
            expectedHash += original.toLowerCase().hashCode();
        }
        assertEquals("keySet hashCode must equal sum of lower‑case hash codes", expectedHash, keySet.hashCode());

        // ---- clear via keySet should empty the map ----
        keySet.clear();
        assertTrue("map should be empty after clearing keySet", map.isEmpty());
        assertTrue("keySet should be empty after clear", keySet.isEmpty());
    }
}
