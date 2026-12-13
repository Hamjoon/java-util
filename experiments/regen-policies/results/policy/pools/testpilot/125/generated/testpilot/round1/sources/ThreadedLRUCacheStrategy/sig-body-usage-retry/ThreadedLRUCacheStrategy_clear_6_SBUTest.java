package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ThreadedLRUCacheStrategy#clear()} method.
 */
public class ThreadedLRUCacheStrategy_clear_6_SBUTest {

    @Test
    public void testClear() {
        // The ThreadedLRUCacheStrategy requires a maximum size in its constructor.
        // Use a small size sufficient for the test.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

        // Populate the cache with a couple of entries
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that the entries are present
        assertThat(cache.size(), Matchers.is(2));
        assertEquals(Integer.valueOf(1), cache.get("first"));
        assertEquals(Integer.valueOf(2), cache.get("second"));

        // Invoke the method under test
        cache.clear();

        // After clear, the cache should be empty and lookups should return null
        assertThat(cache.size(), Matchers.is(0));
        assertNull(cache.get("first"));
        assertNull(cache.get("second"));
    }
}
