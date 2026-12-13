package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.Map;

/**
 * Tests for {@link CompactMap#clear()}.
 */
public class CompactMap_clear_10_SUTest {

    @Test
    public void testClear() {
        // Create a map and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map is populated
        assertEquals("Map should contain 3 entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertThat(map.keySet(), Matchers.containsInAnyOrder("one", "two", "three"));
        assertThat(map.values(), Matchers.containsInAnyOrder(1, 2, 3));

        // Clear the map
        map.clear();

        // After clear the map must be empty
        assertEquals("Map size must be 0 after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertNull("Getting any key after clear should return null", map.get("one"));
        assertNull("Getting any key after clear should return null", map.get("two"));
        assertNull("Getting any key after clear should return null", map.get("three"));

        // The iterator should have no elements
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertFalse("Iterator should have no elements after clear", it.hasNext());

        // Calling clear on an already empty map must not throw and must keep it empty
        map.clear();
        assertEquals("Map size must remain 0 after second clear", 0, map.size());
        assertTrue("Map should still be empty after second clear", map.isEmpty());

        // After clear we should be able to add new entries normally
        map.put("four", 4);
        assertEquals("Map size should be 1 after adding a new entry", 1, map.size());
        assertEquals("Value for key 'four' must be 4", Integer.valueOf(4), map.get("four"));
    }
}
