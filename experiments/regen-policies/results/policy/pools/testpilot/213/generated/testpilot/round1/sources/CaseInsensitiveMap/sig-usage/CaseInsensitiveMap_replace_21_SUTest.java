package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a known entry
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "oldValue");

        // 1. Replace using a differently‑cased key – should succeed
        String previous = map.replace("kEy", "newValue");
        assertEquals("oldValue", previous);               // replace returns the old value
        assertEquals("newValue", map.get("KEY"));         // value is updated, key lookup is case‑insensitive

        // 2. Replace with a null value – should replace the existing entry with null
        previous = map.replace("KEY", null);
        assertEquals("newValue", previous);               // previous value returned
        assertNull(map.get("key"));                       // new value is null

        // 3. Attempt to replace a non‑existent key – should return null and not add the entry
        previous = map.replace("missing", "value");
        assertNull(previous);                             // no previous value
        assertFalse(map.containsKey("missing"));          // map unchanged
    }
}
