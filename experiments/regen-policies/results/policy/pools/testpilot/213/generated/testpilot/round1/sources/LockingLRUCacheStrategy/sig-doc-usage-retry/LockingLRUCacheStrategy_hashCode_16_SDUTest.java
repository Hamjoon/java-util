package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LockingLRUCacheStrategy#hashCode()}.
 */
public class LockingLRUCacheStrategy_hashCode_16_SDUTest {

    @Test
    public void testHashCode() {
        // Create two caches with identical content and insertion order.
        LockingLRUCacheStrategy<String, Integer> cache1 = new LockingLRUCacheStrategy<>(10);
        cache1.put("a", 1);
        cache1.put("b", 2);
        cache1.put("c", 3);
        int hash1 = cache1.hashCode();

        LockingLRUCacheStrategy<String, Integer> cache2 = new LockingLRUCacheStrategy<>(10);
        cache2.put("a", 1);
        cache2.put("b", 2);
        cache2.put("c", 3);
        int hash2 = cache2.hashCode();

        // The hash codes must be equal because the caches contain the same entries
        // in the same LRU order.
        assertEquals("Hash codes should be equal for identical caches", hash1, hash2);

        // Access an entry in cache2 to change its LRU ordering.
        cache2.get("a"); // moves "a" to the most‑recent position

        int hash3 = cache2.hashCode();

        // The hash code should now differ because the iteration order (LRU order) changed.
        assertThat("Hash code should change when LRU order changes",
                hash3, Matchers.not(Matchers.equalTo(hash1)));
    }
}
