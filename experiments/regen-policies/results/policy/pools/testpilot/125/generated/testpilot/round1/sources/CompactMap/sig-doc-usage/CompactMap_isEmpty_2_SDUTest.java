package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_2_SDUTest {

    @Test
    public void testIsEmpty() {
        // A newly created CompactMap must be empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("New map should be empty", map.isEmpty());

        // Adding a single entry makes it non‑empty
        map.put("one", 1);
        assertFalse("Map with an entry should not be empty", map.isEmpty());

        // Clearing the map returns it to the empty state
        map.clear();
        assertTrue("Map after clear should be empty", map.isEmpty());
    }
}
