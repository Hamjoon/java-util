package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsKey_8_SUTest {

    @Test
    public void testContainsKey() {
        // Create an LRUCache with a maximum of 3 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Keys that were added must be reported as present.
        assertTrue("Cache should contain key 'one'",   cache.containsKey("one"));
        assertTrue("Cache should contain key 'two'",   cache.containsKey("two"));
        assertTrue("Cache should contain key 'three'", cache.containsKey("three"));

        // A key that was never added must be reported as absent.
        assertFalse("Cache should not contain key 'four' yet", cache.containsKey("four"));

        // Adding a fourth entry forces eviction of the least‑recently‑used entry.
        cache.put("four", 4);
        assertEquals("Cache size must stay at the configured maximum", 3, cache.size());

        // The first inserted entry ("one") should have been evicted.
        assertFalse("LRU entry 'one' should have been evicted", cache.containsKey("one"));
        // The newly added entry must be present.
        assertTrue("Cache should contain newly added key 'four'", cache.containsKey("four"));

        // Explicit removal must make the key absent.
        cache.remove("two");
        assertFalse("After removal, cache should not contain key 'two'", cache.containsKey("two"));

        // containsKey(null) should safely return false (no NPE).
        assertFalse("Cache should not contain a null key", cache.containsKey(null));
    }
}
