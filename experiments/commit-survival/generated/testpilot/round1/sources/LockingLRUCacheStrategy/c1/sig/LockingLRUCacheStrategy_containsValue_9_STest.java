package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // Create a cache with a capacity larger than the number of test entries
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache with distinct keys/values
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.put("k3", "v3");

        // Positive checks – the values we inserted must be reported as present
        assertTrue("Cache should contain value 'v1'", cache.containsValue("v1"));
        assertTrue("Cache should contain value 'v2'", cache.containsValue("v2"));
        assertTrue("Cache should contain value 'v3'", cache.containsValue("v3"));

        // Negative check – a value that was never added must not be reported as present
        assertFalse("Cache should not contain value 'vX'", cache.containsValue("vX"));

        // Null handling – insert a null value and verify that containsValue(null) works correctly
        cache.put("kNull", null);
        assertTrue("Cache should contain a null value after insertion", cache.containsValue(null));

        // Ensure that a different null‑compatible object is not falsely reported as present
        assertFalse("Cache should not contain a non‑null value that equals null", cache.containsValue(new Object()));
    }
}
