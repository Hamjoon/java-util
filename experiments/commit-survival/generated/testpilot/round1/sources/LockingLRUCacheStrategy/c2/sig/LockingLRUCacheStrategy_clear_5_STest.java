package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code clear()} method of {@link LockingLRUCacheStrategy}.
 */
public class LockingLRUCacheStrategy_clear_5_STest {

    @Test
    public void testClear() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that the entries are present.
        assertThat(cache.size(), Matchers.is(3));
        assertThat(cache.get("one"),   Matchers.is(1));
        assertThat(cache.get("two"),   Matchers.is(2));
        assertThat(cache.get("three"), Matchers.is(3));

        // Clear the cache.
        cache.clear();

        // After clearing, the cache should be empty and return null for any key.
        assertThat(cache.size(), Matchers.is(0));
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // The cache should still be usable after a clear.
        cache.put("four", 4);
        assertThat(cache.size(), Matchers.is(1));
        assertThat(cache.get("four"), Matchers.is(4));
    }
}
