package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SDUTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Hello", "World");
        map.put("Foo", "Bar");

        // 1. Removal succeeds when key matches case‑insensitively and value matches exactly
        assertTrue("remove should return true for matching key/value (case‑insensitive key)",
                map.remove("hello", "World"));
        // The entry must be gone regardless of the case used to query it
        assertFalse("key should no longer be present after successful removal",
                map.containsKey("HELLO"));
        assertNull("get should return null for removed key",
                map.get("HeLLo"));

        // 2. Removing a non‑existent entry returns false and does not affect the map
        assertFalse("remove should return false when the key/value pair is not present",
                map.remove("hello", "World")); // already removed
        assertEquals("Map size should remain unchanged after failed removal",
                1, map.size());

        // 3. Removal fails when the key matches (case‑insensitively) but the value does not
        assertFalse("remove should return false when value does not match",
                map.remove("foo", "baz"));
        // The original entry must still be present
        assertTrue("original key must still be present after failed removal",
                map.containsKey("FOO"));
        assertEquals("original value must be unchanged after failed removal",
                "Bar", map.get("Foo"));
    }
}
