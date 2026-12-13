package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SBUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a known entry
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Replace using a differently‑cased key – should succeed and return the old value
        Integer oldValue = map.replace("kEy", 2);
        assertEquals("replace should return the previous value", Integer.valueOf(1), oldValue);
        assertEquals("value should be updated for any case variation of the key", Integer.valueOf(2), map.get("KEY"));

        // Replace with a null value – should return the previous non‑null value and store null
        Integer previous = map.replace("KEY", null);
        assertEquals("replace should return the previous non‑null value", Integer.valueOf(2), previous);
        assertNull("value should now be null after replacement with null", map.get("key"));

        // Attempt to replace a non‑existent key – should return null and not create the entry
        Integer missing = map.replace("missing", 5);
        assertNull("replace on a missing key should return null", missing);
        assertNull("missing key should still be absent", map.get("missing"));
    }
}
