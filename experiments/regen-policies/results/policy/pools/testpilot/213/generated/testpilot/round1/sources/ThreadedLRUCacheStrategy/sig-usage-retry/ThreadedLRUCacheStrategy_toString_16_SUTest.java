package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ThreadedLRUCacheStrategy#toString()} implementation.
 */
public class ThreadedLRUCacheStrategy_toString_16_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a cache with a known max size, a small concurrency level,
        // and a cleanup delay that satisfies the constructor's validation (>= 10 ms).
        int expectedMaxSize = 7;
        int concurrencyLevel = 2;
        long cleanupDelayMillis = 10L; // minimum allowed value

        ThreadedLRUCacheStrategy<Object, Object> cache =
                new ThreadedLRUCacheStrategy<>(expectedMaxSize, concurrencyLevel, cleanupDelayMillis);

        // Act: obtain the string representation.
        String representation = cache.toString();

        // Assert: basic sanity checks.
        assertNotNull("toString() must not return null", representation);
        assertFalse("toString() must not be empty", representation.trim().isEmpty());

        // The representation should contain the simple class name.
        assertThat("toString() should contain the class name",
                representation, Matchers.containsString("ThreadedLRUCacheStrategy"));

        // It should also contain the configured max size value.
        assertThat("toString() should contain the configured max size",
                representation, Matchers.containsString(String.valueOf(expectedMaxSize)));

        // Finally, verify that the format follows the typical cache‑toString pattern:
        // e.g., ThreadedLRUCacheStrategy[maxSize=7, size=0, hits=0, misses=0]
        assertThat("toString() should match the expected pattern",
                representation,
                Matchers.matchesPattern("ThreadedLRUCacheStrategy\\[.*\\]"));
    }
}
