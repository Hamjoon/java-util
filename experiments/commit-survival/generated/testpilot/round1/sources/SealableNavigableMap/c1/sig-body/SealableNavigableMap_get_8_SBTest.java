package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class SealableNavigableMap_get_8_SBTest {

    @Test
    public void testGet() {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Normal get – existing key
        assertEquals(Integer.valueOf(1), map.get("one"));
        // Normal get – another existing key
        assertEquals(Integer.valueOf(2), map.get("two"));
        // Normal get – missing key should return null
        assertNull(map.get("four"));

        // Seal the map – after sealing the map becomes read‑only,
        // but get() must still return the correct values.
        map.seal();

        // get() must still work after sealing
        assertEquals(Integer.valueOf(3), map.get("three"));
        assertNull(map.get("nonexistent"));

        // Verify that the map is indeed sealed by attempting a mutation
        try {
            map.put("five", 5);
            fail("Expected IllegalStateException when modifying a sealed map");
        } catch (IllegalStateException ignored) {
            // expected
        }
    }
}
