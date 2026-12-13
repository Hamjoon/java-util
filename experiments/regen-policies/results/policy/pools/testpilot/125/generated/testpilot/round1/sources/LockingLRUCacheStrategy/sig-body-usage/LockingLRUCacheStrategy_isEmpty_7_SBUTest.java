package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_SBUTest {

    @Test
    public void testIsEmpty() {
        // create a cache with a modest capacity
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(5);

        // initially the cache must be empty
        assertTrue("Cache should be empty right after construction", cache.isEmpty());

        // add a single entry and verify that it is no longer empty
        cache.put(1, "one");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // remove the entry and verify that the cache becomes empty again
        cache.remove(1);
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // add two entries, clear the cache and verify emptiness
        cache.put(2, "two");
        cache.put(3, "three");
        assertFalse("Cache should not be empty after adding two entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
