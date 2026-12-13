package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LRUCache#hashCode()}.
 */
public class LRUCache_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Create two caches with identical capacity and identical contents.
        LRUCache<Integer, String> cacheA = new LRUCache<>(5);
        LRUCache<Integer, String> cacheB = new LRUCache<>(5);

        cacheA.put(1, "one");
        cacheA.put(2, "two");
        cacheA.put(3, "three");

        cacheB.put(1, "one");
        cacheB.put(2, "two");
        cacheB.put(3, "three");

        // The hash codes should be equal because the internal state (entries) is the same.
        assertThat("Hash codes of identical caches should match", cacheA.hashCode(),
                Matchers.equalTo(cacheB.hashCode()));

        // Verify that hashCode is deterministic – calling it again yields the same value.
        int firstHash = cacheA.hashCode();
        int secondHash = cacheA.hashCode();
        assertEquals("hashCode must be deterministic", firstHash, secondHash);

        // Mutate one cache and ensure the hash code changes.
        cacheA.put(4, "four");
        int alteredHash = cacheA.hashCode();
        assertThat("Hash code should change after the cache content changes",
                alteredHash, Matchers.not(Matchers.equalTo(cacheB.hashCode())));

        // Ensure that a cache compared to itself returns the same hash code.
        assertEquals("Cache should be equal to itself in terms of hashCode",
                cacheA.hashCode(), cacheA.hashCode());
    }
}
