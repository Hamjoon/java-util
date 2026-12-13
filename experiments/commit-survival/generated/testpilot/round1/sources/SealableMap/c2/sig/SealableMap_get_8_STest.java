package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_get_8_STest {

    @Test
    public void testGet() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Verify that get returns the correct value for an existing key
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that get returns null for a missing key
        assertNull(map.get("three"));

        // Seal the map – this should not affect read‑only operations like get
        map.seal();

        // After sealing, get should still return the correct values
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertNull(map.get("nonexistent"));
    }
}
