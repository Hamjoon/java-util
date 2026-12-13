package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code hashCode()} implementation of {@link LRUCache}.
 * The method delegates to the underlying cache strategy, so the hash
 * code must reflect the current contents of the cache and be stable
 * for identical cache states.
 */
public class LRUCache_hashCode_15_SBUTest {

    @Test
    public void testHashCode() {
        // Create two caches with the same capacity and identical contents.
        LRUCache<String, Integer> cacheA = new LRUCache<>(5);
        LRUCache<String, Integer> cacheB = new LRUCache<>(5);

        cacheA.put("one",   1);
        cacheA.put("two",   2);
        cacheA.put("three", 3);

        cacheB.put("one",   1);
        cacheB.put("two",   2);
        cacheB.put("three", 3);

        // The hash codes must be equal because the caches hold the same entries.
        int hashA = cacheA.hashCode();
        int hashB = cacheB.hashCode();
        assertThat(hashA, Matchers.equalTo(hashB));

        // The hash code must be stable for repeated calls on the same cache.
        assertThat(cacheA.hashCode(), Matchers.equalTo(hashA));

        // Mutate one cache – the hash code should now differ.
        cacheB.put("four", 4);
        int newHashB = cacheB.hashCode();
        assertThat(newHashB, Matchers.not(Matchers.equalTo(hashA)));

        // Removing an entry also changes the hash code.
        cacheA.remove("three");
        int newHashA = cacheA.hashCode();
        assertThat(newHashA, Matchers.not(Matchers.equalTo(hashB)));
    }
}
