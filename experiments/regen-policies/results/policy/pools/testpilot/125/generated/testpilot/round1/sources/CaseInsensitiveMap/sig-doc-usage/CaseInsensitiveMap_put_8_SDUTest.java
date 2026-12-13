package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_SDUTest {

    @Test
    public void testPut() {
        // Create a map that can hold any type of key, values are Strings
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();

        // 1. Insert a String key – should be case‑insensitive
        String previous = map.put("Name", "John");
        assertNull("First insertion should return null", previous);
        assertEquals("John", map.get("name"));
        assertEquals("John", map.get("NAME"));
        assertEquals("Map size should be 1 after first insert", 1, map.size());

        // 2. Insert the same logical key with different case – should overwrite and return old value
        previous = map.put("name", "Jane");
        assertEquals("Overwriting should return previous value", "John", previous);
        assertEquals("Jane", map.get("NAME"));
        assertEquals("Map size should remain 1 after overwrite", 1, map.size());

        // 3. Insert a non‑String key – normal equality semantics apply
        previous = map.put(123, "Number");
        assertNull("First insertion of non‑String key should return null", previous);
        assertEquals("Number", map.get(123));
        assertEquals("Map size should be 2 after adding integer key", 2, map.size());

        // 4. Overwrite the same non‑String key – should behave like a normal map
        previous = map.put(123, "Hundred");
        assertEquals("Overwriting integer key should return previous value", "Number", previous);
        assertEquals("Hundred", map.get(123));
        assertEquals("Map size should stay 2 after overwriting integer key", 2, map.size());

        // 5. Verify that string‑key case‑insensitivity does not affect integer keys
        assertNull("Lookup with a String that matches integer key should be null", map.get("123"));
        assertEquals("Hundred", map.get(123));
    }
}
