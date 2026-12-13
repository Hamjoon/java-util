package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SBDUTest {

    @Test
    public void testRemove() {
        // Create a map that uses case‑insensitive string keys
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();

        // Populate with mixed‑case string keys and a non‑string key
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put("Normal", 3);
        map.put(123, 5);               // non‑String key

        // --- Remove using a different case ------------------------------
        Integer removed = map.remove("keyone");          // lower‑case request
        assertEquals(Integer.valueOf(1), removed);
        // The key should no longer be present, regardless of case
        assertFalse(map.containsKey("KEYONE"));
        assertFalse(map.containsKey("keyone"));
        assertFalse(map.containsKey("KeyOne"));

        // --- Remove another key with different case -----------------------
        removed = map.remove("keytwo");                  // lower‑case request
        assertEquals(Integer.valueOf(2), removed);
        assertFalse(map.containsKey("KEYTWO"));

        // --- Remove a non‑String key --------------------------------------
        Integer removedNonString = map.remove(123);
        assertEquals(Integer.valueOf(5), removedNonString);
        assertFalse(map.containsKey(123));

        // --- Attempt to remove a key that is not present -----------------
        Integer missing = map.remove("doesNotExist");
        assertNull(missing);
        assertFalse(map.containsKey("doesNotExist"));

        // --- Ensure other entries are still intact ------------------------
        assertTrue(map.containsKey("Normal"));
        assertEquals(Integer.valueOf(3), map.get("NORMAL")); // case‑insensitive get
    }
}
