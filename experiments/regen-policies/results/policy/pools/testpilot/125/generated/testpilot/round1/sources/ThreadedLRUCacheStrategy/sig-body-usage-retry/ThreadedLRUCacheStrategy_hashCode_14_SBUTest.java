package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_hashCode_14_SBUTest {

    @Test
    public void testHashCode() {
        // The threaded strategy wraps a concrete cache strategy (LRU) that actually stores the entries.
        // Create the underlying LRU cache with a small max size (the size does not affect hashCode).
        LRUCacheStrategy<String, Integer> delegate = new LRUCacheStrategy<>(5);
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<>(delegate);

        // 1) When the cache is empty the hashCode implementation should return the initial value (1)
        assertEquals("Empty cache should produce hash code 1", 1, strategy.hashCode());

        // 2) Add a single entry where the value is null – this exercises the null‑handling part of the algorithm
        String key = "foo";
        Integer value = null;               // explicit null value
        strategy.put(key, value);

        // Manually compute the expected hash code using the algorithm described in the source:
        // int hashCode = 1;
        // hashCode = 31 * hashCode + (key == null ? 0 : key.hashCode());
        // hashCode = 31 * hashCode + (value == null ? 0 : value.hashCode());
        int expected = 1;
        expected = 31 * expected + (key == null ? 0 : key.hashCode());
        expected = 31 * expected + (value == null ? 0 : value.hashCode());

        // Verify that the strategy's hashCode matches the manually calculated value
        assertEquals("Cache with a single null value entry should match manual hash calculation",
                     expected, strategy.hashCode());
    }
}
