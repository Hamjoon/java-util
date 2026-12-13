package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#values()}.
 */
public class ThreadedLRUCacheStrategy_values_12_SBTest {

    @Test
    public void testValues() {
        // Create a cache with a small max size – the exact size is not important for this test.
        // ThreadedLRUCacheStrategy requires both a max size and a concurrency level.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 16);

        // Populate the cache with three distinct entries.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Retrieve the values collection.
        Collection<Integer> values = cache.values();

        // Verify that the collection contains exactly the three values we inserted,
        // regardless of order (the underlying cache does not guarantee ordering of values()).
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));

        // The collection returned by values() must be unmodifiable.
        try {
            values.add(99);
            fail("Expected UnsupportedOperationException when adding to the values collection");
        } catch (UnsupportedOperationException expected) {
            // expected – do nothing
        }

        try {
            values.remove(1);
            fail("Expected UnsupportedOperationException when removing from the values collection");
        } catch (UnsupportedOperationException expected) {
            // expected – do nothing
        }

        // Ensure that the collection is a snapshot: further modifications to the cache
        // should not affect the previously obtained collection.
        cache.put("four", 4);
        assertThat("Snapshot should not contain newly added value", values, Matchers.not(Matchers.hasItem(4)));
        assertThat("Snapshot size should remain unchanged", values.size(), is(3));
    }

    // Helper matcher for size comparison without pulling in additional static imports.
    private static org.hamcrest.Matcher<Integer> is(int expected) {
        return Matchers.is(expected);
    }
}
