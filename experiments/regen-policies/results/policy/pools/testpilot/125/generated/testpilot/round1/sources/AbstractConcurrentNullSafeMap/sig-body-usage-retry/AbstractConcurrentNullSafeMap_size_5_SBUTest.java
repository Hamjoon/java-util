package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Test the {@code size()} implementation provided by {@link AbstractConcurrentNullSafeMap}.
 * Since {@code AbstractConcurrentNullSafeMap} is abstract we create an anonymous concrete
 * subclass that supplies a backing {@link ConcurrentHashMap}. This allows us to verify the
 * size‑related behavior without depending on any library‑specific concrete implementation.
 */
public class AbstractConcurrentNullSafeMap_size_5_SBUTest {

    @Test
    public void testSize() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            @Override
            protected java.util.concurrent.ConcurrentMap<String, Integer> createMap() {
                // Use a standard ConcurrentHashMap as the backing store.
                return new ConcurrentHashMap<>();
            }
        };

        // Initially the map should be empty.
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add a few entries and verify the size increments correctly.
        map.put("one", 1);
        assertEquals("Map should have size 1 after one insertion", 1, map.size());

        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should have size 3 after three insertions", 3, map.size());

        // Remove an entry and verify the size decrements.
        map.remove("two");
        assertEquals("Map should have size 2 after removing one entry", 2, map.size());

        // Clear the map and verify size returns to zero.
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}
