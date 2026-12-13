package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_clear_9_STest {

    @Test
    public void testClear() {
        // Create a CompactMap and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, 0); // CompactMap supports null keys

        // Verify initial state
        assertEquals("Map should contain 4 entries before clear", 4, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));
        assertEquals(Integer.valueOf(0), map.get(null));

        // Clear the map
        map.clear();

        // Verify that the map is now empty
        assertEquals("Map size should be 0 after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertNull("Getting any key should return null after clear", map.get("one"));
        assertNull("Getting null key should return null after clear", map.get(null));

        // Verify that iteration yields no elements
        assertFalse("Iterator should have no elements after clear", map.keySet().iterator().hasNext());
        assertFalse("Values collection should be empty after clear", map.values().iterator().hasNext());

        // Ensure the map can be reused after clear
        map.put("newKey", 42);
        assertEquals("Map should contain the newly added entry after clear", 1, map.size());
        assertEquals(Integer.valueOf(42), map.get("newKey"));
        assertFalse("Map should not be empty after adding new entry", map.isEmpty());

        // Additional sanity check using Hamcrest matcher
        assertThat("Key set should contain exactly the new key", map.keySet(),
                Matchers.containsInAnyOrder("newKey"));
    }
}
