package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@link AbstractConcurrentNullSafeMap#clear()} method.
 */
public class AbstractConcurrentNullSafeMap_clear_13_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that supplies a backing {@link ConcurrentHashMap} via the required constructor.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Verifies that {@code clear()} removes all entries from the map and leaves it empty.
     */
    @Test
    public void testClear() {
        // Create a concrete instance of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestMap();

        // Populate the map with a few entries.
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map contains the expected number of entries.
        assertEquals("Map should contain 3 entries before clear()", 3, map.size());
        assertFalse("Map should not be empty before clear()", map.isEmpty());

        // Perform the clear operation.
        map.clear();

        // After clear, the map must be empty and size must be zero.
        assertEquals("Map size should be 0 after clear()", 0, map.size());
        assertTrue("Map should be empty after clear()", map.isEmpty());

        // Accessing any previously stored key must now return null.
        assertNull("Value for key 'one' should be null after clear()", map.get("one"));
        assertNull("Value for key 'two' should be null after clear()", map.get("two"));
        assertNull("Value for key 'three' should be null after clear()", map.get("three"));

        // Calling clear on an already empty map must not throw an exception and must keep it empty.
        map.clear();
        assertEquals("Map size should remain 0 after second clear()", 0, map.size());
        assertTrue("Map should still be empty after second clear()", map.isEmpty());
    }
}
