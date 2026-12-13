package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_10_SBDUTest {

    @Test
    public void testClear() {
        // Arrange: create a map with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks
        assertEquals("Map should contain 3 entries before clear", 3, map.size());
        assertTrue("Map should contain key \"one\" before clear", map.containsKey("one"));
        assertTrue("Map should contain key \"two\" before clear", map.containsKey("two"));
        assertTrue("Map should contain key \"three\" before clear", map.containsKey("three"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and behaves like a fresh instance
        assertEquals("Map size should be 0 after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertFalse("Map should not contain any previous keys after clear", map.containsKey("one"));
        assertFalse("Map should not contain any previous keys after clear", map.containsKey("two"));
        assertFalse("Map should not contain any previous keys after clear", map.containsKey("three"));

        // Additional check: map can be reused after clear
        map.put("four", 4);
        assertEquals("Map size should be 1 after adding a new entry post‑clear", 1, map.size());
        assertTrue("Map should contain the newly added key after clear", map.containsKey("four"));
        assertEquals("Value associated with \"four\" should be correct", Integer.valueOf(4), map.get("four"));
    }
}
