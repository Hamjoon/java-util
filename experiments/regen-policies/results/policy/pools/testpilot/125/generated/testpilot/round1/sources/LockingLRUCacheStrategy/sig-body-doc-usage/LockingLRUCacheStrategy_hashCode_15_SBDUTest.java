package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SBDUTest {

    @Test
    public void testHashCode() {
        // Create a cache with a reasonable capacity.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache.
        cache.put("a", "1");
        cache.put("b", "2");
        cache.put("c", "3");

        // Access "b" to move it to the most‑recent position (head of the LRU list).
        cache.get("b");

        // Expected LRU order now: "b" (most recent), "c", "a" (least recent).
        int expected = 1;
        expected = 31 * expected + "b".hashCode();
        expected = 31 * expected + "2".hashCode();
        expected = 31 * expected + "c".hashCode();
        expected = 31 * expected + "3".hashCode();
        expected = 31 * expected + "a".hashCode();
        expected = 31 * expected + "1".hashCode();

        // Verify that the cache's hashCode matches the manually computed value.
        assertEquals("Hash code should reflect entries in LRU order", expected, cache.hashCode());

        // Modify the cache and ensure the hash code changes.
        cache.put("d", "4");
        int newHash = cache.hashCode();
        assertNotEquals("Hash code should change after cache mutation", expected, newHash);
    }
}
