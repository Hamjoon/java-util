package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#keySet()}.
 */
public class ThreadedLRUCacheStrategy_keySet_12_STest {

    @Test
    public void testKeySet() {
        // Create a small LRU cache (capacity 3, no TTL)
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 0L);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain the live key set view
        Set<String> keySet = cache.keySet();

        // The key set should contain exactly the three inserted keys
        assertThat(keySet, Matchers.containsInAnyOrder("a", "b", "c"));
        assertEquals(3, keySet.size());

        // Remove a key via the cache and verify the key set updates automatically
        cache.remove("b");
        assertFalse(keySet.contains("b"));
        assertEquals(2, keySet.size());
        assertThat(keySet, Matchers.containsInAnyOrder("a", "c"));

        // Add a new entry and verify the key set reflects the addition
        cache.put("d", 4);
        assertTrue(keySet.contains("d"));
        assertEquals(3, keySet.size());
        assertThat(keySet, Matchers.containsInAnyOrder("a", "c", "d"));

        // Remove a key via the key set itself and verify the cache is updated
        boolean removed = keySet.remove("a");
        assertTrue("keySet.remove should return true for existing key", removed);
        assertNull("Cache should no longer contain the removed key", cache.get("a"));
        assertEquals(2, keySet.size());
        assertThat(keySet, Matchers.containsInAnyOrder("c", "d"));
    }
}
