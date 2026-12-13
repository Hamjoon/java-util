package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_2_STest {

    @Test
    public void testGet() {
        // Create a CaseInsensitiveMap that accepts Object keys and Integer values
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();

        // Populate the map with String keys in mixed case
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put("kEyThReE", 3);

        // Verify that retrieval is case‑insensitive
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(2), map.get("keytwo"));
        assertEquals(Integer.valueOf(3), map.get("KEYTHREE"));
        assertEquals(Integer.valueOf(3), map.get("KeYtHrEe"));

        // Verify that a non‑existent key returns null
        assertNull(map.get("nonexistent"));

        // Verify that a null key returns null (the map does not store a null key)
        assertNull(map.get(null));

        // Verify that non‑String keys are handled normally (case‑insensitivity does not apply)
        map.put(100, 4);
        map.put(200L, 5);
        assertEquals(Integer.valueOf(4), map.get(100));
        assertEquals(Integer.valueOf(5), map.get(200L));

        // Ensure that a different object that is equal to an existing key works as expected
        String anotherKey = new String("KEYONE"); // different instance, same characters
        assertEquals(Integer.valueOf(1), map.get(anotherKey));
    }
}
