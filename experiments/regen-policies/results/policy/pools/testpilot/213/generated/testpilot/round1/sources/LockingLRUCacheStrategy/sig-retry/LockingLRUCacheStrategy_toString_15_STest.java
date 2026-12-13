package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the {@link LockingLRUCacheStrategy#toString()} implementation.
 */
public class LockingLRUCacheStrategy_toString_15_STest {

    @Test
    public void testToString() {
        // Arrange: create a small LRU cache strategy with the desired maximum size.
        int maxSize = 5;
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(maxSize);

        // Populate the cache so that internal state (size, hits, etc.) is non‑trivial.
        strategy.put("one", 1);
        strategy.put("two", 2);
        strategy.put("three", 3);

        // Act: obtain the string representation.
        String description = strategy.toString();

        // Assert: the description is non‑null and contains expected fragments.
        assertNotNull("toString() should never return null", description);
        // The class name should be part of the output.
        assertThat(description, containsString("LockingLRUCacheStrategy"));
        // The configured maximum size should be reflected.
        assertThat(description, containsString(String.valueOf(maxSize)));
        // The current size (3 entries) should be reflected as well.
        assertThat(description, containsString("3"));
    }
}
