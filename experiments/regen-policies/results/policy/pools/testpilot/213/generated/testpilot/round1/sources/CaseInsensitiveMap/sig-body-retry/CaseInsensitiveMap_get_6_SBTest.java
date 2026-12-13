package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveMap_get_6_SBTest {

    @Test
    public void testGet() {
        // Create a CaseInsensitiveMap and populate it with mixed‑case keys.
        // The map is declared with Object as the key type so it can hold both
        // String keys (which are handled case‑insensitively) and non‑String keys.
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();

        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");
        map.put("MiXeD", "value3");

        // Retrieval with exact case
        assertEquals("value1", map.get("KeyOne"));
        assertEquals("value2", map.get("KEYTWO"));
        assertEquals("value3", map.get("MiXeD"));

        // Retrieval with different case – should be case‑insensitive
        assertEquals("value1", map.get("keyone"));
        assertEquals("value2", map.get("keytwo"));
        assertEquals("value3", map.get("mixed"));
        assertEquals("value1", map.get("KeYOnE"));
        assertEquals("value2", map.get("kEyTwO"));
        assertEquals("value3", map.get("MiXeD")); // same as original, just sanity

        // Retrieval of a non‑existent key should return null
        assertNull(map.get("nonexistent"));

        // Retrieval with null key – expected to be null (no NPE)
        assertNull(map.get(null));

        // Retrieval with a non‑String key – should also return null because conversion
        // will not match any stored key
        Integer intKey = 42;
        map.put(intKey, "intValue");
        assertEquals("intValue", map.get(intKey)); // direct match works
        assertNull(map.get("42")); // string "42" does not match integer key
    }
}
