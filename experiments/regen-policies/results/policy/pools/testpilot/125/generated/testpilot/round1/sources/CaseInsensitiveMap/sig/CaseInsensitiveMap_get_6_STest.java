package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_6_STest {

    @Test
    public void testGet() {
        // Create a case‑insensitive map and populate it with keys that differ only by case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 10);
        map.put("BETA", 20);
        map.put("Gamma", 30);
        // Verify that a null key is handled like a normal HashMap.
        map.put(null, 99);

        // Retrieval using different capitalisations should return the same values.
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(10), map.get("ALPHA"));
        assertEquals(Integer.valueOf(20), map.get("beta"));
        assertEquals(Integer.valueOf(20), map.get("BeTa"));
        assertEquals(Integer.valueOf(30), map.get("GAMMA"));

        // Retrieval of the null key.
        assertEquals(Integer.valueOf(99), map.get(null));

        // A key that was never added must return null.
        assertNull(map.get("delta"));
    }
}
