package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link LRUCache}.
 */
public class LRUCache_toString_13_STest {

    @Test
    public void testToString() {
        // Create a small cache so we can trigger eviction easily.
        LRUCache<Integer, String> cache = new LRUCache<>(2);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");

        // Verify that the string representation contains the expected entries.
        String first = cache.toString();
        assertThat(first, Matchers.allOf(
                Matchers.containsString("LRUCache"),
                Matchers.containsString("1=one"),
                Matchers.containsString("2=two")
        ));

        // Add a third entry – this should evict the least‑recently‑used entry (key 1).
        cache.put(3, "three");

        // Verify the new string representation reflects the eviction.
        String second = cache.toString();
        assertThat(second, Matchers.allOf(
                Matchers.containsString("2=two"),
                Matchers.containsString("3=three")
        ));
        // The evicted entry must no longer appear.
        assertThat(second, Matchers.not(Matchers.containsString("1=one")));
    }
}
