package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategy_put_3_SBUTest {

    @Test
    public void testPut() {
        // Create a cache with a tiny capacity so we can trigger LRU eviction easily.
        ThreadedLRUCacheStrategy<Integer, String> cache =
                new ThreadedLRUCacheStrategy<Integer, String>(1);

        // --------------------------------------------------------------------
        // 1. Put a brand‑new entry – should return null and increase size to 1.
        // --------------------------------------------------------------------
        String result1 = cache.put(1, "one");
        assertNull("First insertion of a new key must return null", result1);
        assertThat("Cache size after first insertion", cache.size(), is(1));
        assertThat("Value for key 1 must be present", cache.get(1), is("one"));

        // --------------------------------------------------------------------
        // 2. Put the same key again – should return the previous value.
        // --------------------------------------------------------------------
        String result2 = cache.put(1, "uno");
        assertThat("Re‑inserting an existing key must return the old value",
                result2, is("one"));
        assertThat("Cache size must stay at capacity after updating an existing key",
                cache.size(), is(1));
        assertThat("Updated value for key 1 must be stored", cache.get(1), is("uno"));

        // --------------------------------------------------------------------
        // 3. Insert a different key, causing the size to exceed capacity.
        //    The LRU entry (key 1) should be evicted and the new entry added.
        // --------------------------------------------------------------------
        String result3 = cache.put(2, "two");
        assertNull("Insertion of a new key that exceeds capacity must return null", result3);
        assertThat("Cache size after overflow insertion must stay at capacity", cache.size(), is(1));
        assertThat("Old key should have been evicted", cache.get(1), nullValue());
        assertThat("New key must be present", cache.get(2), is("two"));
    }
}
