package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_2_SBTest {

    @Test
    public void testGet() {
        // Create a cache with a small capacity – the exact value is not important for this test.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache with two entries.
        cache.put("first", 10);
        cache.put("second", 20);

        // 1. Verify that a present key returns the correct value.
        Integer value = cache.get("first");
        assertEquals("The value returned for an existing key must match the stored value.", Integer.valueOf(10), value);

        // 2. Verify that a missing key returns null.
        assertNull("A key that has never been put into the cache must return null.", cache.get("missing"));

        // 3. Verify that the entry is still present after a successful get (i.e., the cache did not remove it).
        Integer secondRead = cache.get("first");
        assertEquals("The value must still be present after a previous successful get.", Integer.valueOf(10), secondRead);
    }
}
