package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collection;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#values()}.
 */
public class ThreadedLRUCacheStrategy_values_12_STest {

    @Test
    public void testValues() {
        // Create a cache with a capacity of 3 entries.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();
        cache.setMaxSize(3);               // configure the maximum size explicitly

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that values() returns all three values.
        Collection<Integer> initialValues = cache.values();
        assertThat("Initial values should contain 1, 2 and 3",
                initialValues, containsInAnyOrder(1, 2, 3));

        // Access "a" to make it most‑recently used.
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Add a fourth entry, causing the least‑recently used entry to be evicted.
        cache.put("d", 4);

        // After the eviction the cache should contain values 1 (a), 2 (b) and 4 (d).
        // The value 3 (c) should have been removed.
        Collection<Integer> afterEviction = cache.values();
        assertThat("After eviction values should contain 1, 2 and 4",
                afterEviction, containsInAnyOrder(1, 2, 4));

        // Ensure the collection returned by values() reflects the current state
        // (i.e., it is not a stale snapshot). Remove "b" directly via the cache
        // and verify the collection updates accordingly.
        cache.remove("b");
        assertThat("Values should no longer contain 2 after removal",
                cache.values(), not(hasItem(2)));
        assertThat("Values should now contain only 1 and 4",
                cache.values(), containsInAnyOrder(1, 4));
    }
}
