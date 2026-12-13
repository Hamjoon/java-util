package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code clear()} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_clear_13_SBTest {

    @Test
    public void testClear() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // providing a backing ConcurrentMap as required by the constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {
            // No additional behaviour required for the test.
        };

        // Populate the map with a few entries.
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Verify the map contains the expected number of entries.
        assertEquals("Map should contain three entries before clear()", 3, map.size());
        assertFalse("Map should not be empty before clear()", map.isEmpty());

        // Perform the clear operation.
        map.clear();

        // After clear, the map must be empty and size must be zero.
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Map size should be zero after clear()", 0, map.size());

        // All previously stored keys must now return null.
        assertNull("Key 'alpha' should return null after clear()", map.get("alpha"));
        assertNull("Key 'beta' should return null after clear()", map.get("beta"));
        assertNull("Key 'gamma' should return null after clear()", map.get("gamma"));

        // Calling clear on an already empty map must not throw and must leave the map empty.
        map.clear();
        assertTrue("Map should remain empty after second clear()", map.isEmpty());
        assertEquals("Map size should remain zero after second clear()", 0, map.size());
    }
}
