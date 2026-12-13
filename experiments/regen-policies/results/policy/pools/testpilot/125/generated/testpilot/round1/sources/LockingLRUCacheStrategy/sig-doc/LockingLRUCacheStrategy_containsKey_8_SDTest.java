package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_SDTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a small capacity (capacity is not relevant for this test)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);

        // The cache is initially empty – containsKey should return false
        assertFalse("Empty cache must not contain any key", cache.containsKey("alpha"));

        // Add a mapping and verify that containsKey reports true for the inserted key
        cache.put("alpha", "first");
        assertTrue("Cache should contain key after put", cache.containsKey("alpha"));

        // Verify that a different key that was never added is reported as absent
        assertFalse("Cache must not contain a key that was never added", cache.containsKey("beta"));

        // Null keys are not allowed – the method should safely return false rather than throwing
        assertFalse("Cache should return false for a null key", cache.containsKey(null));

        // Remove the existing key and ensure that containsKey reflects the removal
        cache.remove("alpha");
        assertFalse("Cache must not contain key after it has been removed", cache.containsKey("alpha"));
    }
}
