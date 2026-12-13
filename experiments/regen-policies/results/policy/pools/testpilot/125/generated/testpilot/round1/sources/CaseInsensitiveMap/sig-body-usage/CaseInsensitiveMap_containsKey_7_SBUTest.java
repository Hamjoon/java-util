package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_SBUTest {

    @Test
    public void testContainsKey() {
        // ----- String keys are case‑insensitive -----
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Hello", 10);
        ciMap.put("WORLD", 20);

        // Different casings should all be found
        assertTrue("Lower‑case key should be found", ciMap.containsKey("hello"));
        assertTrue("Mixed‑case key should be found", ciMap.containsKey("WoRlD"));
        assertTrue("Exact case should also be found", ciMap.containsKey("Hello"));

        // A key that was never added must return false
        assertFalse("Non‑existent key must return false", ciMap.containsKey("goodbye"));

        // ----- Non‑String keys are delegated directly -----
        // Use a raw map so we can store non‑String keys without generic warnings
        CaseInsensitiveMap rawMap = new CaseInsensitiveMap();
        rawMap.put(42, "answer");
        rawMap.put("FortyTwo", "stringKey");

        // Integer key works as‑is
        assertTrue("Integer key should be found", rawMap.containsKey(42));
        assertFalse("Different integer key should not be found", rawMap.containsKey(43));

        // String keys remain case‑insensitive even in a raw map
        assertTrue("Original case string key should be found", rawMap.containsKey("FortyTwo"));
        assertTrue("Different case string key should also be found", rawMap.containsKey("fortytwo"));
    }
}
