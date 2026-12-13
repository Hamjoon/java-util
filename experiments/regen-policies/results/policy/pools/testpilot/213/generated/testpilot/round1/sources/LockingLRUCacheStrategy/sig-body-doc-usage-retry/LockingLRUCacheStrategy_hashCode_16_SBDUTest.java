package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/**
 * Tests the {@code hashCode()} implementation of {@link LockingLRUCacheStrategy}.
 * The test verifies that the hash code changes after an access that moves an entry
 * to the most‑recently‑used position, confirming that the LRU order influences the hash.
 */
public class LockingLRUCacheStrategy_hashCode_16_SBDUTest {

    @Test
    public void testHashCodeChangesWhenLRUOrderChanges() {
        // create a cache with a capacity larger than the number of entries we will add
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // insert three entries – insertion order is the initial LRU order
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // capture the hash code after the initial inserts
        int hashAfterInsert = cache.hashCode();

        // sanity‑check: the cache should contain the three entries
        assertEquals("Cache size should be 3 after inserts", 3, cache.size());

        // access the first key – this should move it to the most‑recently‑used (tail) position
        cache.get("a");

        // capture the hash code after the access that changes LRU order
        int hashAfterAccess = cache.hashCode();

        // the hash code must reflect the LRU order, therefore it must change after the access
        assertNotEquals("Hash code should change after LRU order changes", hashAfterInsert, hashAfterAccess);
    }
}
