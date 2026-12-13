package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_1_STest {

    @Test
    public void testGet() {
        // Create a cache with a small max size so we can test eviction (LRU) behaviour.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);

        // 1. A missing key should return null.
        assertNull("Cache should return null for a key that was never added.", cache.get("missing"));

        // 2. After putting a value, get should return that value.
        cache.put("k1", "v1");
        assertEquals("Cache should return the value that was put.", "v1", cache.get("k1"));

        // 3. Populate the cache to its capacity.
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        // All three keys should be present.
        assertEquals("v1", cache.get("k1"));
        assertEquals("v2", cache.get("k2"));
        assertEquals("v3", cache.get("k3"));

        // 4. Adding a fourth entry should evict the least‑recently‑used entry (k1).
        cache.put("k4", "v4");

        // k1 was the LRU (it was not accessed after the initial get), so it should be evicted.
        assertNull("Least‑recently‑used entry should have been evicted.", cache.get("k1"));

        // The newly added entry must be present.
        assertEquals("Newly added entry should be present.", "v4", cache.get("k4"));

        // 5. Accessing k2 makes it most‑recently‑used; adding another entry should evict k3.
        cache.get("k2"); // touch k2
        cache.put("k5", "v5");

        assertNull("k3 should now be evicted as the LRU.", cache.get("k3"));
        assertEquals("k2 should still be present after being accessed.", "v2", cache.get("k2"));
        assertEquals("k4 should still be present.", "v4", cache.get("k4"));
        assertEquals("k5 should be present as the newest entry.", "v5", cache.get("k5"));
    }
}
