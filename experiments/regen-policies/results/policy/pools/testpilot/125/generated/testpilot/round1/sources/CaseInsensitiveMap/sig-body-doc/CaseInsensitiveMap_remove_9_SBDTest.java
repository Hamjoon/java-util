package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SBDTest {

    @Test
    public void testRemove() {
        // Use a raw map so we can store both String and non‑String keys.
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();

        // Populate with a mixed set of keys.
        map.put("Alpha", 1);
        map.put("beta", 2);
        map.put(100, 99);               // non‑String key
        map.put(null, 0);               // null key (allowed by the underlying map)

        // --- Case‑insensitive removal of a String key ---
        // Removing with a different case should succeed and return the associated value.
        Integer removedAlpha = map.remove("ALPHA");
        assertEquals(Integer.valueOf(1), removedAlpha);
        // The key should no longer be present, regardless of case.
        assertFalse(map.containsKey("alpha"));
        assertFalse(map.containsKey("ALPHA"));

        // Removing a String key that does exist but with a different case again.
        Integer removedBeta = map.remove("BeTa");
        assertEquals(Integer.valueOf(2), removedBeta);
        assertFalse(map.containsKey("BETA"));
        assertFalse(map.containsKey("beta"));

        // --- Removal of a non‑String key ---
        Integer removedInt = map.remove(Integer.valueOf(100));
        assertEquals(Integer.valueOf(99), removedInt);
        // The integer key should be gone.
        assertFalse(map.containsKey(100));

        // --- Removal of a null key ---
        Integer removedNull = map.remove(null);
        assertEquals(Integer.valueOf(0), removedNull);
        assertFalse(map.containsKey(null));

        // --- Removing a key that is not present should return null ---
        assertNull(map.remove("nonexistent"));
        assertNull(map.remove(12345));
    }
}
