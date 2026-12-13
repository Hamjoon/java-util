package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_SBDUTest {

    @Test
    public void testContainsKey() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put("keyThree", 3);

        // Exact case – should be found
        assertTrue(map.containsKey("KeyOne"));
        assertTrue(map.containsKey("KEYTWO"));
        assertTrue(map.containsKey("keyThree"));

        // Different case – should still be found
        assertTrue(map.containsKey("keyone"));
        assertTrue(map.containsKey("kEyOnE"));
        assertTrue(map.containsKey("keytwo"));
        assertTrue(map.containsKey("KeYtWo"));
        assertTrue(map.containsKey("KEYTHREE"));
        assertTrue(map.containsKey("KeyThReE"));

        // Absent key – should not be found
        assertFalse(map.containsKey("KeyFour"));
        assertFalse(map.containsKey("anotherKey"));

        // Null handling – false unless a null entry was added
        assertFalse(map.containsKey(null));
        map.put(null, 99);
        assertTrue(map.containsKey(null));

        // Non‑String key – map only stores String keys, so should be false
        assertFalse(map.containsKey(123));
        assertFalse(map.containsKey(new Object()));
    }
}
