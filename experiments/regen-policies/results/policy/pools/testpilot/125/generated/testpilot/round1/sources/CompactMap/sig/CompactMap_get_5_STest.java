package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_get_5_STest {

    @Test
    public void testGet() {
        // Create a CompactMap and populate it with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null); // also test storing a null value

        // Verify that existing keys return the correct values
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that a key mapped to a null value returns null (but the key is present)
        assertNull(map.get("nullValue"));

        // Verify that a non‑existent key returns null
        assertNull(map.get("three"));

        // Verify that get(null) does not throw and simply returns null
        try {
            Object result = map.get(null);
            assertNull(result);
        } catch (Exception e) {
            fail("Calling get(null) threw an exception: " + e);
        }

        // Remove a key and ensure it is no longer retrievable
        map.remove("one");
        assertNull(map.get("one"));
    }
}
