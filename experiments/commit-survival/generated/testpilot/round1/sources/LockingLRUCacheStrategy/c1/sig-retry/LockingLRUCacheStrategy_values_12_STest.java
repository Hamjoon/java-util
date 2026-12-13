package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link LockingLRUCacheStrategy}.
 */
public class LockingLRUCacheStrategy_values_12_STest {

    @Test
    public void testValues() {
        // Create a cache (capacity is not relevant for this test – use a small default size)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache with a few entries
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Retrieve the collection of values
        Collection<Integer> values = cache.values();

        // Basic sanity checks
        assertNotNull("values() must not return null", values);
        assertEquals("values() size must match number of entries", 3, values.size());

        // The collection should contain exactly the inserted values (order is not guaranteed)
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));

        // Remove one entry and verify that the values collection reflects the change
        cache.remove("two");

        Collection<Integer> valuesAfterRemove = cache.values();
        assertEquals("values() size must reflect the removal", 2, valuesAfterRemove.size());
        assertThat(valuesAfterRemove, Matchers.not(Matchers.hasItem(2)));
        assertThat(valuesAfterRemove, Matchers.containsInAnyOrder(1, 3));
    }
}
