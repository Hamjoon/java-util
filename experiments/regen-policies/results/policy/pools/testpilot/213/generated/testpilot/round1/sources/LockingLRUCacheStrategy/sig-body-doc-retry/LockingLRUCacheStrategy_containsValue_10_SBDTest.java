package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_10_SBDTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a small max size so we can test eviction.
        LockingLRUCacheStrategy<String, String> cache =
                new LockingLRUCacheStrategy<String, String>(2,
                        new ConcurrentHashMapNullSafe<String, String>());

        // Populate the cache.
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        // Verify that values that are present are reported correctly.
        assertTrue("Cache should contain value 'v1'", cache.containsValue("v1"));
        assertTrue("Cache should contain value 'v2'", cache.containsValue("v2"));
        assertFalse("Cache should not contain value 'v3'", cache.containsValue("v3"));

        // Verify handling of a null value.
        cache.put("k3", null);
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Adding another entry forces eviction because the max size is 2.
        cache.put("k4", "v4");

        // At this point the cache should have evicted the least‑recently‑used entries.
        // The exact eviction order depends on access pattern, but with the sequence above
        // the expected remaining values are null (from k3) and "v4" (from k4).
        assertFalse("Value 'v1' should have been evicted", cache.containsValue("v1"));
        assertFalse("Value 'v2' should have been evicted", cache.containsValue("v2"));
        assertTrue("Cache should still contain the null value", cache.containsValue(null));
        assertTrue("Cache should contain the newly added value 'v4'", cache.containsValue("v4"));
    }
}
