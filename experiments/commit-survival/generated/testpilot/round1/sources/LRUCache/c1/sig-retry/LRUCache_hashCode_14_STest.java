package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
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
        // Create two caches with the same capacity and the same entries.
        LRUCache<Integer, String> cache1 = new LRUCache<>(10);
        LRUCache<Integer, String> cache2 = new LRUCache<>(10);

        // Populate both caches with identical key/value pairs.
        cache1.put(1, "one");
        cache1.put(2, "two");
        cache1.put(3, "three");

        cache2.put(1, "one");
        cache2.put(2, "two");
        cache2.put(3, "three");

        // Verify that hashCode is consistent on repeated calls.
        int hash1First = cache1.hashCode();
        int hash1Second = cache1.hashCode();
        assertEquals("hashCode should be stable across calls", hash1First, hash1Second);

        // Verify that two caches with identical contents produce the same hashCode.
        int hash2 = cache2.hashCode();
        assertEquals("Caches with identical entries should have identical hashCodes", hash1First, hash2);

        // Change the content of cache2 and ensure the hashCode changes.
        cache2.put(4, "four");
        int hash2Modified = cache2.hashCode();
        assertNotEquals("Hash code should change when cache content changes", hash1First, hash2Modified);

        // Verify that a cache with a different strategy still respects the same contract.
        LRUCache<Integer, String> cacheWithStrategy = new LRUCache<>(10, new LockingLRUCacheStrategy<Integer, String>());
        cacheWithStrategy.put(1, "one");
        cacheWithStrategy.put(2, "two");
        cacheWithStrategy.put(3, "three");
        int hashStrategy = cacheWithStrategy.hashCode();
        assertEquals("Cache with different strategy but same entries should match hashCode", hash1First, hashStrategy);
    }
}
