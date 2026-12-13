package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#clear()}.
 */
public class CompactMap_clear_10_SDUTest {

    @Test
    public void testClear() {
        // Arrange: create a map and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertTrue("Map should contain key 'two' before clear", map.containsKey("two"));
        assertEquals("Value for key 'three' should be 3 before clear", Integer.valueOf(3), map.get("three"));

        // Act: clear the map
        map.clear();

        // Assert: map is now empty and behaves as a fresh instance
        assertEquals("Map size should be zero after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertFalse("Map should not contain any previous keys after clear", map.containsKey("one"));
        assertNull("Getting a previous key should return null after clear", map.get("two"));

        // Verify that the map can be reused after clear
        map.put("four", 4);
        assertEquals("Map size should be one after adding a new entry post‑clear", 1, map.size());
        assertTrue("Map should contain the newly added key after clear", map.containsKey("four"));
        assertEquals("Value for newly added key should be correct", Integer.valueOf(4), map.get("four"));

        // Additional sanity: clearing an already empty map should not cause errors
        map.clear();
        assertEquals("Clearing an already empty map should leave size at zero", 0, map.size());
        assertTrue("Map should remain empty after second clear", map.isEmpty());
    }
}
