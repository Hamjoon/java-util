package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link TTLCache}.
 */
public class TTLCache_values_11_SBTest {

    @Test
    public void testValues() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test.
        // Explicitly specify the generic types on the constructor to avoid type‑inference issues.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(10, 60_000L);

        // Populate the cache with two entries.
        cache.put("one", 1);
        cache.put("two", 2);

        // Verify that values() returns both values, regardless of order.
        Collection<Integer> vals = cache.values();
        assertThat("Cache should contain both values", vals, Matchers.containsInAnyOrder(1, 2));

        // Remove one entry and verify that values() reflects the change.
        cache.remove("one");
        Collection<Integer> valsAfterRemoval = cache.values();
        assertThat("Cache should contain only the remaining value after removal",
                valsAfterRemoval, Matchers.contains(2));

        // Ensure that the collection returned by values() is a copy – mutating it must not affect the cache.
        valsAfterRemoval.clear(); // clear the collection we just obtained
        assertEquals("Clearing the returned collection must not affect the cache size",
                1, cache.size());
        assertThat("Cache still holds the correct value after external collection clear",
                cache.values(), Matchers.contains(2));
    }
}
