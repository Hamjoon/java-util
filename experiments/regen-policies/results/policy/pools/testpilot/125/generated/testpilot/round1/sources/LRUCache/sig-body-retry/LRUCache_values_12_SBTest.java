package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link LRUCache}.
 */
public class LRUCache_values_12_SBTest {

    @Test
    public void testValues() {
        // Create a cache with a maximum of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Fill the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Access entry 1 to make it most‑recently used.
        cache.get(1);

        // Adding a fourth entry forces eviction of the least‑recently used entry (key 2).
        cache.put(4, "four");

        // Verify the collection returned by values().
        Collection<String> values = cache.values();

        // The cache should now contain exactly three values: "one", "three", and "four".
        assertEquals(3, values.size());
        assertThat(values, Matchers.containsInAnyOrder("one", "three", "four"));

        // Removing an entry should be reflected in the values collection.
        cache.remove(3);
        Collection<String> valuesAfterRemoval = cache.values();
        assertFalse(valuesAfterRemoval.contains("three"));
        assertEquals(2, valuesAfterRemoval.size());

        // Adding another entry should again respect the capacity limit.
        cache.put(5, "five"); // evicts the least‑recently used among remaining entries (key 2 was already evicted)
        Collection<String> valuesAfterAdd = cache.values();
        assertEquals(3, valuesAfterAdd.size());
        assertThat(valuesAfterAdd, Matchers.containsInAnyOrder("one", "four", "five"));
    }
}
