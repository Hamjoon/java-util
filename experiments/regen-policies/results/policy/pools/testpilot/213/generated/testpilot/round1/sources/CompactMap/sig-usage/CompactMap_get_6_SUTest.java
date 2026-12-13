package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_get_6_SUTest {

    @Test
    public void testGet() {
        // Create a CompactMap and populate it with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify that get returns the correct values for existing keys
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Verify that get returns null for a key that is not present
        assertNull(map.get("four"));

        // Verify that get returns null for a null key (CompactMap treats null as absent)
        assertNull(map.get(null));

        // Remove an entry and ensure get reflects the removal
        map.remove("two");
        assertNull(map.get("two"));
        // The other entries should remain unaffected
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(3), map.get("three"));
    }
}
