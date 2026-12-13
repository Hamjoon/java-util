package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_SBDTest {

    @Test
    public void testPut() {
        // Create a CaseInsensitiveMap with String keys and Integer values
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // First insertion with mixed‑case key
        Integer previous = map.put("Key", 1);
        // No previous value should be returned
        assertNull("First put should return null", previous);
        // Map should contain exactly one entry
        assertEquals("Map size after first put", 1, map.size());
        // Retrieval should be case‑insensitive
        assertEquals("Value retrieved with original case", Integer.valueOf(1), map.get("Key"));
        assertEquals("Value retrieved with lower case", Integer.valueOf(1), map.get("key"));
        assertEquals("Value retrieved with upper case", Integer.valueOf(1), map.get("KEY"));

        // Second insertion with a different case for the same logical key
        previous = map.put("key", 2);
        // The previous value (1) should be returned
        assertEquals("Second put should return previous value", Integer.valueOf(1), previous);
        // Map size must still be 1 because the key is considered the same
        assertEquals("Map size after second put (case‑insensitive overwrite)", 1, map.size());
        // New value should be accessible with any case
        assertEquals("Updated value retrieved with original case", Integer.valueOf(2), map.get("Key"));
        assertEquals("Updated value retrieved with lower case", Integer.valueOf(2), map.get("key"));
        assertEquals("Updated value retrieved with upper case", Integer.valueOf(2), map.get("KEY"));
    }
}
