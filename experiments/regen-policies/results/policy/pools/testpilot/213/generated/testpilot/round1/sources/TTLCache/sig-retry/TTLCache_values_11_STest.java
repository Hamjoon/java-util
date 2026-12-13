package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import java.util.Collection;

import static org.junit.Assert.*;

public class TTLCache_values_11_STest {

    @Test
    public void testValues() throws InterruptedException {
        // Create a cache with a small max size and a short TTL (200 ms)
        TTLCache<Integer, String> cache = new TTLCache<Integer, String>(5, 200L);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");

        // Verify that values() reflects the inserted entries
        Collection<String> initialValues = cache.values();
        assertEquals("Cache should contain two values initially", 2, initialValues.size());
        assertTrue("Values should contain \"one\"", initialValues.contains("one"));
        assertTrue("Values should contain \"two\"", initialValues.contains("two"));

        // Wait long enough for the entries to expire
        Thread.sleep(300L);

        // After expiration, values() should be empty
        Collection<String> expiredValues = cache.values();
        assertTrue("Cache values should be empty after TTL expiration", expiredValues.isEmpty());

        // Add a new entry after the previous ones have expired
        cache.put(3, "three");

        // Verify that values() now reflects the newly added entry only
        Collection<String> postInsertValues = cache.values();
        assertEquals("Cache should contain exactly one value after new insert", 1, postInsertValues.size());
        assertTrue("Values should contain \"three\"", postInsertValues.contains("three"));
    }
}
