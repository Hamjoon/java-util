package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_get_5_SUTest {

    @Test
    public void testGet() {
        // Create a CompactMap and populate it with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, 0);          // CompactMap permits a null key (behaviour mirrors java.util.Map)

        // Verify that get returns the correct values for existing keys
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));
        assertEquals(Integer.valueOf(0), map.get(null));

        // Verify that get returns null for a key that is not present
        assertNull(map.get("four"));

        // Verify that a key that was added with a null value returns null,
        // but the map still reports the key as present via containsKey
        map.put("nullValue", null);
        assertNull(map.get("nullValue"));
        assertTrue(map.containsKey("nullValue"));
    }
}
