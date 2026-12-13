package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code size()} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The test creates a mock of the abstract class that delegates to real methods,
 * injects a real {@link ConcurrentHashMap} into the private {@code internalMap}
 * field via reflection, and then verifies that {@code size()} reflects the
 * actual number of entries.
 */
public class AbstractConcurrentNullSafeMap_size_5_SBTest {

    @Test
    public void testSize() {
        // Create a mock that calls real methods for non‑stubbed invocations
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, Integer> map =
                (AbstractConcurrentNullSafeMap<String, Integer>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Prepare a real internal map and inject it via reflection
        ConcurrentHashMap<String, Integer> internal = new ConcurrentHashMap<>();
        try {
            Field internalMapField = AbstractConcurrentNullSafeMap.class
                    .getDeclaredField("internalMap");
            internalMapField.setAccessible(true);
            internalMapField.set(map, internal);
        } catch (Exception e) {
            fail("Failed to inject internal map via reflection: " + e);
        }

        // Initially the map should be empty
        assertEquals("Size should be 0 for a newly created map", 0, map.size());

        // Add entries and verify size updates correctly
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Size should reflect two inserted entries", 2, map.size());

        // Remove an entry and verify size decrements
        map.remove("one");
        assertEquals("Size should reflect one remaining entry after removal", 1, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Size should be 0 after clearing the map", 0, map.size());
    }
}
