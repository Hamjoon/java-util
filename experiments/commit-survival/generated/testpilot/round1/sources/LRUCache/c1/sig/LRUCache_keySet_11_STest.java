package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link LRUCache#keySet()}.
 */
public class LRUCache_keySet_11_STest {

    @Test
    public void testKeySet() {
        // Create a small LRU cache (capacity 3) and populate it.
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that keySet contains exactly the inserted keys.
        Set<String> keys = cache.keySet();
        assertThat(keys, Matchers.containsInAnyOrder("a", "b", "c"));
        assertEquals(3, keys.size());

        // The keySet view should be backed by the cache: removing a key via the set removes it from the cache.
        boolean removed = keys.remove("a");
        assertTrue("keySet.remove should return true for existing key", removed);
        assertNull("Cache should no longer contain the removed key", cache.get("a"));
        assertThat(keys, Matchers.not(Matchers.hasItem("a")));
        assertEquals(2, keys.size());

        // Adding a new entry to the cache should be reflected in the keySet view.
        cache.put("d", 4);
        assertThat(keys, Matchers.hasItem("d"));
        assertEquals(3, keys.size()); // capacity is 3, still three keys present

        // Verify that the keySet still reflects the current cache contents after an eviction.
        // Adding a fourth distinct key forces eviction of the least‑recently‑used entry ("b").
        cache.put("e", 5);
        // At this point the cache should contain "c", "d", "e"
        assertThat(keys, Matchers.containsInAnyOrder("c", "d", "e"));
        assertEquals(3, keys.size());
        assertNull("Evicted key should no longer be present", cache.get("b"));
    }
}
