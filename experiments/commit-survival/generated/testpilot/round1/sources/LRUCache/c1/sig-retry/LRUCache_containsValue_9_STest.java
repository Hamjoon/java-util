package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // Create a cache with a maximum size of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify that existing values are reported correctly.
        assertTrue("Cache should contain value 'two'", cache.containsValue("two"));
        assertFalse("Cache should not contain value 'four'", cache.containsValue("four"));

        // Adding a fourth entry forces eviction of the least‑recently‑used entry (key 1).
        cache.put(4, "four");

        // After eviction, the evicted value must no longer be reported.
        assertFalse("After eviction, cache should not contain value 'one'", cache.containsValue("one"));
        // Values that remain in the cache should still be reported.
        assertTrue("Cache should still contain value 'two'", cache.containsValue("two"));
        assertTrue("Cache should still contain value 'three'", cache.containsValue("three"));
        assertTrue("Cache should contain newly added value 'four'", cache.containsValue("four"));

        // Adding a fifth entry (null value) forces another eviction.
        // The least‑recently‑used entry at this point is key 2 ("two").
        cache.put(5, null);

        // The cache should now contain the null value.
        assertTrue("Cache should report containing null value", cache.containsValue(null));

        // Because key 2 was the LRU, it has been evicted.
        assertFalse("Cache should no longer contain value 'two' after adding null", cache.containsValue("two"));

        // The other values that were not evicted should still be present.
        assertTrue("Cache should still contain value 'three'", cache.containsValue("three"));
        assertTrue("Cache should still contain value 'four'", cache.containsValue("four"));
        assertTrue("Cache should still contain value 'five' (null)", cache.containsValue(null));
    }
}
