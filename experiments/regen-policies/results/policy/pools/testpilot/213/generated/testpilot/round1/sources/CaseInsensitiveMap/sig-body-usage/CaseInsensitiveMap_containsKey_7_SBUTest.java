package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_SBUTest {

    @Test
    public void testContainsKey() {
        // Create a CaseInsensitiveMap and populate it with mixed‑case String keys
        // as well as a non‑String key to verify that only String keys are case‑insensitive.
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put("Hello", "world");
        map.put("TeSt", "case");
        map.put(42, "answer");   // non‑String key

        // Exact case matches
        assertTrue("Exact case key should be found", map.containsKey("Hello"));
        assertTrue("Exact case key should be found", map.containsKey("TeSt"));

        // Different case matches for String keys
        assertTrue("Different case should be found (lower)", map.containsKey("hello"));
        assertTrue("Different case should be found (upper)", map.containsKey("HELLO"));
        assertTrue("Different case should be found (lower)", map.containsKey("test"));
        assertTrue("Different case should be found (upper)", map.containsKey("TEST"));

        // Keys that were never added must not be reported as present
        assertFalse("Missing key must return false", map.containsKey("missing"));
        assertFalse("Missing key with different case must return false", map.containsKey("MiSsInG"));

        // Null handling – map does not contain a null key unless explicitly added
        assertFalse("Null key should return false when not present", map.containsKey(null));

        // Non‑String key handling – the map stores the key unchanged,
        // so containsKey must work with the exact same object/value.
        assertTrue("Exact non‑String key should be found", map.containsKey(42));
        // A different object that is equal but of a different type should not match
        assertFalse("Different type even if equal value must return false", map.containsKey(42L));
    }
}
