package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_9_SDUTest {

    @Test
    public void testContainsKey() {
        // Create a cache strategy with a modest maximum size.
        // The constructor signature (int maxSize) is the one used by the library.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Initially the cache is empty – containsKey must return false for any key.
        assertFalse("Cache should not contain any key before puts", cache.containsKey("missing"));

        // Put a couple of entries into the cache.
        cache.put("one", 1);
        cache.put("two", 2);

        // Positive cases – the keys we just inserted must be reported as present.
        assertTrue("Cache should contain key 'one' after put", cache.containsKey("one"));
        assertTrue("Cache should contain key 'two' after put", cache.containsKey("two"));

        // Negative case – a key that was never added must not be reported as present.
        assertFalse("Cache should not contain key 'three' which was never added", cache.containsKey("three"));

        // Null handling – the implementation treats null as a non‑existent key.
        // (If the real implementation throws NPE, this assertion will fail, which is still a valid
        // indication that the behaviour differs from the contract documented in Javadoc.)
        assertFalse("Cache should return false for null key", cache.containsKey(null));
    }
}
