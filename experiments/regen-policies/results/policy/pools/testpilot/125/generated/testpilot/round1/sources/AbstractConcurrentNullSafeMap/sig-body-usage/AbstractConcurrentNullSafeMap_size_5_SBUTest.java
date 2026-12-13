package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_size_5_SBUTest {

    @Test
    public void testSize() {
        // The concrete implementation provided by the library that extends the abstract class.
        ConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeMap<>();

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
