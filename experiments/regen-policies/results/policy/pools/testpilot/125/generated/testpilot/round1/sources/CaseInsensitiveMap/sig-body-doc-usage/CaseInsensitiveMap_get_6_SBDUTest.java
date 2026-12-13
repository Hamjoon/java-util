package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class CaseInsensitiveMap_get_6_SBDUTest {

    @Test
    public void testGet() {
        // ----- Basic case‑insensitive behavior -----
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Different capitalisations must return the same value
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(1), map.get("ONE"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(2), map.get("Two"));
        assertEquals(Integer.valueOf(3), map.get("THREE"));

        // Missing key should return null
        assertNull(map.get("four"));

        // ----- Non‑String keys are delegated unchanged -----
        CaseInsensitiveMap<Object, String> mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put("Key", "value");
        mixedMap.put(42, "answer");

        // String key is still case‑insensitive
        assertEquals("value", mixedMap.get("key"));
        // Non‑String key must be retrieved with the exact same object
        assertEquals("answer", mixedMap.get(42));
        // A different object (even if its toString matches) must not match
        assertNull(mixedMap.get("42"));

        // ----- Construction from an existing map preserves case‑insensitivity -----
        Map<String, Integer> source = new HashMap<>();
        source.put("Name", 10);
        source.put("AGE", 20);
        CaseInsensitiveMap<String, Integer> copy = new CaseInsensitiveMap<>(source);

        assertEquals(Integer.valueOf(10), copy.get("name"));
        assertEquals(Integer.valueOf(20), copy.get("age"));
    }
}
