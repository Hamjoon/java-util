package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class LRUCache_toString_13_SUTest {

    @Test
    public void testToString() {
        // Create an LRUCache with a small capacity
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Retrieve the string representation
        String representation = cache.toString();

        // Verify that the representation contains each key‑value pair
        assertThat(representation, Matchers.allOf(
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString("gamma=3")
        ));

        // Verify that the representation mentions the current size (3)
        assertThat(representation, Matchers.containsString("3"));
    }
}
