package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SBTest {

    @Test
    public void testRemove() {
        // ----- String key, case‑insensitive removal -----
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 1);
        ciMap.put("KeyTwo", 2);

        // removal succeeds when key matches case‑insensitively and value matches
        assertTrue("Should remove entry with case‑insensitive key and matching value",
                ciMap.remove("keyone", 1));
        assertFalse("KeyOne should no longer be present after removal",
                ciMap.containsKey("KeyOne"));

        // removal fails when value does not match (even though key matches)
        assertFalse("Should not remove when value does not match",
                ciMap.remove("KEYTWO", 99));
        assertTrue("KeyTwo must still be present after failed removal",
                ciMap.containsKey("KeyTwo"));

        // ----- Non‑String key, direct delegation -----
        CaseInsensitiveMap<Object, String> objMap = new CaseInsensitiveMap<>();
        objMap.put(123, "abc");

        // removal succeeds for exact non‑String key/value pair
        assertTrue("Should remove entry with non‑String key when value matches",
                objMap.remove(123, "abc"));
        assertFalse("Integer key 123 should be gone after removal",
                objMap.containsKey(123));

        // removal fails when value does not match
        objMap.put(456, "def");
        assertFalse("Should not remove when non‑String key value mismatches",
                objMap.remove(456, "xyz"));
        assertTrue("Integer key 456 must still be present after failed removal",
                objMap.containsKey(456));
    }
}
