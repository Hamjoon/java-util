package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link LRUCache#entrySet()}.
 */
public class LRUCache_entrySet_10_SBTest {

    @Test
    public void testEntrySet() {
        // Create a small LRU cache and populate it.
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that entrySet reflects the current contents.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals("entrySet size should match number of entries", 3, entrySet.size());

        // Each expected entry must be present.
        assertTrue(entrySet.stream()
                .anyMatch(e -> "one".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())));
        assertTrue(entrySet.stream()
                .anyMatch(e -> "two".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())));
        assertTrue(entrySet.stream()
                .anyMatch(e -> "three".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue())));

        // Remove an entry via the Set view.
        // NOTE: LRUCache.entrySet() returns a view that is not backed by the cache for removals,
        // so the removal only affects the Set, not the underlying cache.
        boolean removed = entrySet.removeIf(e -> "two".equals(e.getKey()));
        assertTrue("Removing via entrySet should succeed", removed);
        assertEquals("entrySet size should shrink after removal", 2, entrySet.size());
        assertFalse("entrySet should no longer contain key 'two'",
                entrySet.stream().anyMatch(e -> "two".equals(e.getKey())));

        // The cache itself is unchanged because the Set view does not propagate removals.
        assertTrue("Cache should still contain key 'two' after entrySet removal", cache.containsKey("two"));
        assertEquals("Cache size should remain unchanged after entrySet removal", 3, cache.size());

        // Now remove the key from the cache directly and verify the entrySet reflects the change.
        cache.remove("two");
        assertFalse("Cache should no longer contain key 'two' after direct removal", cache.containsKey("two"));
        assertEquals("Cache size should shrink after direct removal", 2, cache.size());

        // Refresh the entrySet view to see the updated contents.
        entrySet = cache.entrySet();
        assertEquals("entrySet size should match cache size after direct removal", 2, entrySet.size());
        assertFalse("entrySet should no longer contain key 'two' after direct removal",
                entrySet.stream().anyMatch(e -> "two".equals(e.getKey())));

        // Adding a new entry should be reflected in entrySet as well.
        cache.put("four", 4);
        assertEquals("Cache size after adding new entry", 3, cache.size());

        // Refresh entrySet again to include the newly added entry.
        entrySet = cache.entrySet();
        assertTrue(entrySet.stream()
                .anyMatch(e -> "four".equals(e.getKey()) && Integer.valueOf(4).equals(e.getValue())));
    }
}
