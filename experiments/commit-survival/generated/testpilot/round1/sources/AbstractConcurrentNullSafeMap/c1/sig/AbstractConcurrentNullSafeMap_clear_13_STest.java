package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_clear_13_STest {

    @Test
    public void testClear() {
        // Use the concrete implementation provided by the library
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Populate the map with a few entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map is populated
        assertEquals(3, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("three"));

        // Clear the map
        map.clear();

        // After clear the map must be empty
        assertEquals(0, map.size());
        assertFalse(map.containsKey("one"));
        assertFalse(map.containsKey("two"));
        assertFalse(map.containsKey("three"));
        assertNull(map.get("one"));
        assertNull(map.get("two"));
        assertNull(map.get("three"));
    }
}
