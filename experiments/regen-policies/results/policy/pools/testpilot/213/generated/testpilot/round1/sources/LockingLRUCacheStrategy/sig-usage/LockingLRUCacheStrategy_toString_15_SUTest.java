package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link LockingLRUCacheStrategy}.
 */
public class LockingLRUCacheStrategy_toString_15_SUTest {

    @Test
    public void testToString() {
        // Create a cache with a modest maximum size.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // The cache should be usable without any prior puts.
        String description = cache.toString();

        // Basic sanity checks: non‑null and contains the class name.
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the simple class name",
                description, Matchers.containsString("LockingLRUCacheStrategy"));

        // The description should also reflect the configured max size (if the implementation includes it).
        // This check is tolerant – it only asserts that the numeric value appears somewhere.
        assertThat("toString() should mention the configured max size",
                description, Matchers.containsString("5"));
    }
}
