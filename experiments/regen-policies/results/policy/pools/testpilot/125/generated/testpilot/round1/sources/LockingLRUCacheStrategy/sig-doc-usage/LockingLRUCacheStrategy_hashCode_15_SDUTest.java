package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SDUTest {

    @Test
    public void testHashCode() {
        // Create two caches with identical capacity
        LockingLRUCacheStrategy cache1 = new LockingLRUCacheStrategy(5);
        LockingLRUCacheStrategy cache2 = new LockingLRUCacheStrategy(5);

        // Populate both caches with the same entries in the same order
        cache1.put("key1", "value1");
        cache1.put("key2", "value2");
        cache1.put("key3", "value3");

        cache2.put("key1", "value1");
        cache2.put("key2", "value2");
        cache2.put("key3", "value3");

        // Hash codes must be equal because the contents and LRU order are identical
        int hash1 = cache1.hashCode();
        int hash2 = cache2.hashCode();
        assertEquals("Hash codes should be equal for identical caches", hash1, hash2);

        // Access a key in cache2 to change its LRU order
        cache2.get("key2"); // makes "key2" most-recently used

        // Now the LRU order differs, so the hash codes should differ
        int hash3 = cache2.hashCode();
        assertNotEquals("Hash codes should differ after LRU order changes", hash1, hash3);
    }
}
