package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link ThreadedLRUCacheStrategy}.
 * The test verifies:
 * <ul>
 *   <li>The collection contains exactly the values that were put into the cache.</li>
 *   <li>The returned collection is unmodifiable.</li>
 *   <li>The collection is a snapshot – later modifications to the cache do not affect the previously obtained collection.</li>
 * </ul>
 */
public class ThreadedLRUCacheStrategy_values_12_SBTest {

    @Test
    public void testValues() {
        // Arrange: create a cache with a modest capacity and populate it.
        // The ThreadedLRUCacheStrategy constructor expects two arguments:
        // the maximum size of the cache and the concurrency level.
        // Using 10 for max size and 4 for concurrency level (a typical default).
        ThreadedLRUCacheStrategy<String, Integer> cache =
                new ThreadedLRUCacheStrategy<String, Integer>(10, 4);
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Act: obtain the values collection.
        Collection<Integer> values = cache.values();

        // Assert 1: the collection contains exactly the three values (order not guaranteed).
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));

        // Assert 2: the collection is unmodifiable – any mutating operation should throw.
        try {
            values.add(99);
            fail("Expected UnsupportedOperationException when adding to the values collection");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Assert 3: the collection is a snapshot – further changes to the cache do not affect it.
        cache.put("four", 4);               // modify the underlying cache after values() call
        assertEquals("Snapshot should remain unchanged after cache mutation",
                     3, values.size());
        assertThat(values, Matchers.not(Matchers.hasItem(4)));
    }
}
