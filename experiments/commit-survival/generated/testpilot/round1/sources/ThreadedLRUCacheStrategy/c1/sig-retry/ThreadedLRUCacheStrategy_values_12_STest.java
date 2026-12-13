package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategy_values_12_STest {

    @Test
    public void testValues() {
        // Create a cache strategy with default settings.
        // Explicit generic type arguments are required for Java versions that do not support the diamond operator.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<String, Integer>();

        // Populate the cache with a few entries
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Retrieve the values collection
        Collection<Integer> values = cache.values();

        // The collection should contain exactly the three inserted values, order is not guaranteed
        assertThat(values, containsInAnyOrder(1, 2, 3));

        // Ensure the collection reflects the current state after a removal
        cache.remove("two");
        Collection<Integer> valuesAfterRemoval = cache.values();

        // The removed value must no longer be present
        assertThat(valuesAfterRemoval, not(hasItem(2)));
        // The remaining values must be the ones we expect
        assertThat(valuesAfterRemoval, containsInAnyOrder(1, 3));
    }
}
