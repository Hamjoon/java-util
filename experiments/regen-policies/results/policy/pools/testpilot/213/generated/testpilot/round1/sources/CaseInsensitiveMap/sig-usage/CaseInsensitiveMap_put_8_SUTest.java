package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_SUTest {

    @Test
    public void testPut() {
        // Create a map that can hold any type of key, values are Strings
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();

        // 1. Put a String key – should be case‑insensitive
        String previous = map.put("Name", "John");
        assertNull("First insertion should return null", previous);
        assertEquals("John", map.get("name"));
        assertEquals("John", map.get("NAME"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Put another entry with a key that differs only by case – should replace the previous entry
        previous = map.put("name", "Jane");
        assertEquals("Replacing entry should return previous value", "John", previous);
        assertEquals("Jane", map.get("NAME"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());

        // 3. Put a non‑String key – should be compared normally (no case folding)
        previous = map.put(123, "Number");
        assertNull("First insertion of non‑String key should return null", previous);
        assertEquals("Number", map.get(123));
        assertEquals("Map size should be 2 after adding a non‑String key", 2, map.size());

        // 4. Replace the non‑String key entry – should behave like a normal map
        previous = map.put(123, "Another");
        assertEquals("Replacing non‑String key should return previous value", "Number", previous);
        assertEquals("Another", map.get(123));
        assertEquals("Map size should stay 2 after replacement of non‑String key", 2, map.size());

        // 5. Verify that case‑insensitivity does not affect non‑String keys
        assertNull("A different Integer key should not be found", map.get(124));
        assertNull("A different String key (different letters) should not be found", map.get("different"));
    }
}
