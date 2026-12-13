package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMap_keySet_12_SBDTest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and populate it with keys of varying case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne",   1);
        map.put("keyTwo",   2);
        map.put("KEYTHREE", 3);

        // Verify normal case‑insensitive get works
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(2), map.get("KEYTWO"));
        assertEquals(Integer.valueOf(3), map.get("keythree"));

        // Obtain the keySet view
        Set<String> keySet = map.keySet();

        // Size must reflect the number of entries
        assertEquals(3, keySet.size());

        // The set must contain the original keys (preserving original case)
        assertThat(keySet, containsInAnyOrder("KeyOne", "keyTwo", "KEYTHREE"));

        // contains() is case‑insensitive (delegates to map.containsKey)
        assertTrue(keySet.contains("keyone"));
        assertTrue(keySet.contains("KEYtwo"));
        assertTrue(keySet.contains("keYtHrEe"));

        // Iterator must return the original strings, not the internal case‑insensitive representation
        List<String> iterated = new ArrayList<>();
        for (String k : keySet) {
            iterated.add(k);
        }
        assertThat(iterated, containsInAnyOrder("KeyOne", "keyTwo", "KEYTHREE"));

        // Removing a key via the set must remove the entry from the map (case‑insensitively)
        boolean removed = keySet.remove("kEyOnE");
        assertTrue("Key should be removed via keySet.remove()", removed);
        assertNull("Map should no longer contain the removed key", map.get("KeyOne"));
        assertEquals(2, map.size());
        assertFalse(keySet.contains("KeyOne"));
        assertThat(keySet, not(hasItem("KeyOne")));

        // Adding a new entry to the map must be reflected in the keySet view
        map.put("NewKey", 99);
        assertEquals(3, keySet.size());
        assertTrue(keySet.contains("NewKey"));
        assertThat(keySet, hasItem("NewKey"));
    }
}
