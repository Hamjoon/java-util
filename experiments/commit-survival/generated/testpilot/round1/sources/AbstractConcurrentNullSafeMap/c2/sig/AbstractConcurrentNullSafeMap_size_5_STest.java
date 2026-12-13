package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code size()} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_size_5_STest {

    @Test
    public void testSize() {
        // Create a minimal concrete subclass that supplies the required delegate map.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

            @Override
            protected ConcurrentMap<String, Integer> getDelegate() {
                return delegate;
            }
        };

        // Initially the map should be empty.
        assertEquals("Size should be 0 for a newly created map", 0, map.size());

        // Add a couple of entries and verify the size updates accordingly.
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Size should reflect the number of entries added", 2, map.size());

        // Remove one entry and verify the size decreases.
        map.remove("one");
        assertEquals("Size should decrement after removal", 1, map.size());

        // Clear the map and ensure size returns to zero.
        map.clear();
        assertEquals("Size should be 0 after clear()", 0, map.size());
    }
}
