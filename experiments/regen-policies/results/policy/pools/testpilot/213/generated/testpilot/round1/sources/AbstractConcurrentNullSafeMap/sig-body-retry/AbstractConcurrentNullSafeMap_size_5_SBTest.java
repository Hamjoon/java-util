package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code size()} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_size_5_SBTest {

    @Test
    public void testSize() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class requires a backing ConcurrentMap to be supplied via its constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {
                    // No additional implementation needed for this test.
                };

        // Initially the map should be empty.
        assertEquals("Map should be empty initially", 0, map.size());

        // Add a single entry and verify size.
        map.put("one", 1);
        assertEquals("Map should contain one entry after first put", 1, map.size());

        // Add a second entry and verify size.
        map.put("two", 2);
        assertEquals("Map should contain two entries after second put", 2, map.size());

        // Remove one entry and verify size decreases.
        map.remove("one");
        assertEquals("Map should contain one entry after removal", 1, map.size());

        // Clear the map and verify size returns to zero.
        map.clear();
        assertEquals("Map should be empty after clear", 0, map.size());
    }
}
