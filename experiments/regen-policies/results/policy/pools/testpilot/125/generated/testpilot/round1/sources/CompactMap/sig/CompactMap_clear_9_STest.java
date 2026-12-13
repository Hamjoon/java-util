package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_clear_9_STest {

    @Test
    public void testClear() {
        // Create a new CompactMap and verify it starts empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Map should be empty initially", map.isEmpty());
        assertEquals("Initial size should be 0", 0, map.size());

        // Populate the map with several entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size after puts should be 3", 3, map.size());
        assertFalse("Map should not be empty after puts", map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Invoke clear and verify the map is empty again
        map.clear();
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size should be 0 after clear", 0, map.size());
        assertNull("Getting a removed key should return null", map.get("one"));
        assertNull("Getting a removed key should return null", map.get("two"));
        assertNull("Getting a removed key should return null", map.get("three"));

        // Ensure the entry set iterator reports no elements
        assertFalse("Iterator should have no elements after clear", map.entrySet().iterator().hasNext());

        // Calling clear on an already empty map should be a no‑op and not throw
        map.clear();
        assertTrue("Map should remain empty after second clear", map.isEmpty());

        // Verify the map can be reused after being cleared
        map.put("four", 4);
        assertEquals("Size should be 1 after re‑adding", 1, map.size());
        assertEquals(Integer.valueOf(4), map.get("four"));
    }
}
