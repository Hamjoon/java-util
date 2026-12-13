package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategy_put_2_SBTest {

    @Test
    public void testPut() {
        // Create a real cache with a small capacity so we can trigger LRU eviction.
        // The constructor expects a capacity and a cleanup delay (in milliseconds).
        // A delay of 0 means cleanup can happen immediately when needed.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 0L);

        // 1. Inserting a new key should return null.
        Integer r1 = cache.put("A", 1);
        assertNull("First insertion of a new key must return null", r1);

        // 2. Inserting another new key should also return null.
        Integer r2 = cache.put("B", 2);
        assertNull("Second insertion of a new key must return null", r2);

        // 3. Inserting a key that already exists should return the previous value.
        Integer r3 = cache.put("A", 10);
        assertEquals("Replacing an existing key must return the old value", Integer.valueOf(1), r3);

        // 4. Adding a third distinct key exceeds the capacity, causing LRU eviction.
        Integer r4 = cache.put("C", 3);
        assertNull("Insertion of a new key beyond capacity returns null", r4);

        // Verify the state of the cache after the overflow.
        // The least‑recently‑used entry ("B") should have been evicted.
        assertThat(cache.get("A"), is(10));
        assertThat(cache.get("B"), nullValue());
        assertThat(cache.get("C"), is(3));
    }
}
