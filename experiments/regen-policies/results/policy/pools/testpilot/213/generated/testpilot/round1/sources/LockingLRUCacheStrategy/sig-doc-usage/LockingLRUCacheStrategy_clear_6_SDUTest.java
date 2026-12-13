package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link LockingLRUCacheStrategy#clear()} method.
 */
public class LockingLRUCacheStrategy_clear_6_SDUTest {

    @Test
    public void testClear() {
        // Create a cache with a modest maximum size.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache with a few entries.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify that the entries are present.
        assertThat(cache.size(), Matchers.is(3));
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Invoke clear() – all mappings should be removed.
        cache.clear();

        // The cache should now be empty.
        assertThat(cache.size(), Matchers.is(0));
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));
    }
}
