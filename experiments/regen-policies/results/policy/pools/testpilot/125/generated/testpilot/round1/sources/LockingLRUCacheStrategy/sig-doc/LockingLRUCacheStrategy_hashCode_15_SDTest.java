package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SDTest {

    @Test
    public void testHashCode() {
        // Create two caches with identical contents and verify they have the same hash code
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

        assertEquals("Caches with identical entries in the same LRU order must have equal hash codes", hash1, hash2);

        // Access an entry to change the LRU ordering and verify the hash code changes
        cache1.get("a"); // makes "a" most‑recently used
        int hashAfterAccess = cache1.hashCode();
        assertNotEquals("Hash code must change when LRU order changes", hash1, hashAfterAccess);

        // Remove an entry and verify the hash code changes again
        cache1.remove("b");
        int hashAfterRemove = cache1.hashCode();
        assertNotEquals("Hash code must change when the set of entries changes", hash1, hashAfterRemove);
        assertNotEquals("Hash code after removal must differ from hash after access", hashAfterAccess, hashAfterRemove);
    }
}
