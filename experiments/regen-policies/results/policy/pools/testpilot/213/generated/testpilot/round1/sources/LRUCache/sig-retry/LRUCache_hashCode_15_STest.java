package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LRUCache#hashCode()}.
 */
public class LRUCache_hashCode_15_STest {

    @Test
    public void testHashCode() {
        // ---- Empty caches -------------------------------------------------
        LRUCache<Integer, String> emptyA = new LRUCache<>(5);
        LRUCache<Integer, String> emptyB = new LRUCache<>(5);
        // two empty caches must have identical hash codes
        assertEquals(emptyA.hashCode(), emptyB.hashCode());

        // hashCode must be stable across multiple invocations
        int firstHash = emptyA.hashCode();
        assertEquals(firstHash, emptyA.hashCode());

        // ---- Caches with identical content -------------------------------
        LRUCache<Integer, String> cacheA = new LRUCache<>(5);
        LRUCache<Integer, String> cacheB = new LRUCache<>(5);
        cacheA.put(1, "one");
        cacheA.put(2, "two");
        cacheB.put(1, "one");
        cacheB.put(2, "two");
        // same entries → same hash code
        assertEquals(cacheA.hashCode(), cacheB.hashCode());

        // ---- Changing one cache changes its hash code --------------------
        cacheB.put(3, "three");
        assertThat(cacheA.hashCode(), Matchers.not(Matchers.equalTo(cacheB.hashCode())));

        // ---- Different strategy but same logical content -----------------
        LRUCache<Integer, String> cacheC = new LRUCache<>(5, new LockingLRUCacheStrategy<Integer, String>());
        cacheC.put(1, "one");
        cacheC.put(2, "two");
        // strategy implementation should not affect hashCode calculation
        assertEquals(cacheA.hashCode(), cacheC.hashCode());
    }
}
