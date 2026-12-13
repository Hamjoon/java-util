package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;   // concrete implementation
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_clear_13_SBUTest {

    @Test
    public void testClear() {
        // Use a concrete implementation of the abstract class
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeMap<>();

        // Populate the map
        map.put("first", 1);
        map.put("second", 2);
        assertEquals("Map should contain two entries before clear", 2, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());

        // Clear the map
        map.clear();

        // Verify that the map is empty after clear
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Map size should be zero after clear", 0, map.size());

        // Verify that the map can be reused after clear
        map.put("third", 3);
        assertEquals("Map should contain one entry after re‑adding", 1, map.size());
        assertEquals("Value for key 'third' should be 3", Integer.valueOf(3), map.get("third"));
    }
}
