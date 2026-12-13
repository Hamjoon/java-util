package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

public class TTLCache_values_11_SBTest {

    @Test
    public void testValues() {
        // Create a TTLCache with a reasonable capacity and TTL (milliseconds)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(10, 1000L);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Retrieve the values collection
        Collection<Integer> values = cache.values();

        // Verify that the collection contains exactly the inserted values
        assertEquals(3, values.size());
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));

        // Ensure the returned collection is a copy – mutating it must not affect the cache
        values.clear();
        Collection<Integer> valuesAfterClear = cache.values();
        assertEquals(3, valuesAfterClear.size());
        assertThat(valuesAfterClear, Matchers.containsInAnyOrder(1, 2, 3));

        // Update an existing key and verify the values reflect the change
        cache.put("a", 10);
        Collection<Integer> updatedValues = cache.values();
        assertEquals(3, updatedValues.size());
        assertThat(updatedValues, Matchers.containsInAnyOrder(10, 2, 3));
    }
}
