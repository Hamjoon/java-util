package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_3_SBDUTest {

    @Test
    public void testIsEmpty() {
        // A newly created CompactMap must be empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("New map should be empty", map.isEmpty());

        // After adding an entry it must report non‑empty
        map.put("key", 42);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // Removing the entry should bring it back to empty state
        map.remove("key");
        assertTrue("Map after removing the only entry should be empty", map.isEmpty());

        // Adding again and then clearing should also result in empty
        map.put("another", 99);
        assertFalse("Map with a new entry should not be empty", map.isEmpty());
        map.clear();
        assertTrue("Map after clear() should be empty", map.isEmpty());
    }
}
