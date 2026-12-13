package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_2_SBTest {

    @Test
    public void testGet() {
        // Use a raw map so we can store non‑String keys as well.
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();

        // Populate with mixed‑case String keys and a non‑String key.
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put(123, 3);

        // Retrieval should be case‑insensitive for String keys.
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(1), map.get("KEYONE"));
        assertEquals(Integer.valueOf(2), map.get("keytwo"));
        assertEquals(Integer.valueOf(2), map.get("KeYtWo"));

        // Retrieval of a non‑String key should behave like a normal map.
        assertEquals(Integer.valueOf(3), map.get(123));

        // Missing keys (both String and non‑String) should return null.
        assertNull(map.get("missing"));
        assertNull(map.get(999));
    }
}
