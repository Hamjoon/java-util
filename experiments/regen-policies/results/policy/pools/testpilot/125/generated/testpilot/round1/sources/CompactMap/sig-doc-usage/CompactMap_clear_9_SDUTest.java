package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_9_SDUTest {

    @Test
    public void testClear() {
        // Create a map and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map is populated
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertTrue("Key 'one' should be present", map.containsKey("one"));
        assertEquals("Value for 'two' should be 2", Integer.valueOf(2), map.get("two"));

        // Clear the map
        map.clear();

        // After clear the map must be empty
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size must be zero after clear", 0, map.size());
        assertFalse("Key 'one' must not be present after clear", map.containsKey("one"));
        assertNull("Getting any key after clear should return null", map.get("three"));

        // Clear on an already empty map should remain empty and not throw
        map.clear();
        assertTrue("Map should stay empty after second clear", map.isEmpty());

        // Verify the map can be reused after clear
        map.put("four", 4);
        assertEquals("Size should be 1 after adding a new entry", 1, map.size());
        assertTrue("New key should be present", map.containsKey("four"));
        assertEquals("Value for new key should be correct", Integer.valueOf(4), map.get("four"));
    }
}
