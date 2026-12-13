package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Map;

/**
 * Tests for {@link CompactMap#clear()}.
 */
public class CompactMap_clear_10_STest {

    @Test
    public void testClear() {
        // Create a CompactMap and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify initial state
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Clear the map
        map.clear();

        // Verify that the map is now empty
        assertEquals("Map size should be zero after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertNull("Getting any key after clear should return null", map.get("one"));
        assertNull("Getting any key after clear should return null", map.get("two"));
        assertNull("Getting any key after clear should return null", map.get("three"));

        // Verify that the collections view are empty
        assertTrue("keySet should be empty after clear", map.keySet().isEmpty());
        assertTrue("values should be empty after clear", map.values().isEmpty());
        assertTrue("entrySet should be empty after clear", map.entrySet().isEmpty());

        // Verify that iterator over entrySet has no elements
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertFalse("Iterator should have no next element after clear", it.hasNext());

        // Ensure the map can be reused after clear
        map.put("four", 4);
        map.put("five", 5);
        assertEquals("Map should contain two entries after re‑adding", 2, map.size());
        assertEquals(Integer.valueOf(4), map.get("four"));
        assertEquals(Integer.valueOf(5), map.get("five"));
        assertTrue("Map should not be empty after re‑adding entries", map.containsKey("four"));
        assertTrue("Map should not be empty after re‑adding entries", map.containsKey("five"));
    }
}
