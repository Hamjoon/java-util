package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link LockingLRUCacheStrategy#putAll(java.util.Map)}.
 */
public class LockingLRUCacheStrategy_putAll_3_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a maximum size of 2 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // First putAll – fill the cache to its capacity.
        Map<String, Integer> firstBatch = new ConcurrentHashMapNullSafe<>();
        firstBatch.put("a", 1);
        firstBatch.put("b", 2);
        cache.putAll(firstBatch);

        // Verify that both entries are present.
        assertThat(cache.get("a"), Matchers.is(1));
        assertThat(cache.get("b"), Matchers.is(2));

        // Second putAll – add a new entry that forces eviction of the LRU entry.
        Map<String, Integer> secondBatch = new ConcurrentHashMapNullSafe<>();
        secondBatch.put("c", 3);
        cache.putAll(secondBatch);

        // Because the cache size is limited to 2, the least‑recently‑used entry ("a") must have been evicted.
        assertNull("Entry 'a' should have been evicted", cache.get("a"));
        assertThat(cache.get("b"), Matchers.is(2));
        assertThat(cache.get("c"), Matchers.is(3));

        // Finally, verify that a null argument results in a NullPointerException.
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when calling putAll(null)");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
