package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_4_SBTest {

    @Test
    public void testPut() {
        // Create a map that can hold any type of key.
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();

        // 1. Put a String key in mixed case.
        Integer previous = map.put("TeStKey", 1);
        assertNull("First insertion should return null", previous);
        assertEquals(Integer.valueOf(1), map.get("testkey"));
        assertEquals(1, map.size());

        // 2. Put another entry with the same key but different case.
        previous = map.put("testkey", 2);
        assertEquals(Integer.valueOf(1), previous);
        // The value should be replaced and the map size unchanged.
        assertEquals(Integer.valueOf(2), map.get("TESTKEY"));
        assertEquals(1, map.size());

        // 3. Verify that a non‑String key is stored unchanged.
        previous = map.put(42, 99);
        assertNull("Non‑String key first insertion should return null", previous);
        assertEquals(Integer.valueOf(99), map.get(42));
        // Now the map should contain two distinct entries.
        assertEquals(2, map.size());

        // 4. Ensure that a different non‑String key does not interfere with case‑insensitivity.
        map.put(100L, 123);
        assertEquals(Integer.valueOf(123), map.get(100L));
        assertEquals(3, map.size());

        // 5. Confirm that retrieving with a different case for the String key still works.
        assertEquals(Integer.valueOf(2), map.get("TeStKeY"));
    }
}
