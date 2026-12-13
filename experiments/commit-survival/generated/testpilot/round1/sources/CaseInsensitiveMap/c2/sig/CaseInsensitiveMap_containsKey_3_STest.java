package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // ----- String keys, case‑insensitive behavior -----
        CaseInsensitiveMap<String, Integer> stringMap = new CaseInsensitiveMap<>();
        stringMap.put("Hello", 1);
        stringMap.put("WORLD", 2);

        // Same key with different capitalisation should be found
        assertTrue(stringMap.containsKey("hello"));
        assertTrue(stringMap.containsKey("HeLLo"));
        assertTrue(stringMap.containsKey("world"));
        assertTrue(stringMap.containsKey("WoRlD"));

        // Exact case also works
        assertTrue(stringMap.containsKey("Hello"));
        assertTrue(stringMap.containsKey("WORLD"));

        // A key that was never added must not be reported as present
        assertFalse(stringMap.containsKey("goodbye"));

        // ----- Non‑String keys, should be treated normally -----
        // Use a raw map so we can insert a non‑String key
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap rawMap = new CaseInsensitiveMap();
        rawMap.put(42, "answer");
        rawMap.put(null, "nullValue");

        // Integer key is found, but the String representation is not
        assertTrue(rawMap.containsKey(42));
        assertFalse(rawMap.containsKey("42"));

        // Null key handling – should be found if it was put
        assertTrue(rawMap.containsKey(null));
        // The string‑key map does not contain a null key
        assertFalse(stringMap.containsKey(null));
    }
}
