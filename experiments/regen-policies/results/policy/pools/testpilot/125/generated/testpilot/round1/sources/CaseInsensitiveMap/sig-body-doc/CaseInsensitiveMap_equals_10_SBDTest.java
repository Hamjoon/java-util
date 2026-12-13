package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_equals_10_SBDTest {

    @Test
    public void testEquals() {
        // --- Setup maps -------------------------------------------------------
        CaseInsensitiveMap<String, String> map1 = new CaseInsensitiveMap<>();
        map1.put("Foo", "bar");
        map1.put("Baz", "qux");

        // Same entries, different key case
        CaseInsensitiveMap<String, String> map2 = new CaseInsensitiveMap<>();
        map2.put("foo", "bar");
        map2.put("BAZ", "qux");

        // Same keys, different value
        CaseInsensitiveMap<String, String> mapDiffValue = new CaseInsensitiveMap<>();
        mapDiffValue.put("foo", "different");
        mapDiffValue.put("baz", "qux");

        // Same entries plus an extra entry
        CaseInsensitiveMap<String, String> mapExtra = new CaseInsensitiveMap<>();
        mapExtra.putAll(map1);
        mapExtra.put("extra", "value");

        // A regular HashMap with matching keys (different case) and values
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("FOO", "bar");
        hashMap.put("baz", "qux");

        // --- Equality checks --------------------------------------------------
        // Reflexive
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Symmetric case‑insensitive equality with another CaseInsensitiveMap
        assertTrue("Maps with same entries but different key case must be equal", map1.equals(map2));
        assertTrue("Equality must be symmetric", map2.equals(map1));

        // Equality with a regular Map (case‑insensitive key handling)
        assertTrue("CaseInsensitiveMap must equal a regular Map with matching keys (ignoring case)", map1.equals(hashMap));
        assertTrue("Regular Map must equal CaseInsensitiveMap when keys match case‑insensitively", hashMap.equals(map1));

        // --- Inequality checks ------------------------------------------------
        // Different value for an existing key
        assertFalse("Maps differing by value must not be equal", map1.equals(mapDiffValue));

        // Extra key present in one map
        assertFalse("Maps with different sizes must not be equal", map1.equals(mapExtra));

        // Comparison with non‑Map object
        assertFalse("Map should not be equal to a non‑Map object", map1.equals("not a map"));

        // Comparison with null
        assertFalse("Map should not be equal to null", map1.equals(null));
    }
}
