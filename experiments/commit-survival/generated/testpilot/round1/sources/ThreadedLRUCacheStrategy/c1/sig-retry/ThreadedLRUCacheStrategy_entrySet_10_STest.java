package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#entrySet()}.
 */
public class ThreadedLRUCacheStrategy_entrySet_10_STest {

    @Test
    public void testEntrySet() {
        // Create a small LRU cache (capacity 3) and populate it.
        ThreadedLRUCacheStrategy<String, Integer> cache =
                new ThreadedLRUCacheStrategy<String, Integer>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify entrySet reflects the three inserted entries.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals("Entry set size should match number of cached items", 3, entrySet.size());

        List<String> keys = entrySet.stream()
                                    .map(Map.Entry::getKey)
                                    .collect(Collectors.toList());
        assertThat("Entry set should contain all keys", keys,
                Matchers.containsInAnyOrder("a", "b", "c"));

        List<Integer> values = entrySet.stream()
                                       .map(Map.Entry::getValue)
                                       .collect(Collectors.toList());
        assertThat("Entry set should contain all values", values,
                Matchers.containsInAnyOrder(1, 2, 3));

        // Remove an entry via the entrySet view and verify the cache updates accordingly.
        entrySet.removeIf(e -> "b".equals(e.getKey()));
        assertNull("Key 'b' should have been removed from the cache", cache.get("b"));
        assertEquals("Cache size should decrease after removal via entrySet", 2, cache.size());

        // Add a new entry directly to the cache and ensure the entrySet view reflects it.
        cache.put("d", 4);
        Set<Map.Entry<String, Integer>> refreshedEntrySet = cache.entrySet();
        assertEquals("Entry set size should reflect the new entry", 3, refreshedEntrySet.size());

        boolean containsD = refreshedEntrySet.stream()
                .anyMatch(e -> "d".equals(e.getKey()) && Integer.valueOf(4).equals(e.getValue()));
        assertTrue("Entry set should contain the newly added entry (d,4)", containsD);
    }
}
