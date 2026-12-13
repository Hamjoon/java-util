package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_SBDTest {

    @Test
    public void testContainsKey() {
        // Create a CaseInsensitiveMap instance
        CaseInsensitiveMap<Object, Object> map = new CaseInsensitiveMap<>();

        // ---- String keys (case‑insensitive) ----
        map.put("Hello", "world");
        // Same key, different case – should be found
        assertTrue("containsKey should be true for different case", map.containsKey("hello"));
        assertTrue("containsKey should be true for upper case", map.containsKey("HELLO"));
        assertTrue("containsKey should be true for mixed case", map.containsKey("HeLLo"));
        // Different key – should not be found
        assertFalse("containsKey should be false for unrelated key", map.containsKey("hi"));

        // ---- Non‑String keys (exact match) ----
        Integer intKey = 123;
        map.put(intKey, "number");
        // Exact match
        assertTrue("containsKey should be true for the same Integer key", map.containsKey(123));
        // Different Integer instance but equal value – should be found
        assertTrue("containsKey should be true for equal Integer instance", map.containsKey(Integer.valueOf(123)));
        // Unrelated key – should not be found
        assertFalse("containsKey should be false for a different Integer key", map.containsKey(124));

        // ---- Null key handling ----
        map.put(null, "nullValue");
        assertTrue("containsKey should be true for null key", map.containsKey(null));
    }
}
