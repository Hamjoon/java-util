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

        // Remove an entry via the Set view and verify the cache updates accordingly.
        boolean removed = entrySet.removeIf(e -> "two".equals(e.getKey()));
        assertTrue("Removing via entrySet should succeed", removed);
        assertFalse("Cache should no longer contain key 'two'", cache.containsKey("two"));
        assertEquals("Cache size should shrink after removal", 2, cache.size());

        // Adding a new entry should be reflected in entrySet as well.
        cache.put("four", 4);
        assertEquals("Cache size after adding new entry", 3, cache.size());
        assertTrue(entrySet.stream()
                .anyMatch(e -> "four".equals(e.getKey()) && Integer.valueOf(4).equals(e.getValue())));
    }
}
