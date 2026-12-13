package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link ThreadedLRUCacheStrategy}.
 * The method must return an unmodifiable snapshot of the values currently stored
 * in the cache.
 */
public class ThreadedLRUCacheStrategy_values_13_SBTest {

    @Test
    public void testValues() {
        // --------------------------------------------------------------------
        // 1. Populate the cache with a few entries.
        // --------------------------------------------------------------------
        // The strategy requires a maximum size; we use a small value for the test.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // --------------------------------------------------------------------
        // 2. Retrieve the values collection and verify its contents.
        // --------------------------------------------------------------------
        Collection<Integer> values = cache.values();

        // The collection must contain exactly the three inserted values,
        // order is not guaranteed for an LRU cache.
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));

        // --------------------------------------------------------------------
        // 3. Verify that the returned collection is unmodifiable.
        // --------------------------------------------------------------------
        try {
            values.add(99);
            fail("Expected UnsupportedOperationException when modifying the values collection");
        } catch (UnsupportedOperationException expected) {
            // expected – the collection is unmodifiable
        }

        // --------------------------------------------------------------------
        // 4. Verify that the collection is a snapshot (modifications to the
        //    cache after obtaining the collection do not affect the original
        //    collection).
        // --------------------------------------------------------------------
        cache.put("four", 4);               // add a new entry after we obtained 'values'
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3)); // unchanged

        // A fresh call must now include the new value.
        Collection<Integer> newValues = cache.values();
        assertThat(newValues, Matchers.containsInAnyOrder(1, 2, 3, 4));

        // --------------------------------------------------------------------
        // 5. Verify that an empty cache yields an empty collection.
        // --------------------------------------------------------------------
        ThreadedLRUCacheStrategy<String, String> emptyCache = new ThreadedLRUCacheStrategy<>(10);
        Collection<String> emptyValues = emptyCache.values();
        assertTrue(emptyValues.isEmpty());
        try {
            emptyValues.add("x");
            fail("Expected UnsupportedOperationException for empty collection");
        } catch (UnsupportedOperationException ignored) {
            // expected – the collection is unmodifiable
        }
    }
}
