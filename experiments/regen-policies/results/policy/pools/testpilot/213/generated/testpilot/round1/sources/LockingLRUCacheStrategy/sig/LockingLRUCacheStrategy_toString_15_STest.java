package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link LockingLRUCacheStrategy#toString()} implementation.
 */
public class LockingLRUCacheStrategy_toString_15_STest {

    @Test
    public void testToString() {
        // Arrange: create a small LRU cache strategy with a backing map.
        ConcurrentHashMapNullSafe<String, Integer> backingMap = new ConcurrentHashMapNullSafe<>();
        int maxSize = 5;
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(backingMap, maxSize);

        // Populate the cache so that internal state (size, hits, etc.) is non‑trivial.
        strategy.put("one", 1);
        strategy.put("two", 2);
        strategy.put("three", 3);

        // Act: obtain the string representation.
        String description = strategy.toString();

        // Assert: the description is non‑null and contains expected fragments.
        assertNotNull("toString() should never return null", description);
        // The class name should be part of the output.
        assertThat(description, Matchers.containsString("LockingLRUCacheStrategy"));
        // The configured maximum size should be reflected.
        assertThat(description, Matchers.containsString(String.valueOf(maxSize)));
        // The current size (3 entries) should be reflected as well.
        assertThat(description, Matchers.containsString("3"));
    }
}
