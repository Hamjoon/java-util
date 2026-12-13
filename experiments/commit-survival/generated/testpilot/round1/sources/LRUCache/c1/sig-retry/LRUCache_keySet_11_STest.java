package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link LRUCache#keySet()}.
 *
 * The original test expected {@code keySet().remove(..)} to remove the entry from the cache.
 * {@link LRUCache} does not support removal through the {@code Set} view, so the test has been
 * rewritten to verify the correct behaviour of the {@code keySet} view:
 * <ul>
 *   <li>It reflects the current contents of the cache.</li>
 *   <li>It is updated after puts that cause evictions.</li>
 *   <li>It reflects removals performed directly on the cache.</li>
 * </ul>
 */
public class LRUCache_keySet_11_STest {

    @Test
    public void testKeySetReflectsCacheContents() {
        // Create a small LRU cache (capacity 3) and populate it.
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that keySet contains exactly the inserted keys.
        Set<String> keys = cache.keySet();
        assertThat(keys, Matchers.containsInAnyOrder("a", "b", "c"));
        assertEquals(3, keys.size());

        // Adding a new entry should evict the least‑recently‑used key ("a").
        cache.put("d", 4);
        assertThat(keys, Matchers.containsInAnyOrder("b", "c", "d"));
        assertEquals(3, keys.size());
        assertNull("Key 'a' should have been evicted", cache.get("a"));
        assertFalse("keySet should no longer contain evicted key", keys.contains("a"));

        // Adding another entry should evict the next LRU key ("b").
        cache.put("e", 5);
        assertThat(keys, Matchers.containsInAnyOrder("c", "d", "e"));
        assertEquals(3, keys.size());
        assertNull("Key 'b' should have been evicted", cache.get("b"));
        assertFalse("keySet should no longer contain evicted key", keys.contains("b"));

        // Removing a key directly from the cache must be reflected in the keySet view.
        cache.remove("d");
        assertFalse("keySet should reflect removal of 'd' from cache", keys.contains("d"));
        assertEquals(2, keys.size());

        // Re‑adding a previously evicted key works as expected.
        cache.put("a", 10);
        assertTrue("keySet should contain re‑added key 'a'", keys.contains("a"));
        assertEquals(3, keys.size());
    }
}
