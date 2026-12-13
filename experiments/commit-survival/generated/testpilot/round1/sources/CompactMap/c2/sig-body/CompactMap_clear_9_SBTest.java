package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_clear_9_SBTest {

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

        // Clear the map and verify it is empty again
        map.clear();
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size after clear should be 0", 0, map.size());
        assertNull("Key 'one' should be absent after clear", map.get("one"));
        assertNull("Key 'two' should be absent after clear", map.get("two"));
        assertNull("Key 'three' should be absent after clear", map.get("three"));

        // Verify the map can be reused after a clear
        map.put("four", 4);
        assertEquals("Size after re‑adding should be 1", 1, map.size());
        assertEquals(Integer.valueOf(4), map.get("four"));
        assertFalse("Map should not be empty after re‑adding", map.isEmpty());

        // Clear again (now on a map with a single entry) and verify emptiness
        map.clear();
        assertTrue("Map should be empty after second clear", map.isEmpty());
        assertEquals("Size after second clear should be 0", 0, map.size());
    }
}
