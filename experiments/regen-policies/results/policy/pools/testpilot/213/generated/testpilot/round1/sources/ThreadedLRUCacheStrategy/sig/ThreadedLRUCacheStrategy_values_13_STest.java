package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategy_values_13_STest {

    @Test
    public void testValues() {
        // Create a cache with a modest capacity (capacity is not critical for this test)
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

        // Populate the cache
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that values() reflects the three inserted entries
        Collection<Integer> values = cache.values();
        assertNotNull("values() must not return null", values);
        assertThat("Cache should contain exactly three values", values, hasSize(3));
        assertThat("Values collection should contain all inserted integers",
                values, containsInAnyOrder(1, 2, 3));

        // Remove one entry and verify the collection updates accordingly
        cache.remove("two");
        Collection<Integer> valuesAfterRemoval = cache.values();
        assertThat("Cache should contain exactly two values after removal", valuesAfterRemoval, hasSize(2));
        assertThat("Values collection should no longer contain the removed value",
                valuesAfterRemoval, not(hasItem(2)));
        assertThat("Values collection should still contain the remaining values",
                valuesAfterRemoval, containsInAnyOrder(1, 3));

        // Add a new entry and ensure values() reflects the addition
        cache.put("four", 4);
        Collection<Integer> valuesAfterAdd = cache.values();
        assertThat("Cache should contain three values after adding a new entry", valuesAfterAdd, hasSize(3));
        assertThat("Values collection should contain the newly added value",
                valuesAfterAdd, hasItem(4));
        assertThat("Values collection should still contain the previously existing values",
                valuesAfterAdd, containsInAnyOrder(1, 3, 4));
    }
}
