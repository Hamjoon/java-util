package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_3_SBDTest {

    @Test
    public void testIsEmpty() {
        // A newly created CompactMap should be empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("New map must be empty", map.isEmpty());

        // After adding an entry the map must no longer be empty
        map.put("key", 42);
        assertFalse("Map with one entry must not be empty", map.isEmpty());

        // Removing the entry (clear) should make the map empty again
        map.clear();
        assertTrue("Map after clear must be empty", map.isEmpty());
    }
}
