package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_clear_13_SUTest {

    @Test
    public void testClear() {
        // Arrange: create a concrete instance of the abstract map and populate it
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and all previous keys return null
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size should be zero after clear", 0, map.size());
        assertNull("Key 'one' should return null after clear", map.get("one"));
        assertNull("Key 'two' should return null after clear", map.get("two"));
        assertNull("Key 'three' should return null after clear", map.get("three"));

        // Act again: clear an already empty map (should be a no‑op and not throw)
        map.clear();

        // Assert: still empty
        assertTrue("Map should remain empty after second clear", map.isEmpty());
        assertEquals("Size should remain zero after second clear", 0, map.size());
    }
}
