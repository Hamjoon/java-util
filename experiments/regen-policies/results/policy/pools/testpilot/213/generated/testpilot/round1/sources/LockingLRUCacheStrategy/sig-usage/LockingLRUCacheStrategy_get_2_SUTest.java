package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_2_SUTest {

    @Test
    public void testGet() {
        // Create a cache strategy with a small capacity so we can test eviction.
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(2);

        // Populate the cache with two entries.
        strategy.put("key1", "value1");
        strategy.put("key2", "value2");

        // Access 'key1' – this should make it the most‑recently‑used entry.
        assertEquals("value1", strategy.get("key1"));

        // Insert a third entry, which must cause the least‑recently‑used entry
        // ('key2') to be evicted because the capacity is 2.
        strategy.put("key3", "value3");

        // Verify that the evicted entry is no longer present.
        assertNull("key2 should have been evicted", strategy.get("key2"));

        // Verify that the accessed entry ('key1') is still present.
        assertEquals("value1", strategy.get("key1"));

        // Verify that the newly added entry is present.
        assertEquals("value3", strategy.get("key3"));
    }
}
