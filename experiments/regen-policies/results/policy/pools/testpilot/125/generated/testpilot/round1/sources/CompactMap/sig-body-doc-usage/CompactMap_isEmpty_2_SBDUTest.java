package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_2_SBDUTest {

    @Test
    public void testIsEmpty() {
        // A newly created CompactMap should be empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Map should be empty immediately after construction", map.isEmpty());

        // Adding a single entry makes it non‑empty
        map.put("key", 42);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Removing the entry returns it to the empty state
        map.remove("key");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Adding multiple entries and then clearing should also result in an empty map
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertFalse("Map should not be empty after adding multiple entries", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
