package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_clear_13_SUTest {

    @Test
    public void testClear() {
        // Concrete implementation of the abstract map – the class exists in the same package.
        // The concrete class provided by the library is ConcurrentNullSafeHashMap.
        ConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Populate the map with a few entries.
        map.put("one",   1);
        map.put("two",   2);
        map.put("three", 3);

        // Verify the map is non‑empty before the clear operation.
        assertEquals("Map should contain three entries before clear()", 3, map.size());
        assertFalse("Map should not be empty before clear()", map.isEmpty());

        // Perform the clear operation.
        map.clear();

        // After clear the map must be empty and size must be zero.
        assertEquals("Map size must be zero after clear()", 0, map.size());
        assertTrue("Map should be empty after clear()", map.isEmpty());

        // All previously stored keys must now return null.
        assertNull("Key 'one' must return null after clear()",   map.get("one"));
        assertNull("Key 'two' must return null after clear()",   map.get("two"));
        assertNull("Key 'three' must return null after clear()", map.get("three"));

        // Invoking clear on an already empty map must be a no‑op and must not throw.
        map.clear();
        assertEquals("Map size must remain zero after second clear()", 0, map.size());
        assertTrue("Map should still be empty after second clear()", map.isEmpty());
    }
}
