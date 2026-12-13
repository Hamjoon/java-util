package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link LockingLRUCacheStrategy}.
 *
 * The current {@code toString()} implementation of {@link LockingLRUCacheStrategy}
 * returns a simple representation of the cache contents – an empty map ("{}")
 * when the cache is newly created.  This test verifies that behaviour.
 */
public class LockingLRUCacheStrategy_toString_15_SUTest {

    @Test
    public void testToString() {
        // Create a cache with a modest maximum size.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // The cache should be usable without any prior puts.
        String description = cache.toString();

        // Basic sanity checks: non‑null and reflects an empty cache.
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should represent an empty cache",
                description, Matchers.equalTo("{}"));
    }
}
