package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_clear_13_STest {

    @Test
    public void testClear() {
        // Create a concrete instance of the abstract class using an anonymous subclass
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {};

        // Populate the map with a couple of entries
        map.put("one", 1);
        map.put("two", 2);

        // Verify the map is populated as expected
        assertEquals(2, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Invoke clear() and verify the map is empty
        map.clear();
        assertEquals(0, map.size());
        assertFalse(map.containsKey("one"));
        assertFalse(map.containsKey("two"));
        assertNull(map.get("one"));
        assertNull(map.get("two"));

        // Calling clear() on an already‑empty map should leave it unchanged
        map.clear();
        assertEquals(0, map.size());
    }
}
