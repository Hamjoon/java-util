package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_compute_16_SBDTest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and put an entry with mixed‑case key
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value1");

        // Capture the arguments that the BiFunction receives for an existing key
        final String[] receivedKey = new String[1];
        final String[] receivedOldValue = new String[1];

        // Compute using a different case for the same logical key
        String newValue = map.compute("key", (k, v) -> {
            receivedKey[0] = k;          // should be the original key supplied to compute()
            receivedOldValue[0] = v;    // should be the current value associated with the key
            return "value2";
        });

        // Verify the result of compute()
        assertEquals("value2", newValue);
        // Verify that the map now contains the updated value (case‑insensitive lookup)
        assertEquals("value2", map.get("KEY"));
        // Verify that the BiFunction received the original key string, not a lower‑cased version
        assertEquals("key", receivedKey[0]);
        // Verify that the old value passed to the BiFunction is the previous mapping
        assertEquals("value1", receivedOldValue[0]);

        // -----------------------------------------------------------------
        // Now test compute() on a key that is not yet present in the map
        final String[] newKey = new String[1];
        final String[] newOldValue = new String[1];

        String addedValue = map.compute("NeW", (k, v) -> {
            newKey[0] = k;          // should be the exact key supplied
            newOldValue[0] = v;     // should be null because the key was absent
            return "newValue";
        });

        // Verify the result of compute() for a previously absent key
        assertEquals("newValue", addedValue);
        // The map should now contain the new entry (lookup works case‑insensitively)
        assertEquals("newValue", map.get("new"));
        // Verify that the BiFunction received the original key string
        assertEquals("NeW", newKey[0]);
        // Verify that the old value was null
        assertNull(newOldValue[0]);
    }
}
