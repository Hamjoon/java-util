package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SBDTest {

    @Test
    public void testRemove() {
        // ----- Setup a map with String keys (case‑insensitive) -----
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put("keyThree", 3);

        // ----- Remove using a different case, matching value -----
        boolean removed = map.remove("keyone", 1);
        assertTrue("Removal should succeed for case‑insensitive key with matching value", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("KeyOne"));

        // ----- Attempt removal with correct key but wrong value -----
        boolean notRemoved = map.remove("KEYTWO", 99);
        assertFalse("Removal should fail when the supplied value does not match", notRemoved);
        assertTrue("Map should still contain the key when removal fails", map.containsKey("KEYTWO"));

        // ----- Verify non‑String keys are handled normally -----
        CaseInsensitiveMap<Object, String> mixedMap = new CaseInsensitiveMap<>();
        Integer intKey = 42;
        mixedMap.put(intKey, "answer");
        boolean intRemoved = mixedMap.remove(intKey, "answer");
        assertTrue("Removal should succeed for a non‑String key with matching value", intRemoved);
        assertFalse("Map should no longer contain the integer key", mixedMap.containsKey(intKey));

        // ----- Remove an entry whose value is null (case‑insensitive key) -----
        map.put("NullVal", null);
        boolean nullRemoved = map.remove("nullval", null);
        assertTrue("Removal should succeed when value is null and key matches case‑insensitively", nullRemoved);
        assertFalse("Map should no longer contain the key with a null value", map.containsKey("NullVal"));
    }
}
