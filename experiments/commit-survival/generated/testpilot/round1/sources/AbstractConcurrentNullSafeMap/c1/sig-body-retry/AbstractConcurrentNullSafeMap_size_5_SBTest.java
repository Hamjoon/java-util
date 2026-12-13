package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code size()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_size_5_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as its backing store.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        public TestMap() {
            // AbstractConcurrentNullSafeMap requires a ConcurrentMap in its constructor.
            // We provide a ConcurrentHashMap instance and cast it to the raw type expected.
            super((ConcurrentMap) new ConcurrentHashMap<String, Integer>());
        }

        // No additional implementation is needed for this test.
    }

    @Test
    public void testSize() {
        TestMap map = new TestMap();

        // Initially the map should be empty.
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add a single entry and verify size.
        map.put("one", 1);
        assertEquals("Map should have size 1 after one insertion", 1, map.size());

        // Add more entries.
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should have size 3 after three insertions", 3, map.size());

        // Remove an entry and verify size decreases.
        map.remove("two");
        assertEquals("Map should have size 2 after removing one entry", 2, map.size());

        // Clear the map and verify size returns to zero.
        map.clear();
        assertEquals("Map should have size 0 after clear()", 0, map.size());
    }
}
