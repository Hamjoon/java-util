package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a new CompactMap and verify it reports empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Newly created map should be empty", map.isEmpty());

        // Add an entry and verify it is no longer empty
        map.put("key", 42);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // Remove the entry via clear() and verify it is empty again
        map.clear();
        assertTrue("Map after clear() should be empty", map.isEmpty());
    }
}
