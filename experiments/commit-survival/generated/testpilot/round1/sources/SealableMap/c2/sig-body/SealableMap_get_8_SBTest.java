package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_get_8_SBTest {

    @Test
    public void testGet() {
        // Create a fresh SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put(null, 99); // verify that null keys are handled

        // Normal get operations before sealing
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(99), map.get(null));
        assertNull("Missing key should return null", map.get("three"));

        // Seal the map – after sealing the map becomes read‑only,
        // but get() must continue to work unchanged.
        map.seal();

        // Verify that get still returns the same values after sealing
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(99), map.get(null));
        assertNull("Missing key should still return null after seal", map.get("three"));
    }
}
