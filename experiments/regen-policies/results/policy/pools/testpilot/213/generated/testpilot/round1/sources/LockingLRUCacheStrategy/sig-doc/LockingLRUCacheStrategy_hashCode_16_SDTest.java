package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_16_SDTest {

    @Test
    public void testHashCode() {
        // Create first cache and populate it with two entries
        LockingLRUCacheStrategy cache1 = new LockingLRUCacheStrategy();
        cache1.put("key1", "value1");
        cache1.put("key2", "value2");

        // Compute hash code in the initial LRU order (key1 is LRU, key2 is MRU)
        int initialHash = cache1.hashCode();

        // Access the first key to change the LRU order (key2 becomes LRU, key1 becomes MRU)
        cache1.get("key1");
        int afterAccessHash = cache1.hashCode();

        // The hash code must change because the iteration order (LRU order) changed
        assertNotEquals("Hash code should change after LRU order changes", initialHash, afterAccessHash);

        // Create a second cache with the same entries and the same access pattern
        LockingLRUCacheStrategy cache2 = new LockingLRUCacheStrategy();
        cache2.put("key1", "value1");
        cache2.put("key2", "value2");
        cache2.get("key1"); // same access as cache1

        // The hash code of the second cache should match the hash code of the first cache after the same accesses
        int secondCacheHash = cache2.hashCode();
        assertEquals("Hash codes should be equal for caches with identical contents and LRU order",
                afterAccessHash, secondCacheHash);
    }
}
