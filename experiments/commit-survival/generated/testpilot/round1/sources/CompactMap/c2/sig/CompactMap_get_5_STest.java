package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_get_5_STest {

    @Test
    public void testGet() {
        // Create a CompactMap and populate it with a mix of values
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("present", 42);          // normal entry
        map.put("nullValue", null);      // entry whose value is null

        // 1. Retrieval of an existing key returns the correct value
        assertEquals(Integer.valueOf(42), map.get("present"));

        // 2. Retrieval of a key whose associated value is null returns null
        assertNull(map.get("nullValue"));

        // 3. Retrieval of a non‑existent key returns null
        assertNull(map.get("absent"));

        // 4. After removing a key, get should return null for that key
        map.remove("present");
        assertNull(map.get("present"));

        // 5. Passing an object of a different type as the key should also return null
        assertNull(map.get(123));
    }
}
