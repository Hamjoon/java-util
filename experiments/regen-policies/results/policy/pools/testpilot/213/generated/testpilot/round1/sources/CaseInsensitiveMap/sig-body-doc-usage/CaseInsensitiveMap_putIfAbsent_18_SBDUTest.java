package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SBDUTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // First insertion with mixed case – should succeed and return null
        Integer result1 = map.putIfAbsent("Key", 1);
        assertNull("First putIfAbsent should return null when key is absent", result1);
        assertEquals("Value should be stored and retrievable with different case", Integer.valueOf(1), map.get("key"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // Attempt to insert the same logical key with different case – should NOT replace
        Integer result2 = map.putIfAbsent("kEy", 2);
        assertEquals("Second putIfAbsent should return existing value for case‑insensitive match", Integer.valueOf(1), result2);
        assertEquals("Original value must remain unchanged", Integer.valueOf(1), map.get("KEY"));
        assertEquals("Map size must still be 1", 1, map.size());

        // Insert a completely new key – should succeed and return null
        Integer result3 = map.putIfAbsent("Another", 3);
        assertNull("putIfAbsent for a new key should return null", result3);
        assertEquals("New key should be stored correctly", Integer.valueOf(3), map.get("another"));
        assertEquals("Map size should now be 2", 2, map.size());
    }
}
