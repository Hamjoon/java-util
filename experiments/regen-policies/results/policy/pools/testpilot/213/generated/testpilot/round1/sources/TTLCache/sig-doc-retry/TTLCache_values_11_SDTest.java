package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link TTLCache}.
 */
public class TTLCache_values_11_SDTest {

    @Test
    public void testValues() throws InterruptedException {
        // Create a cache with a very short TTL (100 ms) and a modest max size.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(5, 100L);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that the collection returned by values() contains exactly the inserted values.
        Collection<Integer> initialValues = cache.values();
        assertThat("Initial values should contain all three entries",
                initialValues, Matchers.containsInAnyOrder(1, 2, 3));

        // Wait long enough for the entries to expire.
        Thread.sleep(150L);

        // After expiration the values collection should be empty.
        Collection<Integer> afterExpiration = cache.values();
        assertTrue("Values collection should be empty after TTL has elapsed", afterExpiration.isEmpty());

        // Adding a new entry after expiration should be reflected immediately.
        cache.put("four", 4);
        Collection<Integer> afterRepopulate = cache.values();
        assertThat("Values collection should contain the newly added entry",
                afterRepopulate, Matchers.contains(4));
    }
}
