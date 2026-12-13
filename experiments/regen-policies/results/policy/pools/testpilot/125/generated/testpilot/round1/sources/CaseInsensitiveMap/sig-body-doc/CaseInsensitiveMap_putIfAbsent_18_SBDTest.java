package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SBDTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // 1. First insertion – key not present, should return null
        String firstResult = map.putIfAbsent("Hello", "World");
        assertNull("First putIfAbsent should return null when key is absent", firstResult);
        assertEquals("World", map.get("hello")); // case‑insensitive get

        // 2. Second insertion – same logical key with different case, should return existing value
        String secondResult = map.putIfAbsent("hELLo", "Universe");
        assertEquals("Second putIfAbsent should return the existing value for a duplicate key",
                     "World", secondResult);
        assertEquals("Value must remain unchanged after duplicate putIfAbsent",
                     "World", map.get("HELLO"));

        // 3. Third insertion – a completely new key, should return null
        String thirdResult = map.putIfAbsent("Goodbye", "Moon");
        assertNull("putIfAbsent should return null for a new key", thirdResult);
        assertEquals("Moon", map.get("goodbye"));

        // Verify the map contains exactly the two distinct logical keys
        assertEquals("Map should contain exactly two entries", 2, map.size());
    }
}
