package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SBTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // First insertion – key not present, should return null
        Integer firstResult = map.putIfAbsent("Key", 1);
        assertNull("putIfAbsent should return null when the key is absent", firstResult);
        assertEquals("Map should contain the inserted value", Integer.valueOf(1), map.get("Key"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // Second insertion – same logical key with different case
        Integer secondResult = map.putIfAbsent("key", 2);
        assertEquals("putIfAbsent should return the existing value for a case‑insensitive match",
                     Integer.valueOf(1), secondResult);
        assertEquals("Original value must remain unchanged after putIfAbsent with existing key",
                     Integer.valueOf(1), map.get("KEY"));
        assertEquals("Map size must remain unchanged when key already exists", 1, map.size());

        // Verify that the map truly treats keys case‑insensitively for other operations
        assertTrue("Map should contain the key regardless of case", map.containsKey("kEy"));
        assertFalse("Map should not contain an unrelated key", map.containsKey("Other"));
    }
}
