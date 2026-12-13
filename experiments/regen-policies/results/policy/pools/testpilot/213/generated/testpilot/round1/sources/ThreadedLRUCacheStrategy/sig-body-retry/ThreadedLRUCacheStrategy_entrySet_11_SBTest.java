package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.AbstractMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#entrySet()}.
 */
public class ThreadedLRUCacheStrategy_entrySet_11_SBTest {

    @Test
    public void testEntrySet() {
        // Arrange – create a cache with a reasonable capacity and populate it with a few entries
        // ThreadedLRUCacheStrategy does not have a no‑arg constructor; it requires a maximum size.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);
        cache.put("a", 1);
        cache.put("b", 2);

        // Act – obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // Assert – the set reflects the current cache contents
        assertEquals("Entry set should contain exactly two entries", 2, entrySet.size());

        Set<Map.Entry<String, Integer>> expected = new HashSet<>();
        expected.add(new AbstractMap.SimpleEntry<>("a", 1));
        expected.add(new AbstractMap.SimpleEntry<>("b", 2));

        // Hamcrest matcher checks that the set contains the expected entries, order‑independent
        assertThat(entrySet, Matchers.containsInAnyOrder(expected.toArray()));

        // Assert – the returned set is unmodifiable
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("c", 3));
            fail("Expected UnsupportedOperationException when adding to the unmodifiable entry set");
        } catch (UnsupportedOperationException ignored) {
            // expected behaviour
        }

        // Assert – the entry set is a snapshot; further modifications to the cache do not affect it
        cache.put("c", 3);
        assertEquals("Snapshot should remain unchanged after cache mutation", 2, entrySet.size());
        assertFalse("Snapshot must not contain the newly added entry",
                entrySet.stream().anyMatch(e -> "c".equals(e.getKey())));
    }
}
