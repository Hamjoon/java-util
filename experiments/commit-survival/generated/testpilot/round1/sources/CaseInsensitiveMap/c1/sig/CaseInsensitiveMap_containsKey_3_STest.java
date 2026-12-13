package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Use a raw map so we can store keys of different types.
        CaseInsensitiveMap map = new CaseInsensitiveMap();

        // Populate with String keys of varying case and a non‑String key.
        map.put("Hello", "world");
        map.put("Foo", "bar");
        map.put(42, "answer");

        // Case‑insensitive look‑ups for String keys.
        assertTrue("Should find key regardless of case (lower)", map.containsKey("hello"));
        assertTrue("Should find key regardless of case (upper)", map.containsKey("HELLO"));
        assertTrue("Should find key regardless of mixed case", map.containsKey("HeLLo"));
        assertTrue("Should find second key regardless of case", map.containsKey("foo"));
        assertTrue("Should find second key regardless of case (upper)", map.containsKey("FOO"));

        // Keys that are not present.
        assertFalse("Non‑existent key should return false", map.containsKey("baz"));
        assertFalse("Non‑existent key with different case should return false", map.containsKey("BaZ"));

        // Non‑String key should be handled exactly as a normal map.
        assertTrue("Integer key should be found", map.containsKey(42));
        assertFalse("String \"42\" is not the same as Integer 42", map.containsKey("42"));
    }
}
