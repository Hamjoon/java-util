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
        map.put(null, 0); // CompactMap supports null keys (as HashMap does)

        // Verify that get returns the correct values for existing keys
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(0), map.get(null));

        // Verify that get returns null for a key that is not present
        assertNull(map.get("three"));

        // Verify that get with a key of an incompatible type returns null
        assertNull(map.get(123));

        // Ensure that calling get does not modify the map's size
        int sizeBefore = map.size();
        map.get("one");
        map.get("nonexistent");
        assertEquals(sizeBefore, map.size());

        // Verify that the map still contains the original entries after get calls
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey(null));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(0), map.get(null));
    }
}
