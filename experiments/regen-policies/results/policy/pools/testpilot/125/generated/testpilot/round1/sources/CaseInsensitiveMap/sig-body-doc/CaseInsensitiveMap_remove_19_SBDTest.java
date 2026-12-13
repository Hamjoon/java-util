package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SBDTest {

    @Test
    public void testRemove() {
        // --- String key, case‑insensitive removal ---
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("TestKey", 100);
        map.put("AnotherKey", 200);

        // removal succeeds when key matches case‑insensitively and value matches
        assertTrue(map.remove("testkey", 100));
        assertFalse(map.containsKey("TestKey"));

        // removal fails when the entry is no longer present
        assertFalse(map.remove("testkey", 100));

        // removal fails when value does not match, even if key matches case‑insensitively
        map.put("CaseKey", 300);
        assertFalse(map.remove("casekey", 999));
        assertTrue(map.containsKey("CaseKey"));

        // --- Non‑String key, normal removal semantics ---
        CaseInsensitiveMap<Object, String> map2 = new CaseInsensitiveMap<>();
        map2.put(42, "answer");

        // removal succeeds with exact key/value match
        assertTrue(map2.remove(42, "answer"));
        assertFalse(map2.containsKey(42));

        // removal fails when value does not match
        map2.put(99, "ninety‑nine");
        assertFalse(map2.remove(99, "wrong"));
        assertTrue(map2.containsKey(99));
    }
}
