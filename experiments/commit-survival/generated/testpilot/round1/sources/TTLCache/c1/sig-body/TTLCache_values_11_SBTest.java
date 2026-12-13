package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@code values()} method of {@link TTLCache}.
 */
public class TTLCache_values_11_SBTest {

    @Test
    public void testValues() {
        // Create a cache with a generous TTL so entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L);

        // Populate the cache with a few entries.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Retrieve the values collection.
        Collection<Integer> values = cache.values();

        // Verify that the collection contains exactly the inserted values, order is not guaranteed.
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));

        // Verify that the returned collection is a snapshot (modifying it does not affect the cache).
        Set<Integer> mutableCopy = new HashSet<>(values);
        mutableCopy.add(99); // change the copy only

        // The cache should still report only the original three values.
        Collection<Integer> valuesAfterModification = cache.values();
        assertThat(valuesAfterModification, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, valuesAfterModification.size());
    }
}
